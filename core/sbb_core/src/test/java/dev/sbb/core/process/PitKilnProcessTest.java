package dev.sbb.core.process;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PitKilnProcessTest {
    @Test
    void invalidStructurePausesWithoutConsumingProgress() {
        PitKilnProcess process = new PitKilnProcess();
        assertTrue(process.insert(PitKilnMode.POTTERY));
        assertEquals(PitKilnProcess.TickResult.PAUSED_INVALID_STRUCTURE, process.tick(false, true, false, false));
        assertEquals(0, process.progressTicks());
    }

    @Test
    void potteryCompletesAtDeterministicThreshold() {
        PitKilnProcess process = new PitKilnProcess();
        process.insert(PitKilnMode.POTTERY);
        for (int tick = 1; tick < PitKilnMode.POTTERY.requiredTicks(); tick++) {
            assertEquals(PitKilnProcess.TickResult.PROGRESSED, process.tick(true, true, false, false));
        }
        assertEquals(PitKilnProcess.TickResult.COMPLETED, process.tick(true, true, false, false));
        assertTrue(process.complete());
        assertEquals(PitKilnMode.POTTERY, process.extractCompleted());
        assertFalse(process.complete());
    }

    @Test
    void copperProofRequiresCharcoalCharge() {
        PitKilnProcess process = new PitKilnProcess();
        process.insert(PitKilnMode.COPPER_PROOF);
        assertEquals(PitKilnProcess.TickResult.PAUSED_MISSING_CHARCOAL, process.tick(true, true, false, false));
        assertEquals(PitKilnProcess.TickResult.PAUSED_MISSING_CRUCIBLE, process.tick(true, true, true, false));
        assertEquals(PitKilnProcess.TickResult.PROGRESSED, process.tick(true, true, true, true));
    }

    @Test
    void copperProofRequiresAuthoredHighHeatAndMold() {
        PitKilnProcess process = new PitKilnProcess();
        process.insert(PitKilnMode.COPPER_PROOF);
        assertEquals(PitKilnProcess.TickResult.PAUSED_INSUFFICIENT_HEAT,
                process.tick(true, true, false, true, true, true));
        assertEquals(PitKilnProcess.TickResult.PAUSED_MISSING_MOLD,
                process.tick(true, true, true, true, true, false));
        assertEquals(PitKilnProcess.TickResult.PROGRESSED,
                process.tick(true, true, true, true, true, true));
    }

    @Test
    void secondPotteryShapePersistsAsDistinctCrucibleOutput() {
        PitKilnProcess process = new PitKilnProcess();
        assertTrue(process.insert(PitKilnMode.CRUCIBLE));
        process.restore(PitKilnMode.CRUCIBLE, PitKilnMode.CRUCIBLE.requiredTicks(), true);
        assertEquals(PitKilnMode.CRUCIBLE, process.extractCompleted());
    }

    @Test
    void thirdPotteryShapePersistsAsDistinctMoldOutput() {
        PitKilnProcess process = new PitKilnProcess();
        assertTrue(process.insert(PitKilnMode.MOLD));
        process.restore(PitKilnMode.MOLD, PitKilnMode.MOLD.requiredTicks(), true);
        assertEquals(PitKilnMode.MOLD, process.extractCompleted());
    }
}
