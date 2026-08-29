package dev.sbb.core.state;

import java.util.UUID;

public record CrimeRecord(UUID offender, String villageId, CrimeType type, long gameTime, boolean witnessed,
                          boolean restituted) {
    public CrimeRecord withRestitution() {
        return new CrimeRecord(offender, villageId, type, gameTime, witnessed, true);
    }
}
