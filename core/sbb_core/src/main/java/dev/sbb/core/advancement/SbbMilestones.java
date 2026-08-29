package dev.sbb.core.advancement;

import com.enviouse.progressivestages.common.team.TeamProvider;
import dev.sbb.core.SbbCore;
import dev.sbb.core.registry.SbbCriteria;
import dev.sbb.core.integration.ProgressiveStageBridge;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.policy.AutomaticStagePolicy;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.Expertise;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import dev.sbb.core.state.SbbWorldData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;

import java.util.Set;
import java.util.UUID;

public final class SbbMilestones {
    private SbbMilestones() {}

    public static boolean complete(MinecraftServer server, Milestone milestone, @Nullable ServerPlayer actor) {
        UUID teamId = actor == null ? null : TeamProvider.getInstance().getTeamId(actor);
        return complete(server, milestone, actor == null ? null : actor.getUUID(), teamId, actor);
    }

    /**
     * Completes a shared milestone while retaining the responsible player's identity even when they
     * logged out before a long-running process finished.
     */
    public static boolean complete(MinecraftServer server, Milestone milestone, @Nullable UUID actorId,
                                   @Nullable ServerPlayer onlineActor) {
        UUID teamId = onlineActor != null ? TeamProvider.getInstance().getTeamId(onlineActor) : actorId;
        return complete(server, milestone, actorId, teamId, onlineActor);
    }

    /** Completes delayed work against the team captured when that work was started. */
    public static boolean complete(MinecraftServer server, Milestone milestone, @Nullable UUID actorId,
                                   @Nullable UUID teamId, @Nullable ServerPlayer onlineActor) {
        SbbWorldData data = SbbStateService.data(server);
        Set<Milestone> causalMilestones = teamId == null
                ? data.model().milestones() : data.model().teamMilestones(teamId);
        var causalDecision = ProgressionPolicy.canCompleteMilestone(milestone, causalMilestones,
                data.model().sharedArchive().contains("protected_hearth_placed"));
        if (!causalDecision.allowed()) {
            if (onlineActor != null) onlineActor.displayClientMessage(net.minecraft.network.chat.Component.literal(causalDecision.reason()), true);
            SbbCore.LOGGER.warn("Rejected non-causal milestone completion milestone={} actor={} reason={}", milestone.id(),
                    onlineActor == null ? actorId == null ? "system" : actorId : onlineActor.getGameProfile().getName(),
                    causalDecision.reason());
            return false;
        }
        if (milestone == Milestone.PIT_KILN && actorId != null
                && SbbStateService.grantExpertise(server, actorId, Expertise.KILN_SENSE)) {
            if (onlineActor != null && onlineActor.getUUID().equals(actorId)) {
                onlineActor.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.sbb_core.expertise.kiln_sense"));
            }
            SbbCore.LOGGER.info("Granted personal kiln_sense actor={}", actorId);
        }
        boolean globalChanged = data.model().complete(milestone);
        boolean teamChanged = teamId != null && data.model().completeForTeam(teamId, milestone);
        if (!globalChanged && !teamChanged) {
            evaluateAutomaticStage(server, data);
            if (teamId != null) reconcileOnlineTeam(server, teamId, onlineActor, causalMilestones);
            return false;
        }
        data.changed();
        Set<Milestone> completedForTeam = teamId == null
                ? data.model().milestones() : data.model().teamMilestones(teamId);
        for (ServerPlayer online : onlineTeamMembers(server, teamId, onlineActor)) {
            SbbCriteria.MILESTONE.get().trigger(online, milestone);
            ProgressiveStageBridge.reconcilePlayer(online, completedForTeam);
        }
        evaluateAutomaticStage(server, data);
        SbbCore.LOGGER.info("Completed team milestone {} actor={} team={} global_new={} team_new={} revision={}", milestone.id(),
                onlineActor == null ? actorId == null ? "system" : actorId : onlineActor.getGameProfile().getName(),
                teamId, globalChanged, teamChanged, data.model().revision());
        completeDerivedMilestones(server, milestone, actorId, teamId, onlineActor);
        return true;
    }

    /**
     * Convergence nodes are consequences of authored physical proof, never independent quest rewards.
     * Keeping the derivation beside milestone recording makes item transfer, offline completion, and
     * quest-layout changes unable to skip the same causal contract.
     */
    private static void completeDerivedMilestones(MinecraftServer server, Milestone completed,
                                                  @Nullable UUID actorId, @Nullable UUID teamId,
                                                  @Nullable ServerPlayer onlineActor) {
        if (completed == Milestone.FOOD_FROM_WATER
                || completed == Milestone.FOOD_FROM_FORAGE
                || completed == Milestone.FOOD_FROM_HUNT) {
            complete(server, Milestone.FOOD_FROM_LAND, actorId, teamId, onlineActor);
        }
        if (completed == Milestone.COPPER_PROOF || completed == Milestone.PROPER_BED) {
            complete(server, Milestone.COPPER_DAWN, actorId, teamId, onlineActor);
        }
    }

    public static void replayTo(ServerPlayer player) {
        SbbWorldData data = SbbStateService.data(player.server);
        UUID teamId = TeamProvider.getInstance().getTeamId(player);
        if (data.model().sharedArchive().contains("migration:v2_unscoped_milestones")) {
            boolean migrated = false;
            for (Milestone milestone : data.model().milestones()) {
                migrated |= data.model().completeForTeam(teamId, milestone);
            }
            if (migrated) {
                data.changed();
                SbbCore.LOGGER.info("Mirrored legacy v2 global milestones into team {}", teamId);
            }
        }
        evaluateAutomaticStage(player.server, data);
        Set<Milestone> teamMilestones = data.model().teamMilestones(teamId);
        for (Milestone milestone : teamMilestones) {
            SbbCriteria.MILESTONE.get().trigger(player, milestone);
        }
        ProgressiveStageBridge.reconcilePlayer(player, teamMilestones);
    }

    private static void reconcileOnlineTeam(MinecraftServer server, UUID teamId,
                                            @Nullable ServerPlayer actor, Set<Milestone> completed) {
        for (ServerPlayer online : onlineTeamMembers(server, teamId, actor)) {
            ProgressiveStageBridge.reconcilePlayer(online, completed);
        }
    }

    private static Set<ServerPlayer> onlineTeamMembers(MinecraftServer server, @Nullable UUID teamId,
                                                        @Nullable ServerPlayer actor) {
        if (teamId == null) return Set.copyOf(server.getPlayerList().getPlayers());
        if (actor != null) return TeamProvider.getInstance().getTeamMembers(teamId, actor);
        return server.getPlayerList().getPlayers().stream()
                .filter(player -> TeamProvider.getInstance().getTeamId(player).equals(teamId))
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
    }

    private static void evaluateAutomaticStage(MinecraftServer server, SbbWorldData data) {
        var next = AutomaticStagePolicy.nextStage(data.model().stage(), data.model().heatTier(), data.model().milestones());
        while (next.isPresent() && data.model().grantStage(next.get())) {
            CivilizationStage granted = next.get();
            data.changed();
            SbbCore.LOGGER.info("Automatically advanced civilization to {} after causal milestones", granted.serializedName());
            for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                online.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.sbb_core.stage.settlement"));
            }
            next = AutomaticStagePolicy.nextStage(data.model().stage(), data.model().heatTier(), data.model().milestones());
        }
    }
}
