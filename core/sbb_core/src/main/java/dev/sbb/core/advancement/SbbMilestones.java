package dev.sbb.core.advancement;

import dev.sbb.core.SbbCore;
import dev.sbb.core.registry.SbbCriteria;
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

import java.util.UUID;

public final class SbbMilestones {
    private SbbMilestones() {}

    public static boolean complete(MinecraftServer server, Milestone milestone, @Nullable ServerPlayer actor) {
        return complete(server, milestone, actor == null ? null : actor.getUUID(), actor);
    }

    /**
     * Completes a shared milestone while retaining the responsible player's identity even when they
     * logged out before a long-running process finished.
     */
    public static boolean complete(MinecraftServer server, Milestone milestone, @Nullable UUID actorId,
                                   @Nullable ServerPlayer onlineActor) {
        SbbWorldData data = SbbStateService.data(server);
        var causalDecision = ProgressionPolicy.canCompleteMilestone(milestone, data.model().milestones(),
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
        boolean changed = data.model().complete(milestone);
        if (!changed) {
            evaluateAutomaticStage(server, data);
            return false;
        }
        data.changed();
        for (ServerPlayer online : server.getPlayerList().getPlayers()) {
            SbbCriteria.MILESTONE.get().trigger(online, milestone);
        }
        evaluateAutomaticStage(server, data);
        SbbCore.LOGGER.info("Completed shared milestone {} actor={} revision={}", milestone.id(),
                onlineActor == null ? actorId == null ? "system" : actorId : onlineActor.getGameProfile().getName(),
                data.model().revision());
        return true;
    }

    public static void replayTo(ServerPlayer player) {
        SbbWorldData data = SbbStateService.data(player.server);
        evaluateAutomaticStage(player.server, data);
        for (Milestone milestone : data.model().milestones()) {
            SbbCriteria.MILESTONE.get().trigger(player, milestone);
        }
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
