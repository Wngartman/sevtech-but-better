package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Ordered shared-world stages. Later-age values are integration names, not implemented content. */
public enum CivilizationStage {
    PROLOGUE(0, "prologue"),
    SETTLEMENT(1, "settlement"),
    METALLURGY(2, "metallurgy"),
    MECHANICAL(3, "mechanical"),
    INDUSTRIAL(4, "industrial"),
    INFORMATION(5, "information"),
    ORBITAL(6, "orbital"),
    CONTINUANCE(7, "continuance");

    private final int order;
    private final String serializedName;

    CivilizationStage(int order, String serializedName) {
        this.order = order;
        this.serializedName = serializedName;
    }

    public int order() {
        return order;
    }

    public String serializedName() {
        return serializedName;
    }

    public boolean atLeast(CivilizationStage other) {
        return order >= other.order;
    }

    public static Optional<CivilizationStage> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT).replace('-', '_');
        return Arrays.stream(values())
                .filter(stage -> stage.serializedName.equals(normalized)
                        || stage.name().toLowerCase(Locale.ROOT).equals(normalized))
                .findFirst();
    }
}
