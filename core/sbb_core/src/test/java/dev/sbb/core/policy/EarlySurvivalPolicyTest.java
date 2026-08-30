package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EarlySurvivalPolicyTest {
    @Test
    void onlyFrictionProofCanLightAnAuthoredHearth() {
        assertTrue(FireIgnitionPolicy.canIgnite(true, true, false).allowed());
        assertFalse(FireIgnitionPolicy.canIgnite(true, false, false).allowed());
        assertFalse(FireIgnitionPolicy.canIgnite(false, true, false).allowed());
        assertFalse(FireIgnitionPolicy.canIgnite(true, true, true).allowed());
        assertTrue(FireIgnitionPolicy.mustExtinguish(true, true, false));
        assertFalse(FireIgnitionPolicy.mustExtinguish(true, true, true));
    }

    @Test
    void shelterAllowsOneDoorwayButNotAnOpenLeanTo() {
        assertTrue(ShelterPolicy.evaluate(true, true, 5, 3).allowed());
        assertFalse(ShelterPolicy.evaluate(true, true, 4, 4).allowed());
        assertFalse(ShelterPolicy.evaluate(true, true, 9, 2).allowed());
        assertFalse(ShelterPolicy.evaluate(false, true, 9, 4).allowed());
    }

    @Test
    void pickupEvidenceUsesOriginalMinusCurrentAndFailsClosedOnIdentityChange() {
        assertEquals(3, FoodEvidencePolicy.admittedPickedCount(
                "sbb_core:raw_cut_meat", "sbb_core:raw_cut_meat", 5, "sbb_core:raw_cut_meat", 2));
        assertEquals(5, FoodEvidencePolicy.admittedPickedCount(
                "sbb_core:raw_cut_meat", "sbb_core:raw_cut_meat", 5, "minecraft:air", 0));
        assertEquals(0, FoodEvidencePolicy.admittedPickedCount(
                "sbb_core:raw_cut_meat", "sbb_core:raw_cut_meat", 5, "minecraft:beef", 2));
        assertEquals(0, FoodEvidencePolicy.admittedPickedCount(
                "sbb_core:raw_cut_meat", "minecraft:beef", 5, "minecraft:air", 0));
    }

    @Test
    void repeatedTrapEvidenceIsPersistedAndIdempotent() {
        var second = FoodEvidencePolicy.nextObservation(Set.of("fish_trap_service_1"), "fish_trap_service_", 3);
        assertEquals("fish_trap_service_2", second.nextObservation().orElseThrow());
        assertEquals(2, second.countAfter());
        assertFalse(second.thresholdMet());

        var third = FoodEvidencePolicy.nextObservation(Set.of("fish_trap_service_1", "fish_trap_service_2"),
                "fish_trap_service_", 3);
        assertEquals(3, third.countAfter());
        assertTrue(third.thresholdMet());

        var complete = FoodEvidencePolicy.nextObservation(Set.of(
                "fish_trap_service_1", "fish_trap_service_2", "fish_trap_service_3"), "fish_trap_service_", 3);
        assertTrue(complete.nextObservation().isEmpty());
        assertTrue(complete.thresholdMet());
    }
}
