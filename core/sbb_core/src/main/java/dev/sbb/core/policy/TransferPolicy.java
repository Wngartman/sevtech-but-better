package dev.sbb.core.policy;

import java.util.UUID;

public final class TransferPolicy {
    private TransferPolicy() {}

    public record StolenOrigin(String villageId, UUID thief, long gameTime) {}

    public enum TransferResult {
        CLEAN,
        RETURN_TO_VILLAGE,
        RECEIVER_WARNED,
        CIVILIZATION_LAUNDERING_HOOK
    }

    /** Theft remains attributed to the thief; a receiver becomes implicated only after knowing integration. */
    public static TransferResult evaluate(StolenOrigin origin, UUID receiver, boolean inOriginVillage,
                                          boolean receiverHasBeenWarned, boolean enteringSharedInfrastructure) {
        if (origin == null) return TransferResult.CLEAN;
        if (inOriginVillage) return TransferResult.RETURN_TO_VILLAGE;
        if (enteringSharedInfrastructure && receiverHasBeenWarned) return TransferResult.CIVILIZATION_LAUNDERING_HOOK;
        if (!origin.thief().equals(receiver)) return TransferResult.RECEIVER_WARNED;
        return TransferResult.CLEAN;
    }
}
