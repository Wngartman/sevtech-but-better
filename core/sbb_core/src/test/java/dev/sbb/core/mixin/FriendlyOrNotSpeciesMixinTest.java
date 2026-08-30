package dev.sbb.core.mixin;

import dev.sbb.core.compat.FriendlyOrNotSpeciesPolicy;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FriendlyOrNotSpeciesMixinTest {
    @Test
    void admitsOnlyAdultCowsAndPigs() {
        assertFalse(FriendlyOrNotSpeciesPolicy.class.getPackageName().startsWith("dev.sbb.core.mixin"),
                "runtime helpers referenced by a transformed class cannot live in the owned mixin package");
        assertTrue(FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(true, false, false));
        assertTrue(FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(false, true, false));

        assertFalse(FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(true, false, true));
        assertFalse(FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(false, true, true));
        assertFalse(FriendlyOrNotSpeciesPolicy.allowsOpeningRetaliation(false, false, false));
    }
}
