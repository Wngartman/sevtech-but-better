package dev.sbb.core.policy;

/** Pure preservation rule used by periodic inventory transfer enforcement. */
public final class QuarantinePolicy {
    private QuarantinePolicy() {}

    public static Plan plan(boolean denied, int stackCount, boolean personalStorageSlotAvailable) {
        if (!denied || stackCount <= 0) return new Plan(0, stackCount, false);
        if (!personalStorageSlotAvailable) return new Plan(0, stackCount, true);
        return new Plan(stackCount, 0, false);
    }

    public record Plan(int movedToRecoverableStorage, int leftInInventory, boolean storageFull) {
        public int totalPreserved() {
            return movedToRecoverableStorage + leftInInventory;
        }
    }
}
