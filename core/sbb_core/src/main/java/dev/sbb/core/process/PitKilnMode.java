package dev.sbb.core.process;

import java.util.Arrays;
import java.util.Locale;

public enum PitKilnMode {
    EMPTY("empty", 0),
    POTTERY("pottery", 20 * 60),
    CRUCIBLE("crucible", 20 * 60),
    MOLD("mold", 20 * 60),
    CHARCOAL("charcoal", 20 * 90),
    COPPER_PROOF("copper_proof", 20 * 120);

    private final String id;
    private final int requiredTicks;

    PitKilnMode(String id, int requiredTicks) {
        this.id = id;
        this.requiredTicks = requiredTicks;
    }

    public String id() { return id; }
    public int requiredTicks() { return requiredTicks; }

    public static PitKilnMode parseOrEmpty(String value) {
        if (value == null) return EMPTY;
        String normalized = value.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(mode -> mode.id.equals(normalized)).findFirst().orElse(EMPTY);
    }
}
