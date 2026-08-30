package dev.sbb.core.integration;

/** Pure idempotency rule for the canonical hatchet charge at a successful TreeChop finish. */
public final class TreeChopDurabilityPolicy {
    private TreeChopDurabilityPolicy() {}

    public static boolean shouldCharge(boolean felled, boolean canonicalHatchet,
                                       boolean matchingOperation, boolean sameStack,
                                       boolean damageable, int startingDamage, int currentDamage) {
        return felled && canonicalHatchet && matchingOperation && sameStack && damageable
                && startingDamage >= 0 && currentDamage == startingDamage;
    }
}
