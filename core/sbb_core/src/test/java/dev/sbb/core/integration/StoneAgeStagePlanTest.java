package dev.sbb.core.integration;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoneAgeStagePlanTest {
    @Test
    void accessTokensAreTheExactOrderedFirstHourProjection() {
        var entries = StoneAgeStagePlan.entries();
        assertEquals(List.of(
                "sbb:awakened", "sbb:stone_knowledge", "sbb:edge_knowledge", "sbb:knife_knowledge",
                "sbb:fiber_knowledge", "sbb:twine_knowledge", "sbb:food_knowledge",
                "sbb:firecraft_knowledge", "sbb:cooking_knowledge", "sbb:night_knowledge",
                "sbb:hatchet_knowledge", "sbb:woodcraft_knowledge"
        ), entries.stream().map(StoneAgeStagePlan.Entry::stageId).toList());
        assertEquals(List.of(
                Milestone.AWAKENED, Milestone.READ_THE_LAND, Milestone.CUTTING_EDGE,
                Milestone.PRIMITIVE_KNIFE, Milestone.FIBERS_OF_LIFE, Milestone.TWIST_AND_BIND,
                Milestone.FOOD_FROM_LAND, Milestone.FIRE_BY_DESIGN, Milestone.FIRST_COOKED_MEAL,
                Milestone.HUNGRY_NIGHT, Milestone.HATCHET, Milestone.FIRST_TREE
        ), entries.stream().map(StoneAgeStagePlan.Entry::milestone).toList());
        assertEquals(entries.size(), new HashSet<>(entries.stream().map(StoneAgeStagePlan.Entry::stageId).toList()).size());
        assertTrue(entries.stream().allMatch(entry -> entry.stageId().matches("sbb:[a-z0-9_]+")));
        assertFalse(entries.stream().anyMatch(entry -> entry.stageId().equals("sbb:controlled_heat_future")));
    }

    @Test
    void mappingIsOneWayAndLegacyMilestonesHaveNoAccessToken() {
        assertEquals("sbb:cooking_knowledge", StoneAgeStagePlan.stageFor(Milestone.FIRST_COOKED_MEAL).orElseThrow());
        assertEquals("sbb:night_knowledge", StoneAgeStagePlan.stageFor(Milestone.HUNGRY_NIGHT).orElseThrow());
        assertTrue(StoneAgeStagePlan.stageFor(Milestone.PIT_KILN_BUILT).isEmpty());
        assertTrue(StoneAgeStagePlan.stageFor(Milestone.COPPER_DAWN).isEmpty());
        assertTrue(StoneAgeStagePlan.stageFor(Milestone.VILLAGE_CONTACT).isEmpty());
    }
}
