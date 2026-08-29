package dev.sbb.core.state;

/** Persisted identity of a validated authored hearth. */
public record HearthLocation(String dimension, int x, int y, int z) {
    public HearthLocation {
        if (dimension == null || dimension.isBlank()) throw new IllegalArgumentException("hearth dimension is required");
    }
}
