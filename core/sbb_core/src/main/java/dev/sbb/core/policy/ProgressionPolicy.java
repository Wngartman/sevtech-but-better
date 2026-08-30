package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;

import java.util.Set;

/** Side-effect-free authority policy shared by events, commands, tests, and adapters. */
public final class ProgressionPolicy {
    private ProgressionPolicy() {}

    public static AccessDecision canUseVanillaGate(CivilizationStage stage, HeatTier heatTier, VanillaGate gate) {
        return switch (gate) {
            case PLANK_OBTAIN, CRAFTING_TABLE -> stage.atLeast(CivilizationStage.SETTLEMENT)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Milled boards and the crafting table unlock with stable settlement.");
            case FURNACE, SMOKER, BLAST_FURNACE -> stage.atLeast(CivilizationStage.METALLURGY)
                    && heatTier.atLeast(HeatTier.CONTROLLED_COPPER)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Masonry furnaces require controlled high heat.");
            case EARLY_TOOL -> stage.atLeast(CivilizationStage.METALLURGY)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Vanilla wooden and stone tools remain unavailable through the settlement slice.");
            case SHIELD, BUCKET, EARLY_IRON -> stage.atLeast(CivilizationStage.METALLURGY)
                    ? AccessDecision.allow()
                    : AccessDecision.deny("Ironworking, buckets, and shields require the metallurgy stage.");
        };
    }

    public static AccessDecision canCompleteMilestone(Milestone requested, Set<Milestone> completed) {
        return MilestoneDependencyPolicy.canComplete(requested, completed);
    }

}
