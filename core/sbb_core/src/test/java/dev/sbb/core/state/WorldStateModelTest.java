package dev.sbb.core.state;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldStateModelTest {
    @Test
    void stageGrantIsMonotonicAndRevisioned() {
        WorldStateModel model = new WorldStateModel();
        assertTrue(model.grantStage(CivilizationStage.SETTLEMENT));
        long revision = model.revision();
        assertFalse(model.grantStage(CivilizationStage.PROLOGUE));
        assertEquals(revision, model.revision());
        assertEquals(CivilizationStage.SETTLEMENT, model.stage());
    }

    @Test
    void personalExpertiseNeverAdvancesSharedStage() {
        WorldStateModel model = new WorldStateModel();
        UUID player = UUID.randomUUID();
        long before = model.revision();
        assertTrue(model.grantExpertise(player, Expertise.KILN_SENSE));
        assertTrue(model.revision() > before);
        assertEquals(CivilizationStage.PROLOGUE, model.stage());
    }

    @Test
    void physicalMilestonesAreRecordedPerTeamWithoutCrossTeamLeakage() {
        WorldStateModel model = new WorldStateModel();
        UUID firstTeam = UUID.randomUUID();
        UUID secondTeam = UUID.randomUUID();
        assertTrue(model.complete(Milestone.CUTTING_EDGE));
        assertTrue(model.completeForTeam(firstTeam, Milestone.CUTTING_EDGE));
        assertFalse(model.completeForTeam(firstTeam, Milestone.CUTTING_EDGE));
        assertTrue(model.teamMilestones(firstTeam).contains(Milestone.CUTTING_EDGE));
        assertFalse(model.teamMilestones(secondTeam).contains(Milestone.CUTTING_EDGE));
        assertEquals(1, model.allTeamMilestones().size());
    }

    @Test
    void expertiseAndOneTimeGraceArePerPlayerAndRevisioned() {
        WorldStateModel model = new WorldStateModel();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();
        assertTrue(model.grantExpertise(first, Expertise.KILN_SENSE));
        assertTrue(model.grantExpertise(second, Expertise.KILN_SENSE));
        assertTrue(model.player(first).hasExpertise(Expertise.KILN_SENSE));
        assertTrue(model.player(second).hasExpertise(Expertise.KILN_SENSE));
        assertTrue(model.consumeJoinGrace(first));
        assertFalse(model.consumeJoinGrace(first), "reconnect must not refresh the persisted one-time grace");
        assertTrue(model.consumeJoinGrace(second));
    }

    @Test
    void laterKilnActorCanLearnAfterSharedMilestoneAlreadyExists() {
        WorldStateModel model = new WorldStateModel();
        UUID first = UUID.randomUUID();
        UUID later = UUID.randomUUID();
        assertTrue(model.complete(Milestone.PIT_KILN));
        assertTrue(model.grantExpertise(first, Expertise.KILN_SENSE));
        assertFalse(model.complete(Milestone.PIT_KILN));
        assertTrue(model.grantExpertise(later, Expertise.KILN_SENSE));
        assertTrue(model.player(later).hasExpertise(Expertise.KILN_SENSE));
    }

    @Test
    void authoredHearthProofIsActorScopedAndPositionsAreExact() {
        WorldStateModel model = new WorldStateModel();
        UUID crafter = UUID.randomUUID();
        UUID teammate = UUID.randomUUID();
        assertTrue(model.recordAuthoredHearthCraft(crafter));
        assertFalse(model.consumeAuthoredHearthPlacement(teammate));
        assertTrue(model.consumeAuthoredHearthPlacement(crafter));
        HearthLocation hearth = new HearthLocation("minecraft:overworld", 4, 70, -2);
        assertTrue(model.addAuthoredHearth(hearth));
        assertTrue(model.authoredHearths().contains(hearth));
        assertTrue(model.removeAuthoredHearth(hearth));
    }

    @Test
    void witnessedCrimeIsPersonalAndRestitutionIsBounded() {
        WorldStateModel model = new WorldStateModel();
        UUID offender = UUID.randomUUID();
        UUID teammate = UUID.randomUUID();
        model.addCrime(new CrimeRecord(offender, "village:0,0", CrimeType.CROP_THEFT, 10, true, false));
        assertEquals(-8, model.player(offender).reputationPoints());
        assertEquals(0, model.player(teammate).reputationPoints());
        assertEquals(0, model.restituteOldest(offender, "village:0,0", 7));
        assertEquals(8, model.restituteOldest(offender, "village:0,0", 8));
        assertEquals(0, model.player(offender).reputationPoints());
    }

    @Test
    void auditAndRepairRestoreOnlyImpliedFacts() {
        WorldStateModel model = new WorldStateModel();
        model.forceStage(CivilizationStage.SETTLEMENT);
        model.forceHeatTier(HeatTier.CHARCOAL);
        assertEquals(2, model.audit().size());
        assertEquals(2, model.repair().size());
        assertTrue(model.audit().isEmpty());
        assertFalse(model.milestones().contains(Milestone.PROPER_BED),
                "settlement unlocks a proper bed; it must not fabricate that later player action");
    }
}
