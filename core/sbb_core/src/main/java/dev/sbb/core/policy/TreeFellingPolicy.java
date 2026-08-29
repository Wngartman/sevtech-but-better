package dev.sbb.core.policy;

/** Bounded, deterministic sizing policy for deliberate primitive tree felling. */
public final class TreeFellingPolicy {
    public static final int MIN_TRUNK_PARTS = 3;
    public static final int MAX_TRUNK_PARTS = 64;
    public static final int MAX_HORIZONTAL_RADIUS = 4;
    public static final int MAX_VERTICAL_REACH = 20;

    private TreeFellingPolicy() {}

    public static boolean canStart(boolean logBelowBase, int trunkParts, boolean canopyEvidence) {
        return !logBelowBase && canopyEvidence
                && trunkParts >= MIN_TRUNK_PARTS && trunkParts <= MAX_TRUNK_PARTS;
    }

    /** Four strikes for a tiny tree, rising gradually to nine for a large bounded tree. */
    public static int requiredStrikes(int trunkParts) {
        if (trunkParts < MIN_TRUNK_PARTS || trunkParts > MAX_TRUNK_PARTS) {
            throw new IllegalArgumentException("trunk part count outside supported felling bounds: " + trunkParts);
        }
        return Math.min(9, 3 + (trunkParts + 2) / 3);
    }

    /** Four visible notch states, with stage three reserved for the final pre-fell strike. */
    public static int visualStage(int completedStrikes, int requiredStrikes) {
        if (requiredStrikes < 1) throw new IllegalArgumentException("required strikes must be positive");
        int bounded = Math.max(0, Math.min(completedStrikes, requiredStrikes - 1));
        return Math.min(3, (bounded * 4) / requiredStrikes);
    }

    public static StrikeResult strike(int completedStrikes, int requiredStrikes) {
        if (requiredStrikes < 1 || completedStrikes < 0 || completedStrikes >= requiredStrikes) {
            return new StrikeResult(false, completedStrikes, false, 0);
        }
        int next = completedStrikes + 1;
        return new StrikeResult(true, next, next == requiredStrikes,
                visualStage(next, requiredStrikes));
    }

    public record StrikeResult(boolean accepted, int completedStrikes, boolean complete, int visualStage) {}
}
