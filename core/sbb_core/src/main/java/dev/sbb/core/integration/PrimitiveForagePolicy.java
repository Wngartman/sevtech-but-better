package dev.sbb.core.integration;

import java.util.Set;

/** Pure, deterministic source policy for the first-hour wild-root forage seam. */
public final class PrimitiveForagePolicy {
    private static final Set<String> WILD_ROOT_PLANTS = Set.of(
            "minecraft:dead_bush",
            "minecraft:fern",
            "minecraft:large_fern",
            "minecraft:short_grass",
            "minecraft:tall_grass"
    );

    private PrimitiveForagePolicy() {}

    /**
     * Returns a bounded 0-or-1 drop count. A known twine stage prevents roots from appearing while
     * the player is still cutting their first fibers, and the canonical knife keeps the route tactile.
     */
    public static int potatoDrops(String blockId, boolean canonicalKnife, boolean twineKnown) {
        return canonicalKnife && twineKnown && WILD_ROOT_PLANTS.contains(blockId) ? 1 : 0;
    }
}
