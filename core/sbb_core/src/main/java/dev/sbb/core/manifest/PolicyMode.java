package dev.sbb.core.manifest;

import java.util.Locale;

public enum PolicyMode {
    ALLOW,
    DENY,
    STAGE_GATED,
    REPLACE,
    REPORT_ONLY;

    public static PolicyMode parse(String value, PolicyMode fallback) {
        if (value == null) return fallback;
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException ignored) {
            return fallback;
        }
    }
}
