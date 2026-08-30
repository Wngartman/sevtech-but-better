package dev.sbb.core.policy;

import dev.sbb.core.state.Milestone;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CopperCastingPolicyTest {
    private static final Set<Milestone> READY = Set.of(
            Milestone.HIGH_HEAT_KILN, Milestone.PREPARED_COPPER, Milestone.CHARCOAL,
            Milestone.PIT_KILN, Milestone.STONE_TOOLS, Milestone.PROSPECTING,
            Milestone.GRIND_AND_CRUSH);

    @Test
    void ordinaryPitKilnCannotCastPreparedCopper() {
        assertFalse(CopperCastingPolicy.canStart(false, READY, true, true, true, true).allowed());
    }

    @Test
    void everyPhysicalChargeIsRequired() {
        assertFalse(CopperCastingPolicy.canStart(true, READY, false, true, true, true).allowed());
        assertFalse(CopperCastingPolicy.canStart(true, READY, true, false, true, true).allowed());
        assertFalse(CopperCastingPolicy.canStart(true, READY, true, true, false, true).allowed());
        assertFalse(CopperCastingPolicy.canStart(true, READY, true, true, true, false).allowed());
    }

    @Test
    void preparedChargeAndCompleteToolingCanStart() {
        assertTrue(CopperCastingPolicy.canStart(true, READY, true, true, true, true).allowed());
    }

    @Test
    void possessionCannotReplaceTeamKnowledge() {
        assertFalse(CopperCastingPolicy.canStart(true, Set.of(), true, true, true, true).allowed());
    }
}
