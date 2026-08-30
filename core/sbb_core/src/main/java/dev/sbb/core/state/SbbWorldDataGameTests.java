package dev.sbb.core.state;

import dev.sbb.core.SbbCore;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** Runtime-backed save migration checks, compiled here and executed only by the owner GameTest run. */
@GameTestHolder(SbbCore.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SbbWorldDataGameTests {
    private SbbWorldDataGameTests() {}

    @GameTest(template = "empty")
    public static void teamMilestoneReceiptsSurviveNbtRoundTrip(GameTestHelper helper) {
        UUID team = UUID.randomUUID();
        SbbWorldData source = new SbbWorldData();
        source.model().complete(Milestone.CUTTING_EDGE);
        source.model().completeForTeam(team, Milestone.CUTTING_EDGE);

        CompoundTag encoded = source.save(new CompoundTag(), helper.getLevel().registryAccess());
        SbbWorldData decoded = SbbWorldData.load(encoded, helper.getLevel().registryAccess());

        helper.assertTrue(decoded.model().dataVersion() == WorldStateModel.CURRENT_DATA_VERSION,
                "round-trip data version changed");
        helper.assertTrue(decoded.model().teamMilestones(team).contains(Milestone.CUTTING_EDGE),
                "team milestone receipt was not restored");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void versionTwoSaveIsMarkedForBoundedTeamMigration(GameTestHelper helper) {
        CompoundTag legacy = new CompoundTag();
        legacy.putInt("sbb_data_version", 2);
        legacy.putString("civilization_stage", "prologue");
        legacy.putString("heat_tier", "open_fire");
        ListTag milestones = new ListTag();
        milestones.add(StringTag.valueOf("read_the_land"));
        legacy.put("milestones", milestones);

        SbbWorldData decoded = SbbWorldData.load(legacy, helper.getLevel().registryAccess());
        helper.assertTrue(decoded.model().milestones().contains(Milestone.READ_THE_LAND),
                "legacy physical milestone was lost");
        helper.assertTrue(decoded.model().sharedArchive().contains("migration:v2_unscoped_milestones"),
                "legacy global progress was not marked for team-safe login mirroring");
        helper.succeed();
    }
}
