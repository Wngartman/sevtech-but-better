package dev.sbb.core.integration;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TreeChopEvidenceBridgeTest {
    @Test
    void chargesOneBoundedUseWhenProviderDidNotDamageTheSameHatchet() {
        assertTrue(TreeChopDurabilityPolicy.shouldCharge(
                true, true, true, true, true, 4, 4));
    }

    @Test
    void doesNotDoubleChargeAProviderDamagedHatchet() {
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                true, true, true, true, true, 4, 5));
    }

    @Test
    void rejectsNonFellsAndMismatchedSnapshots() {
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                false, true, true, true, true, 4, 4));
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                true, false, true, true, true, 4, 4));
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                true, true, false, true, true, 4, 4));
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                true, true, true, false, true, 4, 4));
        assertFalse(TreeChopDurabilityPolicy.shouldCharge(
                true, true, true, true, false, 4, 4));
    }
}
