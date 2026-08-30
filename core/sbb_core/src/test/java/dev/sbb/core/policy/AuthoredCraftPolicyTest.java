package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthoredCraftPolicyTest {
    @Test
    void protectedHearthRequiresExactTinderFuelFiberAndStone() {
        assertTrue(AuthoredCraftPolicy.isProtectedHearth(List.of(
                "sbb_core:loose_stone", "minecraft:stick", "sbb_core:plant_fiber", "minecraft:stick")));
        assertFalse(AuthoredCraftPolicy.isProtectedHearth(List.of(
                "minecraft:stick", "sbb_core:plant_fiber", "sbb_core:loose_stone")));
        assertFalse(AuthoredCraftPolicy.isProtectedHearth(List.of(
                "minecraft:stick", "sbb_core:wood_billet", "sbb_core:plant_fiber", "sbb_core:loose_stone")));
        assertFalse(AuthoredCraftPolicy.isProtectedHearth(List.of("minecraft:campfire")));
    }

    @Test
    void properBedRequiresTannedCoverFrameCordageAndFiredPottery() {
        assertTrue(AuthoredCraftPolicy.isProperBed(List.of(
                "sbb_core:treated_hide", "sbb_core:treated_hide", "sbb_core:treated_hide",
                "sbb_core:cordage", "sbb_core:fired_vessel", "sbb_core:cordage",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks")));
        assertFalse(AuthoredCraftPolicy.isProperBed(List.of(
                "sbb_core:bedroll", "sbb_core:bedroll", "sbb_core:bedroll",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks",
                "", "", "")));
    }
}
