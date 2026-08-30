package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;

import java.util.Optional;
import java.util.Set;

/** v0.0.4 deliberately keeps the shared civilization in the prologue. */
public final class AutomaticStagePolicy {
    private AutomaticStagePolicy() {}

    public static Optional<CivilizationStage> nextStage(CivilizationStage current, HeatTier heat,
                                                          Set<Milestone> milestones) {
        // Access tokens can advance through FIRST_TREE, but civilization-stage promotion is outside
        // this milestone. Legacy stage and heat values remain loadable recovery/tombstone state.
        return Optional.empty();
    }
}
