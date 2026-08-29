package dev.sbb.core.policy;

import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.CrimeType;
import dev.sbb.core.state.MobProfile;
import dev.sbb.core.state.ReputationBand;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VillageAndMobPolicyTest {
    @Test
    void minorUnwitnessedActionWarnsButDoesNotBecomeGlobalCrime() {
        assertEquals(VillageLawPolicy.Response.WARNING_AND_CANCEL,
                VillageLawPolicy.responseFor(ReputationBand.OUTSIDER, CrimeType.CROP_THEFT, false));
        assertEquals(VillageLawPolicy.Response.RECORD_WITNESSED_CRIME,
                VillageLawPolicy.responseFor(ReputationBand.OUTSIDER, CrimeType.CROP_THEFT, true));
        assertEquals(VillageLawPolicy.Response.RECORD_WITNESSED_CRIME,
                VillageLawPolicy.responseFor(ReputationBand.OUTSIDER, CrimeType.LIVESTOCK_HARM, true));
    }

    @Test
    void stolenTransferAttributesOriginalThiefBeforeLaunderingEscalation() {
        UUID thief = UUID.randomUUID();
        UUID receiver = UUID.randomUUID();
        TransferPolicy.StolenOrigin origin = new TransferPolicy.StolenOrigin("village:test", thief, 20);
        assertEquals(TransferPolicy.TransferResult.RECEIVER_WARNED,
                TransferPolicy.evaluate(origin, receiver, false, false, false));
        assertEquals(TransferPolicy.TransferResult.CIVILIZATION_LAUNDERING_HOOK,
                TransferPolicy.evaluate(origin, receiver, false, true, true));
    }

    @Test
    void mobProfileChangesFromProgressionOrExplicitDevOverride() {
        assertEquals(MobProfile.EARLY_VULNERABILITY, MobProfileDirector.select(CivilizationStage.PROLOGUE, null));
        assertEquals(MobProfile.ORGANIZED_THREATS, MobProfileDirector.select(CivilizationStage.SETTLEMENT, null));
        assertEquals(MobProfile.ORGANIZED_THREATS, MobProfileDirector.select(CivilizationStage.METALLURGY, null));
        assertEquals(MobProfile.ORGANIZED_THREATS, MobProfileDirector.select(CivilizationStage.PROLOGUE, MobProfile.ORGANIZED_THREATS));
        assertEquals(MobProfile.EARLY_VULNERABILITY, MobProfile.parse("early").orElseThrow());
        assertEquals(MobProfile.ORGANIZED_THREATS, MobProfile.parse("settlement").orElseThrow());
        assertEquals("organized_threats", MobProfile.parse("settlement").orElseThrow().id());
    }

    @Test
    void deniedContainerTransferIsQuarantinedWithoutDeletingItems() {
        QuarantinePolicy.Plan plan = QuarantinePolicy.plan(true, 32, true);
        assertEquals(32, plan.movedToRecoverableStorage());
        assertEquals(0, plan.leftInInventory());
        assertEquals(32, plan.totalPreserved());

        QuarantinePolicy.Plan full = QuarantinePolicy.plan(true, 32, false);
        assertEquals(0, full.movedToRecoverableStorage());
        assertEquals(32, full.leftInInventory());
        assertEquals(32, full.totalPreserved());
    }
}
