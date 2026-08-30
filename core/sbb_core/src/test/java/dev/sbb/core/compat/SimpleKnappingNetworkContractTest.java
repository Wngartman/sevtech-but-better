package dev.sbb.core.compat;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SimpleKnappingNetworkContractTest {
    @Test
    void pinsTheExactProviderHandshakeAndPayloadOrder() {
        assertEquals("recipe_editor_5", SimpleKnappingNetworkContract.NETWORK_VERSION);
        assertEquals(List.of(
                        "simpleknapping:recipe_editor",
                        "simpleknapping:settings",
                        "simpleknapping:recipe_guide"),
                SimpleKnappingNetworkContract.PAYLOAD_IDS);
    }

    @Test
    void adapterIsDedicatedServerOnly() {
        assertTrue(SimpleKnappingNetworkContract.useDedicatedAdapter(true));
        assertFalse(SimpleKnappingNetworkContract.useDedicatedAdapter(false));
    }
}
