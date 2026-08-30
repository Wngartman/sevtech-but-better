package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnResourcePlanTest {
    @Test
    void requiredPlanCoversAllFourOpeningMaterials() {
        assertEquals(4, SpawnResourcePlan.requiredResources().size());
        assertTrue(SpawnResourcePlan.requiredResources().contains(SpawnResourcePlan.Resource.LOOSE_STONE));
        assertTrue(SpawnResourcePlan.requiredResources().contains(SpawnResourcePlan.Resource.LOOSE_FLINT));
        assertTrue(SpawnResourcePlan.requiredResources().contains(SpawnResourcePlan.Resource.FALLEN_BRANCH));
        assertTrue(SpawnResourcePlan.requiredResources().contains(SpawnResourcePlan.Resource.FIBER_TUFT));
        assertFalse(SpawnResourcePlan.Resource.CLAY_LUMP.requiredForSpawnSafety());
    }

    @Test
    void candidatesAreDeterministicUniqueAndBounded() {
        for (SpawnResourcePlan.Resource resource : SpawnResourcePlan.Resource.values()) {
            var first = SpawnResourcePlan.candidates(resource);
            var second = SpawnResourcePlan.candidates(resource);
            assertEquals(first, second, resource.name());
            assertEquals(first.size(), new HashSet<>(first).size(), resource.name());
            assertTrue(first.size() >= 2_000, resource.name());
            assertTrue(first.stream().allMatch(offset -> offset.chebyshevRadius() >= SpawnResourcePlan.MIN_RADIUS
                    && offset.chebyshevRadius() <= SpawnResourcePlan.MAX_RADIUS), resource.name());
        }
    }
}
