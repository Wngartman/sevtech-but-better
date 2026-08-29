package dev.sbb.core.state;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

public enum MobProfile {
    EARLY_VULNERABILITY("early_vulnerability"),
    ORGANIZED_THREATS("organized_threats");

    private final String id;

    MobProfile(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }

    public static Optional<MobProfile> parse(String value) {
        if (value == null) return Optional.empty();
        String normalized = value.toLowerCase(Locale.ROOT);
        if (normalized.equals("early")) return Optional.of(EARLY_VULNERABILITY);
        if (normalized.equals("settlement")) return Optional.of(ORGANIZED_THREATS);
        return Arrays.stream(values()).filter(profile -> profile.id.equals(normalized)).findFirst();
    }
}
