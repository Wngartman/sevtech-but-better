package dev.sbb.core.policy;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeFellingPolicyTest {
    @Test
    void onlyARealBoundedCanopiedBaseCanStart() {
        assertTrue(TreeFellingPolicy.canStart(false, 4, true));
        assertFalse(TreeFellingPolicy.canStart(true, 4, true));
        assertFalse(TreeFellingPolicy.canStart(false, 2, true));
        assertFalse(TreeFellingPolicy.canStart(false, 4, false));
        assertFalse(TreeFellingPolicy.canStart(false, 65, true));
    }

    @Test
    void strikeBudgetScalesWithoutBecomingClickSpam() {
        assertEquals(4, TreeFellingPolicy.requiredStrikes(3));
        assertEquals(5, TreeFellingPolicy.requiredStrikes(4));
        assertEquals(7, TreeFellingPolicy.requiredStrikes(12));
        assertEquals(9, TreeFellingPolicy.requiredStrikes(64));
        assertThrows(IllegalArgumentException.class, () -> TreeFellingPolicy.requiredStrikes(2));
    }

    @Test
    void finalStrikeIsTheOnlyCompletion() {
        int required = TreeFellingPolicy.requiredStrikes(6);
        int strikes = 1; // the placement interaction is the first physical chop
        while (strikes < required) {
            TreeFellingPolicy.StrikeResult result = TreeFellingPolicy.strike(strikes, required);
            assertTrue(result.accepted());
            assertEquals(result.completedStrikes() == required, result.complete());
            assertTrue(result.visualStage() >= 0 && result.visualStage() <= 3);
            strikes = result.completedStrikes();
        }
        assertFalse(TreeFellingPolicy.strike(strikes, required).accepted());
    }
}
