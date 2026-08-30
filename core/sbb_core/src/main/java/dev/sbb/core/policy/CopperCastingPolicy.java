package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;

import java.util.Set;

/** Fail-closed material and knowledge contract for the first authored copper cast. */
public final class CopperCastingPolicy {
    private CopperCastingPolicy() {}

    public static AccessDecision canStart(boolean highHeatKiln, Set<Milestone> teamMilestones,
                                          boolean hasPreparedCopper, boolean hasCharcoal,
                                          boolean hasFiredCrucible, boolean hasCastingMold) {
        if (!highHeatKiln) return AccessDecision.deny("Prepared copper cannot be cast in an ordinary pit kiln.");
        if (!teamMilestones.contains(Milestone.HIGH_HEAT_KILN)) {
            return AccessDecision.deny("The team has not proven a high-heat kiln.");
        }
        if (!teamMilestones.contains(Milestone.PREPARED_COPPER)) {
            return AccessDecision.deny("Prospect and grind a copper sample before casting.");
        }
        if (!hasPreparedCopper) return AccessDecision.deny("A prepared copper charge is required.");
        if (!hasCharcoal) return AccessDecision.deny("A charcoal charge is required.");
        if (!hasFiredCrucible) return AccessDecision.deny("A fired crucible is required.");
        if (!hasCastingMold) return AccessDecision.deny("A fired casting mold is required.");
        return AccessDecision.allow();
    }
}
