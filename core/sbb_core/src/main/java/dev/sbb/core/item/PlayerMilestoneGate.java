package dev.sbb.core.item;

import com.enviouse.progressivestages.common.team.TeamProvider;
import dev.sbb.core.policy.AccessDecision;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.SbbStateService;
import net.minecraft.server.level.ServerPlayer;

/** Reads the same team-scoped causal set that SbbMilestones will mutate. */
public final class PlayerMilestoneGate {
    private PlayerMilestoneGate() {}

    public static AccessDecision canComplete(ServerPlayer player, Milestone milestone) {
        var world = SbbStateService.model(player.server);
        var teamId = TeamProvider.getInstance().getTeamId(player);
        return ProgressionPolicy.canCompleteMilestone(milestone, world.teamMilestones(teamId),
                world.sharedArchive().contains("protected_hearth_placed"));
    }

    public static boolean hasCompleted(ServerPlayer player, Milestone milestone) {
        var world = SbbStateService.model(player.server);
        var teamId = TeamProvider.getInstance().getTeamId(player);
        return world.teamMilestones(teamId).contains(milestone);
    }
}
