package dev.sbb.core.compat;

/** Pure opening-age species policy kept outside the owned mixin package. */
public final class FriendlyOrNotSpeciesPolicy {
    private FriendlyOrNotSpeciesPolicy() {}

    public static boolean allowsOpeningRetaliation(boolean cow, boolean pig, boolean baby) {
        return (cow || pig) && !baby;
    }
}
