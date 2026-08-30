package dev.sbb.core.policy;

/** Forgiving but physical enclosure policy around an exact authored hearth. */
public final class ShelterPolicy {
    public static final int MIN_ROOF_COVERAGE = 5;
    public static final int MIN_SHELTERED_SIDES = 3;

    private ShelterPolicy() {}

    public static AccessDecision evaluate(boolean authoredAndLit, boolean supportedFloor,
                                          int roofCoverage, int shelteredSides) {
        if (!authoredAndLit) return AccessDecision.deny("The shelter must be centered on a lit authored hearth.");
        if (!supportedFloor) return AccessDecision.deny("The hearth needs a stable floor.");
        if (roofCoverage < MIN_ROOF_COVERAGE) {
            return AccessDecision.deny("Cover at least five blocks of the 3x3 space above the hearth.");
        }
        if (shelteredSides < MIN_SHELTERED_SIDES) {
            return AccessDecision.deny("Shelter at least three sides of the hearth; one doorway may remain open.");
        }
        return AccessDecision.allow();
    }
}
