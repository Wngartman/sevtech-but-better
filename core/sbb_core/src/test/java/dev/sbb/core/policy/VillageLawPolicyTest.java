package dev.sbb.core.policy;

import dev.sbb.core.state.CrimeType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VillageLawPolicyTest {
    @Test
    void negativeReputationChangesTradeBeforeEventuallyRefusingIt() {
        assertEquals(VillageLawPolicy.TradeAccess.NORMAL, VillageLawPolicy.tradeAccess(0));
        assertEquals(VillageLawPolicy.TradeAccess.WARY, VillageLawPolicy.tradeAccess(-1));
        assertEquals(VillageLawPolicy.TradeAccess.REFUSED, VillageLawPolicy.tradeAccess(-40));
    }

    @Test
    void seriousHarmAlertsGolemAndRestitutionCanEndAnger() {
        assertFalse(VillageLawPolicy.alertsGolem(CrimeType.CROP_THEFT));
        assertTrue(VillageLawPolicy.alertsGolem(CrimeType.LIVESTOCK_HARM));
        assertTrue(VillageLawPolicy.golemAngerTicks(CrimeType.MURDER)
                > VillageLawPolicy.golemAngerTicks(CrimeType.LIVESTOCK_HARM));
        assertEquals(200, VillageLawPolicy.golemAngerTicksAfterRestitution(-20));
        assertEquals(0, VillageLawPolicy.golemAngerTicksAfterRestitution(0));
    }
}
