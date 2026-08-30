package dev.sbb.core.integration;

import java.util.Set;

/** Pure item-ID policy for the three first-hour food evidence routes. */
public final class PrimitiveFoodPolicy {
    private static final Set<String> FORAGE_PICKUPS = Set.of(
            "minecraft:kelp",
            "minecraft:potato"
    );
    private static final Set<String> FORAGED_FOODS = Set.of(
            "minecraft:apple",
            "minecraft:beetroot",
            "minecraft:carrot",
            "minecraft:dried_kelp",
            "minecraft:glow_berries",
            "minecraft:melon_slice",
            "minecraft:potato",
            "minecraft:sweet_berries"
    );
    private static final Set<String> COOKED_MEALS = Set.of(
            "minecraft:baked_potato",
            "minecraft:cooked_beef",
            "minecraft:cooked_chicken",
            "minecraft:cooked_cod",
            "minecraft:cooked_mutton",
            "minecraft:cooked_porkchop",
            "minecraft:cooked_rabbit",
            "minecraft:cooked_salmon",
            "minecraft:dried_kelp"
    );

    private PrimitiveFoodPolicy() {}

    public static boolean isForagePickup(String itemId) {
        return FORAGE_PICKUPS.contains(itemId);
    }

    public static boolean isForagedFood(String itemId) {
        return FORAGED_FOODS.contains(itemId);
    }

    public static boolean isCookedMeal(String itemId) {
        if (COOKED_MEALS.contains(itemId)) return true;
        int separator = itemId.indexOf(':');
        String path = separator >= 0 ? itemId.substring(separator + 1) : itemId;
        return path.contains("cooked") || path.contains("roasted");
    }
}
