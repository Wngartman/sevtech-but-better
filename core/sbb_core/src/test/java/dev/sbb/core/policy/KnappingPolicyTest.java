package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KnappingPolicyTest {
    @Test
    void requiresAPlacedDryWorkpieceOnTopOfSturdySupport() {
        assertTrue(KnappingPolicy.canPlace(true, true, true, true));
        assertFalse(KnappingPolicy.canPlace(false, true, true, true));
        assertFalse(KnappingPolicy.canPlace(true, false, true, true));
        assertFalse(KnappingPolicy.canPlace(true, true, false, true));
        assertFalse(KnappingPolicy.canPlace(true, true, true, false));
    }

    @Test
    void threeDeterministicPercussorStrikesCompleteOneFlake() {
        int strikes = 0;
        for (int expected = 1; expected <= KnappingPolicy.REQUIRED_STRIKES; expected++) {
            KnappingPolicy.StrikeResult result = KnappingPolicy.strike(strikes, true);
            assertTrue(result.accepted());
            assertEquals(expected, result.completedStrikes());
            assertEquals(expected == KnappingPolicy.REQUIRED_STRIKES, result.complete());
            strikes = result.completedStrikes();
        }
        assertFalse(KnappingPolicy.strike(strikes, true).accepted());
    }

    @Test
    void emptyHandOrFlintClickCannotAdvanceTheWorkpiece() {
        KnappingPolicy.StrikeResult result = KnappingPolicy.strike(1, false);
        assertFalse(result.accepted());
        assertEquals(1, result.completedStrikes());
    }
}
