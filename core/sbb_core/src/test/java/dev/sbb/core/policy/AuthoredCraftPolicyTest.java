package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthoredCraftPolicyTest {
    @Test
    void protectedHearthRequiresExactTinderFuelFiberAndStone() {
        assertTrue(AuthoredCraftPolicy.isProtectedHearth(List.of(
                "sbb_core:loose_stone", "minecraft:stick", "sbb_core:plant_fiber", "sbb_core:wood_billet")));
        assertFalse(AuthoredCraftPolicy.isProtectedHearth(List.of(
                "minecraft:stick", "minecraft:stick", "sbb_core:plant_fiber", "sbb_core:wood_billet")));
        assertFalse(AuthoredCraftPolicy.isProtectedHearth(List.of("minecraft:campfire")));
    }

    @Test
    void properBedRequiresThreeBedrollsOverThreeOakPlanks() {
        assertTrue(AuthoredCraftPolicy.isProperBed(List.of(
                "sbb_core:bedroll", "sbb_core:bedroll", "sbb_core:bedroll",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks",
                "", "", "")));
        assertTrue(AuthoredCraftPolicy.isProperBed(List.of(
                "", "", "",
                "sbb_core:bedroll", "sbb_core:bedroll", "sbb_core:bedroll",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks")));
        assertFalse(AuthoredCraftPolicy.isProperBed(List.of(
                "minecraft:white_wool", "minecraft:white_wool", "minecraft:white_wool",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks",
                "", "", "")));
    }
}
