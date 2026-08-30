package dev.sbb.core.compat;

import java.util.List;

/** Exact Simple Knapping 1.1.0 network contract used by the dedicated-server adapter. */
public final class SimpleKnappingNetworkContract {
    public static final String NETWORK_VERSION = "recipe_editor_5";
    public static final List<String> PAYLOAD_IDS = List.of(
            "simpleknapping:recipe_editor",
            "simpleknapping:settings",
            "simpleknapping:recipe_guide");

    private SimpleKnappingNetworkContract() {
    }

    public static boolean useDedicatedAdapter(boolean dedicatedServer) {
        return dedicatedServer;
    }
}
