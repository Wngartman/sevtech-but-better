package dev.sbb.core.policy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Exact server-side ingredient proofs for progression-critical authored recipes. */
public final class AuthoredCraftPolicy {
    private AuthoredCraftPolicy() {}

    public static boolean isProtectedHearth(List<String> slots) {
        Map<String, Integer> counts = occupiedCounts(slots);
        return counts.equals(Map.of(
                "minecraft:stick", 1,
                "sbb_core:wood_billet", 1,
                "sbb_core:plant_fiber", 1,
                "sbb_core:loose_stone", 1
        ));
    }

    public static boolean isProperBed(List<String> slots) {
        return slots.size() == 9 && slots.equals(List.of(
                "sbb_core:treated_hide", "sbb_core:treated_hide", "sbb_core:treated_hide",
                "sbb_core:cordage", "sbb_core:fired_vessel", "sbb_core:cordage",
                "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks"
        ));
    }

    private static Map<String, Integer> occupiedCounts(List<String> slots) {
        Map<String, Integer> counts = new HashMap<>();
        for (String slot : slots) {
            if (slot == null || slot.isEmpty()) continue;
            counts.merge(slot, 1, Integer::sum);
        }
        return counts;
    }
}
