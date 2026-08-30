package dev.sbb.core.world;

import dev.sbb.core.policy.SpawnResourcePlan;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SpawnResourceAuditTest {
    @Test
    void allOpeningResourcesProduceMachineReadablePassEvidence() {
        EnumMap<SpawnResourcePlan.Resource, Integer> counts = SpawnResourceAudit.emptyCounts();
        SpawnResourcePlan.requiredResources().forEach(resource -> counts.put(resource, 1));
        SpawnResourceAudit.Result result = new SpawnResourceAudit.Result(42L, 0, 64, 0, 24,
                counts, Map.of(
                SpawnResourcePlan.Resource.LOOSE_STONE, 4,
                SpawnResourcePlan.Resource.LOOSE_FLINT, 6,
                SpawnResourcePlan.Resource.FALLEN_BRANCH, 8,
                SpawnResourcePlan.Resource.FIBER_TUFT, 10));
        assertTrue(result.passed());
        assertTrue(result.summary().contains("SPAWN_AUDIT seed=42"));
        assertTrue(result.summary().contains("finite_food=yes pass=yes"));
    }

    @Test
    void missingFiniteFoodTuftFailsEvenWhenMineralAndWoodInputsExist() {
        EnumMap<SpawnResourcePlan.Resource, Integer> counts = SpawnResourceAudit.emptyCounts();
        counts.put(SpawnResourcePlan.Resource.LOOSE_STONE, 2);
        counts.put(SpawnResourcePlan.Resource.LOOSE_FLINT, 2);
        counts.put(SpawnResourcePlan.Resource.FALLEN_BRANCH, 2);
        SpawnResourceAudit.Result result = new SpawnResourceAudit.Result(99L, 0, 64, 0, 24,
                counts, Map.of());
        assertFalse(result.passed());
        assertTrue(result.summary().endsWith("finite_food=no pass=no"));
    }
}
