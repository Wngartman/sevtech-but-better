package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;

public enum HeatTier {
    OPEN_FIRE(0, "open_fire"),
    PIT_FIRED(1, "pit_fired"),
    CHARCOAL(2, "charcoal"),
    CONTROLLED_COPPER(3, "controlled_copper");

    private final int order;
    private final String serializedName;

    HeatTier(int order, String serializedName) {
        this.order = order;
        this.serializedName = serializedName;
    }

    public String serializedName() {
        return serializedName;
    }

    public boolean atLeast(HeatTier other) {
        return order >= other.order;
    }

    public static HeatTier parseOrDefault(String value, HeatTier fallback) {
        if (value == null) {
            return fallback;
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        return Arrays.stream(values())
                .filter(tier -> tier.serializedName.equals(normalized))
                .findFirst()
                .orElse(fallback);
    }
}
