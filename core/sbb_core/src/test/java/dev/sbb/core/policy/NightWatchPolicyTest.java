package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NightWatchPolicyTest {
    @Test
    void continuousNightfallToDawnCompletes() {
        NightWatchPolicy.Update watch = NightWatchPolicy.observe(Optional.empty(), 4, 13_000, 100);
        long gameTime = 100;
        for (long time = 13_020; time < 24_000; time += 20) {
            gameTime += 20;
            watch = NightWatchPolicy.observe(watch.watch(), 4, time, gameTime);
        }
        NightWatchPolicy.Update dawn = NightWatchPolicy.observe(watch.watch(), 5, 0, gameTime + 20);
        assertTrue(dawn.completedNight());
    }

    @Test
    void lateArrivalOrLogoutGapFailsClosed() {
        NightWatchPolicy.Update late = NightWatchPolicy.observe(Optional.empty(), 4, 14_000, 1_000);
        NightWatchPolicy.Update dawnAfterLateArrival = NightWatchPolicy.observe(late.watch(), 5, 0, 11_000);
        assertFalse(dawnAfterLateArrival.completedNight());

        NightWatchPolicy.Update start = NightWatchPolicy.observe(Optional.empty(), 4, 13_000, 100);
        NightWatchPolicy.Update afterGap = NightWatchPolicy.observe(start.watch(), 4, 14_000, 1_000);
        NightWatchPolicy.Update dawnAfterGap = NightWatchPolicy.observe(afterGap.watch(), 5, 0, 11_000);
        assertFalse(dawnAfterGap.completedNight());
    }

    @Test
    void deathOrRespawnResetCannotReusePreDeathContinuity() {
        NightWatchPolicy.Update beforeDeath = NightWatchPolicy.observe(Optional.empty(), 4, 13_000, 100);
        Optional<NightWatchPolicy.Watch> clearedOnDeath = Optional.empty();
        NightWatchPolicy.Update afterRespawn = NightWatchPolicy.observe(clearedOnDeath, 4, 23_000, 120);
        NightWatchPolicy.Update dawn = NightWatchPolicy.observe(afterRespawn.watch(), 5, 0, 140);
        assertTrue(beforeDeath.watch().isPresent());
        assertFalse(dawn.completedNight(), "a death/respawn reset must require a new complete night");
    }
}
