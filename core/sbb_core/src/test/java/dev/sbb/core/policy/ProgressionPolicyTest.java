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
    void prologueNeverAllowsDirectLogBreakingEvenWithAxe() {
        assertFalse(ProgressionPolicy.canBreakLog(CivilizationStage.PROLOGUE, ToolKind.EMPTY_HAND).allowed());
        assertFalse(ProgressionPolicy.canBreakLog(CivilizationStage.PROLOGUE, ToolKind.PRIMITIVE_AXE).allowed());
    }

    @Test
    void settlementAllowsAxeButNotTreePunching() {
        assertTrue(ProgressionPolicy.canBreakLog(CivilizationStage.SETTLEMENT, ToolKind.PRIMITIVE_AXE).allowed());
        assertFalse(ProgressionPolicy.canBreakLog(CivilizationStage.SETTLEMENT, ToolKind.EMPTY_HAND).allowed());
        assertFalse(ProgressionPolicy.canBreakLog(CivilizationStage.SETTLEMENT, ToolKind.VANILLA_OR_MODDED_AXE).allowed());
    }

    @Test
    void heatAndStageBothGateVanillaFurnaces() {
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CHARCOAL, VanillaGate.FURNACE).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER, VanillaGate.FURNACE).allowed());
        assertTrue(ProgressionPolicy.canUseVanillaGate(CivilizationStage.METALLURGY, HeatTier.CONTROLLED_COPPER, VanillaGate.FURNACE).allowed());
    }

    @Test
    void bedrollBoundaryDoesNotUnlockProperBed() {
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE, VanillaGate.PROPER_BED).allowed());
        assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.PIT_FIRED, VanillaGate.PROPER_BED).allowed());
        assertTrue(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, VanillaGate.PROPER_BED).allowed());
        assertFalse(ProgressionPolicy.canUseProperBed(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, false).allowed());
        assertTrue(ProgressionPolicy.canUseProperBed(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, true).allowed());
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
    void copperProofRequiresCharcoalTierChargeAndFiredCrucible() {
        assertFalse(ProgressionPolicy.canMakeCopperProof(HeatTier.PIT_FIRED, true, true).allowed());
        assertFalse(ProgressionPolicy.canMakeCopperProof(HeatTier.CHARCOAL, false, true).allowed());
        assertFalse(ProgressionPolicy.canMakeCopperProof(HeatTier.CHARCOAL, true, false).allowed());
        assertTrue(ProgressionPolicy.canMakeCopperProof(HeatTier.CHARCOAL, true, true).allowed());
    }

    @Test
    void suppliedCookedItemCannotSkipCuttingEdgeOrProtectedHearth() {
        assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL, Set.of(), false).allowed());
        assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL,
                Set.of(Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND), false).allowed());
        assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL,
                Set.of(Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND, Milestone.CUTTING_EDGE), false).allowed());
        assertTrue(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL,
                Set.of(Milestone.FIRE_BY_DESIGN, Milestone.FOOD_FROM_LAND, Milestone.CUTTING_EDGE), true).allowed());
    }
}
