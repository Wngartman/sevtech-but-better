package dev.sbb.core.policy;

import java.util.Optional;

/** Pure finite-surface policy for seed-safe opening forage. Every successful outcome exhausts that block. */
public final class ForagePolicy {
    private ForagePolicy() {}

    public static Optional<Yield> forSurface(String blockId) {
        return switch (blockId) {
            case "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:podzol",
                    "minecraft:mycelium", "minecraft:rooted_dirt" -> Optional.of(new Yield(Replacement.DIRT_PATH, 2, 1, 0));
            case "minecraft:sand" -> Optional.of(new Yield(Replacement.SANDSTONE, 1, 1, 0));
            case "minecraft:red_sand" -> Optional.of(new Yield(Replacement.RED_SANDSTONE, 1, 1, 0));
            case "minecraft:dead_bush" -> Optional.of(new Yield(Replacement.AIR, 2, 1, 1));
            default -> Optional.empty();
        };
    }

    public static Optional<Yield> belowSnowLayer(String blockId) {
        return switch (blockId) {
            case "minecraft:grass_block", "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:podzol",
                    "minecraft:mycelium", "minecraft:rooted_dirt" -> Optional.of(new Yield(Replacement.DIRT_PATH, 2, 1, 0));
            default -> Optional.empty();
        };
    }

    public enum Replacement { AIR, DIRT_PATH, SANDSTONE, RED_SANDSTONE }

    public record Yield(Replacement replacement, int fiber, int roots, int sticks) {
        public Yield {
            if (fiber < 0 || roots < 0 || sticks < 0) throw new IllegalArgumentException("forage drops cannot be negative");
        }
    }
}
