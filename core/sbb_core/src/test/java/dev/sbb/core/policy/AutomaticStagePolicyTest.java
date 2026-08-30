package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AutomaticStagePolicyTest {
    @Test
    void completeFirstHourStillDoesNotAdvanceBeyondPrologue() {
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE,
                MilestoneDependencyPolicy.requiredRoute().keySet()).isEmpty());
    }

    @Test
    void legacyProofsDoNotUnlockOutOfScopeStages() {
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                Set.of()).isEmpty());
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                Set.of(Milestone.COPPER_PROOF)).isEmpty());
    }

    @Test
    void everyPersistedStageRemainsStableWithoutAutomaticPromotion() {
        for (CivilizationStage stage : CivilizationStage.values()) {
            assertTrue(AutomaticStagePolicy.nextStage(stage, HeatTier.CONTROLLED_COPPER,
                    Set.of(Milestone.FIRST_TREE, Milestone.COPPER_PROOF)).isEmpty(), stage.serializedName());
        }
    }
}
