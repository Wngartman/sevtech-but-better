package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpeningMaterialPolicyTest {
    @Test
    void completedTransfersMapOnlyCanonicalOpeningEvidence() {
        assertEquals(Set.of(Milestone.FALLEN_WOOD),
                OpeningMaterialPolicy.pickupMilestones(true, false, 1));
        assertEquals(Set.of(Milestone.FIBERS_OF_LIFE),
                OpeningMaterialPolicy.pickupMilestones(false, true, 1));
        assertEquals(Set.of(), OpeningMaterialPolicy.pickupMilestones(false, false, 1));
        assertEquals(Set.of(), OpeningMaterialPolicy.pickupMilestones(true, true, 0),
                "a collision without an inventory transfer must not advance either milestone");
    }
}
