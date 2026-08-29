package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;

import java.util.EnumSet;
import java.util.Optional;
import java.util.Set;

/** Pure causal stage transition policy; operator grants are recovery/test tools, never the normal path. */
public final class AutomaticStagePolicy {
    private static final Set<Milestone> SETTLEMENT_REQUIREMENTS = Set.copyOf(EnumSet.of(
            Milestone.CUTTING_EDGE,
            Milestone.FIRST_COOKED_MEAL,
            Milestone.HUNGRY_NIGHT,
            Milestone.BEDROLL,
            Milestone.PIT_KILN
    ));

    private AutomaticStagePolicy() {}

    public static Optional<CivilizationStage> nextStage(CivilizationStage current, HeatTier heat,
                                                         Set<Milestone> milestones) {
        if (current == CivilizationStage.PROLOGUE && milestones.containsAll(SETTLEMENT_REQUIREMENTS)) {
            return Optional.of(CivilizationStage.SETTLEMENT);
        }
        // 0.0.1 stops at Settlement. Copper proof is visible foreshadowing, never an Age 1 unlock.
        return Optional.empty();
    }

    public static Set<Milestone> settlementRequirements() {
        return SETTLEMENT_REQUIREMENTS;
    }
}
