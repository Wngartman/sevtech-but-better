package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Personal conveniences only. None of these may grant a civilization stage. */
public enum Expertise {
    KILN_SENSE("kiln_sense");

    private final String id;

    Expertise(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<Expertise> parse(String value) {
        if (value == null) {
            return Optional.empty();
        }
        String normalized = value.toLowerCase(Locale.ROOT);
        return Arrays.stream(values()).filter(expertise -> expertise.id.equals(normalized)).findFirst();
    }
}
