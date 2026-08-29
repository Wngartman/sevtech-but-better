package dev.sbb.core.state;

public enum CrimeType {
    TRESPASS(2),
    CROP_THEFT(8),
    CONTAINER_THEFT(12),
    BED_MISUSE(6),
    PROPERTY_DAMAGE(15),
    LIVESTOCK_HARM(20),
    ASSAULT(35),
    MURDER(80),
    STOLEN_PROPERTY_LAUNDERING(18);

    private final int severity;

    CrimeType(int severity) {
        this.severity = severity;
    }

    public int severity() {
        return severity;
    }
}
