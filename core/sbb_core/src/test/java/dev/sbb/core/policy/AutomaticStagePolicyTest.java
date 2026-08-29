package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutomaticStagePolicyTest {
    @Test
    void settlementRequiresEveryCausalOpeningMilestone() {
        EnumSet<Milestone> completed = EnumSet.copyOf(AutomaticStagePolicy.settlementRequirements());
        completed.remove(Milestone.HUNGRY_NIGHT);
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.PROLOGUE, HeatTier.PIT_FIRED, completed).isEmpty());
        completed.add(Milestone.HUNGRY_NIGHT);
        assertEquals(CivilizationStage.SETTLEMENT,
                AutomaticStagePolicy.nextStage(CivilizationStage.PROLOGUE, HeatTier.PIT_FIRED, completed).orElseThrow());
    }

    @Test
    void copperProofDoesNotUnlockOutOfScopeMetallurgy() {
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                Set.of()).isEmpty());
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                Set.of(Milestone.COPPER_PROOF)).isEmpty());
    }

    @Test
    void laterStagesRemainIntegrationPlaceholders() {
        assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.METALLURGY, HeatTier.CONTROLLED_COPPER,
                Set.of(Milestone.COPPER_PROOF)).isEmpty());
    }
}
