package dev.sbb.core.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrimitiveFoodPolicyTest {
    @Test
    void kelpProvidesACompleteVanillaForageToCampfireMealPath() {
        assertTrue(PrimitiveFoodPolicy.isForagePickup("minecraft:kelp"));
        assertFalse(PrimitiveFoodPolicy.isCookedMeal("minecraft:kelp"));
        assertTrue(PrimitiveFoodPolicy.isForagedFood("minecraft:dried_kelp"));
        assertTrue(PrimitiveFoodPolicy.isCookedMeal("minecraft:dried_kelp"));
    }

    @Test
    void potatoProvidesALandForageToCampfireMealPath() {
        assertTrue(PrimitiveFoodPolicy.isForagePickup("minecraft:potato"));
        assertTrue(PrimitiveFoodPolicy.isForagedFood("minecraft:potato"));
        assertFalse(PrimitiveFoodPolicy.isCookedMeal("minecraft:potato"));
        assertTrue(PrimitiveFoodPolicy.isCookedMeal("minecraft:baked_potato"));
    }

    @Test
    void existingVanillaAndProviderCookedMealsRemainRecognized() {
        assertTrue(PrimitiveFoodPolicy.isCookedMeal("minecraft:cooked_cod"));
        assertTrue(PrimitiveFoodPolicy.isCookedMeal("butchercraft:cooked_beef_ribs"));
        assertTrue(PrimitiveFoodPolicy.isCookedMeal("example:roasted_roots"));
        assertFalse(PrimitiveFoodPolicy.isCookedMeal("minecraft:sweet_berries"));
    }
}
