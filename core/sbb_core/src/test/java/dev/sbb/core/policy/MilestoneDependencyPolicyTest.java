package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MilestoneDependencyPolicyTest {
    @Test
    void contractContainsOnlyTheThirteenFirstHourMilestones() {
        assertEquals(Set.of(
                Milestone.AWAKENED, Milestone.READ_THE_LAND, Milestone.FALLEN_WOOD,
                Milestone.CUTTING_EDGE, Milestone.PRIMITIVE_KNIFE, Milestone.FIBERS_OF_LIFE,
                Milestone.TWIST_AND_BIND, Milestone.FOOD_FROM_LAND, Milestone.FIRE_BY_DESIGN,
                Milestone.FIRST_COOKED_MEAL, Milestone.HUNGRY_NIGHT, Milestone.HATCHET,
                Milestone.FIRST_TREE
        ), MilestoneDependencyPolicy.requiredRoute().keySet());
    }

    @Test
    void anyOnePhysicalFoodRouteCanConverge() {
        for (Milestone route : Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT)) {
            assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.FOOD_FROM_LAND, Set.of(route)).allowed());
        }
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.FOOD_FROM_LAND, Set.of()).allowed());
    }

    @Test
    void everyFoodRouteRequiresTheCanonicalKnife() {
        for (Milestone route : Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT)) {
            assertFalse(MilestoneDependencyPolicy.canComplete(route, Set.of()).allowed());
            assertTrue(MilestoneDependencyPolicy.canComplete(route, Set.of(Milestone.PRIMITIVE_KNIFE)).allowed());
        }
    }

    @Test
    void knifeFiberAndTwineFollowTheNewPhysicalOrder() {
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.PRIMITIVE_KNIFE,
                Set.of(Milestone.CUTTING_EDGE)).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.PRIMITIVE_KNIFE,
                Set.of(Milestone.CUTTING_EDGE, Milestone.FALLEN_WOOD)).allowed());
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.FIBERS_OF_LIFE,
                Set.of(Milestone.AWAKENED)).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.FIBERS_OF_LIFE,
                Set.of(Milestone.PRIMITIVE_KNIFE)).allowed());
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.TWIST_AND_BIND, Set.of()).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.TWIST_AND_BIND,
                Set.of(Milestone.FIBERS_OF_LIFE)).allowed());
    }

    @Test
    void fireAndHatchetCannotSkipTheirFirstHourPrerequisites() {
        Set<Milestone> fireProof = Set.of(Milestone.FOOD_FROM_LAND, Milestone.FALLEN_WOOD,
                Milestone.TWIST_AND_BIND);
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.FIRE_BY_DESIGN, fireProof).allowed());
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.FIRE_BY_DESIGN,
                Set.of(Milestone.FOOD_FROM_LAND, Milestone.FALLEN_WOOD)).allowed());

        Set<Milestone> hatchetProof = Set.of(Milestone.HUNGRY_NIGHT, Milestone.CUTTING_EDGE,
                Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD);
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.HATCHET, hatchetProof).allowed());
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.HATCHET,
                Set.of(Milestone.CUTTING_EDGE, Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD)).allowed());
    }

    @Test
    void laterAndOptionalLegacyMilestonesAreTombstones() {
        for (Milestone legacy : Set.of(Milestone.BEDROLL, Milestone.WORKING_STUMP,
                Milestone.PIT_KILN, Milestone.COPPER_DAWN, Milestone.KNAPPING_RHYTHM,
                Milestone.VILLAGE_CONTACT)) {
            assertFalse(MilestoneDependencyPolicy.canComplete(legacy, Set.of()).allowed(), legacy.id());
        }
    }
}
