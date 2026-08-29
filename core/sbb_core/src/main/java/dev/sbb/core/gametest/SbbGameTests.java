package dev.sbb.core.gametest;

import dev.sbb.core.SbbCore;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.policy.AuthoredCraftPolicy;
import dev.sbb.core.policy.ForagePolicy;
import dev.sbb.core.policy.AutomaticStagePolicy;
import dev.sbb.core.policy.MobProfileDirector;
import dev.sbb.core.policy.MobSpawnGracePolicy;
import dev.sbb.core.policy.QuarantinePolicy;
import dev.sbb.core.policy.ToolKind;
import dev.sbb.core.policy.VanillaGate;
import dev.sbb.core.process.PitKilnMode;
import dev.sbb.core.process.PitKilnProcess;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import dev.sbb.core.state.Milestone;
import dev.sbb.core.state.MobProfile;
import java.util.List;
import java.util.Set;

/**
 * Server GameTest registrations for the highest-risk progression contracts. These are compiled and
 * packaged in normal builds; the owner-only runGameTestServer task executes them in Minecraft.
 */
@GameTestHolder(SbbCore.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SbbGameTests {
    private SbbGameTests() {}

    @GameTest(template = "empty")
    public static void prologueDeniesVanillaShortcuts(GameTestHelper helper) {
        helper.assertFalse(ProgressionPolicy.canBreakLog(CivilizationStage.PROLOGUE, ToolKind.PRIMITIVE_AXE).allowed(),
                "prologue direct-log harvesting must remain denied");
        helper.assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE,
                VanillaGate.CRAFTING_TABLE).allowed(), "prologue crafting table must remain denied");
        helper.assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL,
                VanillaGate.EARLY_IRON).allowed(), "early iron must remain denied before metallurgy");
        helper.assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                VanillaGate.EARLY_TOOL).allowed(), "vanilla wooden/stone tools must remain denied through settlement");
        helper.assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.SETTLEMENT, HeatTier.PIT_FIRED,
                VanillaGate.PROPER_BED).allowed(), "proper bed must wait for a proven charcoal hearth");
        helper.assertFalse(ProgressionPolicy.canUseProperBed(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, false).allowed(),
                "a found village bed must not skip time without the authored craft proof");
        helper.assertTrue(ProgressionPolicy.canUseProperBed(CivilizationStage.SETTLEMENT, HeatTier.CHARCOAL, true).allowed(),
                "the exact authored proper-bed craft must satisfy the final bed gate");
        helper.assertTrue(AuthoredCraftPolicy.isProperBed(List.of(
                        "sbb_core:bedroll", "sbb_core:bedroll", "sbb_core:bedroll",
                        "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks", "", "", "")),
                "proper-bed proof must match the pack-authored recipe matrix");
        helper.assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL, Set.of(), false).allowed(),
                "a supplied cooked item must not skip cutting-edge and protected-hearth causality");
        helper.assertTrue(ForagePolicy.forSurface("minecraft:sand").isPresent(),
                "desert spawns must retain a finite fiber-and-roots forage route");
        helper.assertTrue(ForagePolicy.belowSnowLayer("minecraft:grass_block").isPresent(),
                "snow-layer spawns must retain a finite ground-forage route");
        helper.assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.SETTLEMENT, HeatTier.CONTROLLED_COPPER,
                Set.of(Milestone.COPPER_PROOF)).isEmpty(),
                "optional copper proof must not unlock out-of-scope metallurgy");
        helper.assertTrue(MobProfileDirector.select(CivilizationStage.SETTLEMENT, null) == MobProfile.ORGANIZED_THREATS,
                "settlement must activate the bounded organized-threat profile");
        helper.assertTrue(MobSpawnGracePolicy.suppressOrganizedEquipment(100, 100, 0),
                "recently joined nearby players must receive organized-equipment grace");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void physicalKilnPausesWithoutRequiredConditions(GameTestHelper helper) {
        PitKilnProcess process = new PitKilnProcess();
        helper.assertTrue(process.insert(PitKilnMode.CRUCIBLE), "second pottery shape must be insertable");
        helper.assertTrue(process.tick(false, true, false, false) == PitKilnProcess.TickResult.PAUSED_INVALID_STRUCTURE,
                "kiln must not progress without earth walls");
        helper.assertTrue(process.progressTicks() == 0, "invalid kiln structure must not accumulate progress");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void deniedTransferPreservesEntireStack(GameTestHelper helper) {
        QuarantinePolicy.Plan plan = QuarantinePolicy.plan(true, 32, true);
        helper.assertTrue(plan.movedToRecoverableStorage() == 32, "denied stack must enter recoverable storage");
        helper.assertTrue(plan.totalPreserved() == 32, "quarantine must not delete or duplicate the stack");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void bareHandLogHasZeroProgressAndNoHarvest(GameTestHelper helper) {
        BlockPos local = new BlockPos(1, 1, 1);
        BlockPos absolute = helper.absolutePos(local);
        helper.setBlock(local, Blocks.OAK_LOG);
        Player bareHanded = helper.makeMockPlayer(GameType.SURVIVAL);
        BlockState log = helper.getBlockState(local);
        helper.assertTrue(log.getDestroyProgress(bareHanded, helper.getLevel(), absolute) == 0.0F,
                "bare-hand log destruction progress must be exactly zero");
        helper.assertFalse(log.canHarvestBlock(helper.getLevel(), absolute, bareHanded),
                "bare-hand log harvesting must not produce drops");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void groundResourcesCanBePickedUpWithoutAWorkbench(GameTestHelper helper) {
        Player gatherer = helper.makeMockPlayer(GameType.SURVIVAL);
        helper.setBlock(0, 1, 0, SbbBlocks.LOOSE_STONE.get());
        helper.setBlock(1, 1, 0, SbbBlocks.LOOSE_FLINT.get());
        helper.setBlock(2, 1, 0, SbbBlocks.FALLEN_BRANCH.get());
        helper.setBlock(0, 1, 1, SbbBlocks.FIBER_TUFT.get());
        helper.setBlock(1, 1, 1, SbbBlocks.CLAY_LUMP.get());
        for (BlockPos pos : List.of(new BlockPos(0, 1, 0), new BlockPos(1, 1, 0), new BlockPos(2, 1, 0),
                new BlockPos(0, 1, 1), new BlockPos(1, 1, 1))) {
            helper.useBlock(pos, gatherer);
            helper.assertBlockPresent(Blocks.AIR, pos);
        }
        helper.assertTrue(gatherer.getInventory().countItem(SbbItems.LOOSE_STONE.get()) >= 1, "stone pickup missing");
        helper.assertTrue(gatherer.getInventory().countItem(SbbItems.LOOSE_FLINT.get()) >= 1, "flint pickup missing");
        helper.assertTrue(gatherer.getInventory().countItem(Items.STICK) >= 2, "branch pickup missing");
        helper.assertTrue(gatherer.getInventory().countItem(SbbItems.PLANT_FIBER.get()) >= 2, "fiber pickup missing");
        helper.assertTrue(gatherer.getInventory().countItem(Items.CLAY_BALL) >= 2, "clay pickup missing");
        helper.succeed();
    }
}
