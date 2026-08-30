package dev.sbb.core.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PrimitiveForagePolicyTest {
    @Test
    void admittedWildRootPlantsYieldExactlyOnePotato() {
        for (String blockId : new String[]{
                "minecraft:dead_bush",
                "minecraft:fern",
                "minecraft:large_fern",
                "minecraft:short_grass",
                "minecraft:tall_grass"
        }) {
            assertEquals(1, PrimitiveForagePolicy.potatoDrops(blockId, true, true), blockId);
        }
    }

    @Test
    void routeFailsClosedWithoutKnifeTwineOrAnAdmittedPlant() {
        assertEquals(0, PrimitiveForagePolicy.potatoDrops("minecraft:fern", false, true));
        assertEquals(0, PrimitiveForagePolicy.potatoDrops("minecraft:fern", true, false));
        assertEquals(0, PrimitiveForagePolicy.potatoDrops("minecraft:dandelion", true, true));
        assertEquals(0, PrimitiveForagePolicy.potatoDrops("minecraft:oak_leaves", true, true));
    }
}
