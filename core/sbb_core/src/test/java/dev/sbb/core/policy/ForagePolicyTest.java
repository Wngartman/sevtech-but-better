package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ForagePolicyTest {
    @Test
    void temperateCoarseAndMushroomGroundExhaustToPath() {
        for (String id : new String[]{"minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt",
                "minecraft:podzol", "minecraft:mycelium", "minecraft:rooted_dirt"}) {
            ForagePolicy.Yield forageYield = ForagePolicy.forSurface(id).orElseThrow();
            assertEquals(ForagePolicy.Replacement.DIRT_PATH, forageYield.replacement(), id);
            assertTrue(forageYield.fiber() > 0 && forageYield.roots() > 0, id);
        }
    }

    @Test
    void desertAndBadlandsGroundAreFiniteFoodRoutes() {
        assertEquals(ForagePolicy.Replacement.SANDSTONE,
                ForagePolicy.forSurface("minecraft:sand").orElseThrow().replacement());
        assertEquals(ForagePolicy.Replacement.RED_SANDSTONE,
                ForagePolicy.forSurface("minecraft:red_sand").orElseThrow().replacement());
        assertEquals(ForagePolicy.Replacement.AIR,
                ForagePolicy.forSurface("minecraft:dead_bush").orElseThrow().replacement());
    }

    @Test
    void replacementsCannotBeForagedAgain() {
        for (String id : new String[]{"minecraft:dirt_path", "minecraft:sandstone", "minecraft:red_sandstone", "minecraft:air"}) {
            assertTrue(ForagePolicy.forSurface(id).isEmpty(), id);
        }
    }

    @Test
    void snowLayerDelegatesOnlyToSupportedGround() {
        assertTrue(ForagePolicy.belowSnowLayer("minecraft:grass_block").isPresent());
        assertTrue(ForagePolicy.belowSnowLayer("minecraft:stone").isEmpty());
    }
}
