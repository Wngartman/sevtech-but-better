package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LogHarvestPolicyTest {
    @Test
    void bareHandsCannotProgressAnyProtectedLog() {
        assertTrue(LogHarvestPolicy.evaluate(true, false, false, false, false,
                CivilizationStage.PROLOGUE, ToolKind.EMPTY_HAND).blocked());
        assertTrue(LogHarvestPolicy.evaluate(false, true, false, false, false,
                CivilizationStage.SETTLEMENT, ToolKind.EMPTY_HAND).blocked());
    }

    @Test
    void approvedCuttingToolStillRespectsCivilizationPolicy() {
        assertTrue(LogHarvestPolicy.evaluate(true, false, false, false, false,
                CivilizationStage.PROLOGUE, ToolKind.PRIMITIVE_AXE).blocked());
        assertFalse(LogHarvestPolicy.evaluate(true, false, false, false, false,
                CivilizationStage.SETTLEMENT, ToolKind.PRIMITIVE_AXE).blocked());
        assertTrue(LogHarvestPolicy.evaluate(true, false, false, false, false,
                CivilizationStage.SETTLEMENT, ToolKind.VANILLA_OR_MODDED_AXE).blocked());
    }

    @Test
    void creativeSpectatorAndExplicitDebugModesBypass() {
        assertFalse(LogHarvestPolicy.evaluate(true, false, true, false, false,
                CivilizationStage.PROLOGUE, ToolKind.EMPTY_HAND).blocked());
        assertFalse(LogHarvestPolicy.evaluate(true, false, false, true, false,
                CivilizationStage.PROLOGUE, ToolKind.EMPTY_HAND).blocked());
        assertFalse(LogHarvestPolicy.evaluate(true, false, false, false, true,
                CivilizationStage.PROLOGUE, ToolKind.EMPTY_HAND).blocked());
    }

    @Test
    void hintsAreRateLimitedAndClockRollbackFailsOpenForOneHint() {
        assertTrue(LogHarvestPolicy.shouldSendHint(100, null));
        assertFalse(LogHarvestPolicy.shouldSendHint(129, 100L));
        assertTrue(LogHarvestPolicy.shouldSendHint(130, 100L));
        assertTrue(LogHarvestPolicy.shouldSendHint(10, 100L));
    }
}
