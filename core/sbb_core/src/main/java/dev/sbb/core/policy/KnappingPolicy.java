package dev.sbb.core.policy;

/** Side-effect-free contract for the placed flint workpiece. */
public final class KnappingPolicy {
    public static final int REQUIRED_STRIKES = 3;

    private KnappingPolicy() {}

    public static boolean canPlace(boolean clickedTopFace, boolean supportSturdy,
                                   boolean targetReplaceable, boolean targetFluidEmpty) {
        return clickedTopFace && supportSturdy && targetReplaceable && targetFluidEmpty;
    }

    public static StrikeResult strike(int completedStrikes, boolean hasLooseStonePercussor) {
        if (!hasLooseStonePercussor || completedStrikes < 0 || completedStrikes >= REQUIRED_STRIKES) {
            return new StrikeResult(false, completedStrikes, false);
        }
        int next = completedStrikes + 1;
        return new StrikeResult(true, next, next == REQUIRED_STRIKES);
    }

    public record StrikeResult(boolean accepted, int completedStrikes, boolean complete) {}
}
