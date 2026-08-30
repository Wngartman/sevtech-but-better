package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MilestoneDependencyPolicyTest {
    @Test
    void contractCoversEveryRequiredQuestMilestone() {
        assertEquals(36, MilestoneDependencyPolicy.requiredRoute().size());
    }

    @Test
    void anyOnePhysicalFoodRouteCanConverge() {
        for (Milestone route : Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT)) {
            assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.FOOD_FROM_LAND, Set.of(route)).allowed());
        }
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.FOOD_FROM_LAND, Set.of()).allowed());
    }

    @Test
    void everyOptionalFoodRouteStillRequiresTheAuthoredKnife() {
        for (Milestone route : Set.of(Milestone.FOOD_FROM_WATER, Milestone.FOOD_FROM_FORAGE, Milestone.FOOD_FROM_HUNT)) {
            assertFalse(MilestoneDependencyPolicy.canComplete(route, Set.of()).allowed());
            assertTrue(MilestoneDependencyPolicy.canComplete(route, Set.of(Milestone.PRIMITIVE_KNIFE)).allowed());
        }
    }

    @Test
    void bedrollCannotSetAProgressionReturnPointBeforeTheHungryNight() {
        assertFalse(MilestoneDependencyPolicy.canComplete(
                Milestone.BEDROLL, Set.of(Milestone.TWIST_AND_BIND)).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(
                Milestone.BEDROLL, Set.of(Milestone.TWIST_AND_BIND, Milestone.HUNGRY_NIGHT)).allowed());
    }

    @Test
    void capstoneCannotSkipEitherSettlementOrCastingProof() {
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.COPPER_DAWN,
                Set.of(Milestone.COPPER_PROOF)).allowed());
        assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.COPPER_DAWN,
                Set.of(Milestone.PROPER_BED)).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.COPPER_DAWN,
                EnumSet.of(Milestone.COPPER_PROOF, Milestone.PROPER_BED)).allowed());
    }

    @Test
    void optionalExpertiseDoesNotBecomeARequiredCapabilityGate() {
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.KNAPPING_RHYTHM, Set.of()).allowed());
        assertTrue(MilestoneDependencyPolicy.canComplete(Milestone.VILLAGE_CONTACT, Set.of()).allowed());
    }
}
