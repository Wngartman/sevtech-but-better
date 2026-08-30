package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import org.junit.jupiter.api.Test;

import java.util.Set;

import dev.sbb.core.state.Milestone;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProgressionPolicyTest {
    @Test
    void heatAndStageBothGateVanillaFurnaces() {
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CHARCOAL, VanillaGate.FURNACE).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER, VanillaGate.FURNACE).allowed());
        assertTrue(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CONTROLLED_COPPER, VanillaGate.FURNACE).allowed());
    }

    @Test
    void earlyIronShieldAndBucketAreDeniedUntilMetallurgy() {
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER, VanillaGate.EARLY_TOOL).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, VanillaGate.EARLY_IRON).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE, VanillaGate.SHIELD).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE, VanillaGate.BUCKET).allowed());
        assertTrue(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CHARCOAL, VanillaGate.EARLY_IRON).allowed());
        assertTrue(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CHARCOAL, VanillaGate.EARLY_TOOL).allowed());
    }

    @Test
    void suppliedCookedItemCannotSkipFireAndFood() {
        assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL, Set.of()).allowed());
        assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL,
                Set.of(Milestone.FIRE_BY_DESIGN)).allowed());
        assertTrue(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL,
                Set.of(Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND)).allowed());
    }
}
