package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import static dev.sbb.core.policy.ReactiveLivestockPolicy.Reaction.FLEE;
import static dev.sbb.core.policy.ReactiveLivestockPolicy.Reaction.LIMITED_DEFENSE;
import static dev.sbb.core.policy.ReactiveLivestockPolicy.Reaction.NONE;
import static dev.sbb.core.policy.ReactiveLivestockPolicy.Reaction.TEMPORARY_DEFENSE;
import static dev.sbb.core.policy.ReactiveLivestockPolicy.Reaction.WEAK_SCATTER;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReactiveLivestockPolicyTest {
    @Test
    void passiveAnimalsNeverReactWithoutPlayerProvocation() {
        for (ReactiveLivestockPolicy.Species species : ReactiveLivestockPolicy.Species.values()) {
            assertEquals(NONE, ReactiveLivestockPolicy.reaction(species, true, true, true, true, false));
        }
    }

    @Test
    void adultCattleAndPigsTemporarilyDefendTheirHerd() {
        assertEquals(TEMPORARY_DEFENSE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.COW, true, true, false, false, true));
        assertEquals(TEMPORARY_DEFENSE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.PIG, true, false, true, false, true));
        assertEquals(FLEE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.PIG, false, true, true, true, true));
    }

    @Test
    void smallerAnimalsUseBoundedSpeciesAppropriateResponses() {
        assertEquals(LIMITED_DEFENSE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.SHEEP, true, true, true, true, true));
        assertEquals(FLEE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.SHEEP, true, true, false, true, true));
        assertEquals(WEAK_SCATTER, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.CHICKEN, true, true, true, true, true));
        assertEquals(FLEE, ReactiveLivestockPolicy.reaction(
                ReactiveLivestockPolicy.Species.RABBIT, true, true, true, true, true));
    }

    @Test
    void defenseExpiresInsteadOfCreatingPermanentHostility() {
        assertTrue(ReactiveLivestockPolicy.active(99, 100));
        assertFalse(ReactiveLivestockPolicy.active(100, 100));
    }
}
