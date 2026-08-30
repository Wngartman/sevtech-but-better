package dev.sbb.core.integration;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StoneAgeStagePlanTest {
    @Test
    void accessTokensAreUniqueNamespacedAndOrderedFromRootToCapstone() {
        var entries = StoneAgeStagePlan.entries();
        assertEquals(17, entries.size());
        assertEquals(Milestone.AWAKENED, entries.getFirst().milestone());
        assertEquals("sbb:age_1_dawn", entries.getLast().stageId());
        assertEquals(entries.size(), new HashSet<>(entries.stream().map(StoneAgeStagePlan.Entry::stageId).toList()).size());
        assertTrue(entries.stream().allMatch(entry -> entry.stageId().matches("sbb:[a-z0-9_]+")));
    }

    @Test
    void mappingIsOneWayAndContainsOnlyCapabilityMilestones() {
        assertEquals("sbb:pottery_knowledge", StoneAgeStagePlan.stageFor(Milestone.PIT_KILN_BUILT).orElseThrow());
        assertEquals("sbb:night_knowledge", StoneAgeStagePlan.stageFor(Milestone.HUNGRY_NIGHT).orElseThrow());
        assertTrue(StoneAgeStagePlan.stageFor(Milestone.FIRST_COOKED_MEAL).isEmpty());
        assertTrue(StoneAgeStagePlan.stageFor(Milestone.VILLAGE_CONTACT).isEmpty());
    }
}
