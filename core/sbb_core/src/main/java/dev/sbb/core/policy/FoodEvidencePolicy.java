package dev.sbb.core.policy;

import java.util.Optional;
import java.util.Set;

/** Pure arithmetic for transfer evidence and persisted repeated-food observations. */
public final class FoodEvidencePolicy {
    private FoodEvidencePolicy() {}

    public static int admittedPickedCount(String admittedItemId, String originalItemId, int originalCount,
                                          String currentItemId, int currentCount) {
        if (admittedItemId == null || !admittedItemId.equals(originalItemId)) return 0;
        if (originalCount <= 0 || currentCount < 0 || currentCount > originalCount) return 0;
        if (currentCount > 0 && !originalItemId.equals(currentItemId)) return 0;
        return originalCount - currentCount;
    }

    public static CountPlan nextObservation(Set<String> observations, String prefix, int requiredCount) {
        if (requiredCount < 1) throw new IllegalArgumentException("required count must be positive");
        int present = 0;
        String next = null;
        for (int index = 1; index <= requiredCount; index++) {
            String key = prefix + index;
            if (observations.contains(key)) present++;
            else if (next == null) next = key;
        }
        int countAfter = Math.min(requiredCount, present + (next == null ? 0 : 1));
        return new CountPlan(Optional.ofNullable(next), countAfter, countAfter >= requiredCount);
    }

    public record CountPlan(Optional<String> nextObservation, int countAfter, boolean thresholdMet) {}
}
