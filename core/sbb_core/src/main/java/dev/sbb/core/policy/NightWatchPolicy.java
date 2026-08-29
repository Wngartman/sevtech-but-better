package dev.sbb.core.policy;

import java.util.Optional;

/** Pure fail-closed continuity tracker for surviving the first Overworld night without logout skipping. */
public final class NightWatchPolicy {
    public static final long NIGHT_START = 13_000L;
    public static final long START_DEADLINE = 13_040L;
    public static final long DAWN_END = 1_000L;
    public static final long MAX_TICK_GAP = 40L;

    private NightWatchPolicy() {}

    public static Update observe(Optional<Watch> current, long day, long timeOfDay, long gameTime) {
        if (timeOfDay >= NIGHT_START) {
            Watch prior = current.orElse(null);
            boolean continuous = prior != null && prior.day() == day
                    && gameTime >= prior.lastGameTime() && gameTime - prior.lastGameTime() <= MAX_TICK_GAP;
            Watch next = continuous
                    ? new Watch(day, gameTime, prior.eligibleFromNightfall())
                    : new Watch(day, gameTime, timeOfDay <= START_DEADLINE);
            return new Update(Optional.of(next), false);
        }
        if (timeOfDay < DAWN_END) {
            Watch prior = current.orElse(null);
            boolean completed = prior != null && prior.day() == day - 1 && prior.eligibleFromNightfall()
                    && gameTime >= prior.lastGameTime() && gameTime - prior.lastGameTime() <= MAX_TICK_GAP;
            return new Update(Optional.empty(), completed);
        }
        return new Update(Optional.empty(), false);
    }

    public record Watch(long day, long lastGameTime, boolean eligibleFromNightfall) {}
    public record Update(Optional<Watch> watch, boolean completedNight) {}
}
