package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MobSpawnGracePolicyTest {
    @Test
    void recentJoinSuppressesOnlyNearbyEquipmentForFiveMinutes() {
        assertTrue(MobSpawnGracePolicy.suppressOrganizedEquipment(1_000, 1_000, 0));
        assertTrue(MobSpawnGracePolicy.suppressOrganizedEquipment(6_999, 1_000,
                MobSpawnGracePolicy.RADIUS_SQUARED));
        assertFalse(MobSpawnGracePolicy.suppressOrganizedEquipment(7_000, 1_000, 0));
        assertFalse(MobSpawnGracePolicy.suppressOrganizedEquipment(1_001, 1_000,
                MobSpawnGracePolicy.RADIUS_SQUARED + 0.01));
        assertFalse(MobSpawnGracePolicy.suppressOrganizedEquipment(999, 1_000, 0));
    }
}
