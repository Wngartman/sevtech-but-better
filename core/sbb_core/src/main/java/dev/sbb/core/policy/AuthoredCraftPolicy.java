package dev.sbb.core.policy;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Exact server-side ingredient proofs for progression-critical authored recipes. */
public final class AuthoredCraftPolicy {
    private static final String EMPTY = "";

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
        if (slots.size() != 9) return false;
        return matchesBedRows(slots, 0) || matchesBedRows(slots, 1);
    }

    private static boolean matchesBedRows(List<String> slots, int topRow) {
        for (int index = 0; index < 9; index++) {
            int row = index / 3;
            String expected = row == topRow ? "sbb_core:bedroll"
                    : row == topRow + 1 ? "minecraft:oak_planks" : EMPTY;
            if (!expected.equals(slots.get(index))) return false;
        }
        return true;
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
