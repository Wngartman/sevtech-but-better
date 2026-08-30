package dev.sbb.core.process;

/** Deterministic state machine. World geometry and item transfer are supplied by the block entity adapter. */
public final class PitKilnProcess {
    private PitKilnMode mode = PitKilnMode.EMPTY;
    private int progressTicks;
    private boolean complete;

    public PitKilnMode mode() { return mode; }
    public int progressTicks() { return progressTicks; }
    public boolean complete() { return complete; }

    public boolean insert(PitKilnMode requested) {
        if (requested == PitKilnMode.EMPTY || mode != PitKilnMode.EMPTY) return false;
        mode = requested;
        progressTicks = 0;
        complete = false;
        return true;
    }

    public TickResult tick(boolean earthWalled, boolean litHeatBelow, boolean charcoalChargeAvailable,
                           boolean firedCrucibleAvailable) {
        return tick(earthWalled, litHeatBelow, true, charcoalChargeAvailable, firedCrucibleAvailable, true);
    }

    public TickResult tick(boolean earthWalled, boolean litHeatBelow, boolean highHeatStructure,
                           boolean charcoalChargeAvailable, boolean firedCrucibleAvailable,
                           boolean castingMoldAvailable) {
        if (mode == PitKilnMode.EMPTY || complete) return TickResult.IDLE;
        if (!earthWalled || !litHeatBelow) return TickResult.PAUSED_INVALID_STRUCTURE;
        if (mode == PitKilnMode.COPPER_PROOF && !highHeatStructure) return TickResult.PAUSED_INSUFFICIENT_HEAT;
        if (mode == PitKilnMode.COPPER_PROOF && !charcoalChargeAvailable) return TickResult.PAUSED_MISSING_CHARCOAL;
        if (mode == PitKilnMode.COPPER_PROOF && !firedCrucibleAvailable) return TickResult.PAUSED_MISSING_CRUCIBLE;
        if (mode == PitKilnMode.COPPER_PROOF && !castingMoldAvailable) return TickResult.PAUSED_MISSING_MOLD;
        progressTicks++;
        if (progressTicks >= mode.requiredTicks()) {
            complete = true;
            return TickResult.COMPLETED;
        }
        return TickResult.PROGRESSED;
    }

    public PitKilnMode extractCompleted() {
        if (!complete) return PitKilnMode.EMPTY;
        PitKilnMode output = mode;
        reset();
        return output;
    }

    public void restore(PitKilnMode restoredMode, int restoredProgress, boolean restoredComplete) {
        mode = restoredMode;
        progressTicks = Math.clamp(restoredProgress, 0, Math.max(0, restoredMode.requiredTicks()));
        complete = restoredMode != PitKilnMode.EMPTY && restoredComplete;
    }

    public void reset() {
        mode = PitKilnMode.EMPTY;
        progressTicks = 0;
        complete = false;
    }

    public enum TickResult {
        IDLE,
        PAUSED_INVALID_STRUCTURE,
        PAUSED_INSUFFICIENT_HEAT,
        PAUSED_MISSING_CHARCOAL,
        PAUSED_MISSING_CRUCIBLE,
        PAUSED_MISSING_MOLD,
        PROGRESSED,
        COMPLETED
    }
}
