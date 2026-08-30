package dev.sbb.core.gametest;

import dev.sbb.core.SbbCore;
import dev.sbb.core.event.SbbGameEvents;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.policy.KnappingPolicy;
import dev.sbb.core.policy.TreeFellingPolicy;
import dev.sbb.core.policy.AuthoredCraftPolicy;
import dev.sbb.core.policy.FireIgnitionPolicy;
import dev.sbb.core.policy.FoodEvidencePolicy;
import dev.sbb.core.policy.CopperCastingPolicy;
import dev.sbb.core.policy.AutomaticStagePolicy;
import dev.sbb.core.policy.MobProfileDirector;
import dev.sbb.core.policy.MobSpawnGracePolicy;
import dev.sbb.core.policy.QuarantinePolicy;
import dev.sbb.core.policy.ReactiveLivestockPolicy;
import dev.sbb.core.policy.ShelterPolicy;
import dev.sbb.core.policy.ToolKind;
import dev.sbb.core.policy.VanillaGate;
import dev.sbb.core.process.PitKilnMode;
import dev.sbb.core.process.PitKilnProcess;
import dev.sbb.core.registry.SbbBlocks;
import dev.sbb.core.registry.SbbItems;
import dev.sbb.core.registry.SbbTags;
import dev.sbb.core.world.GroundResourceBlock;
import dev.sbb.core.world.PitKilnBlockEntity;
import dev.sbb.core.world.WovenBasketBlockEntity;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.Items;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.event.level.BlockEvent;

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
                        "sbb_core:treated_hide", "sbb_core:treated_hide", "sbb_core:treated_hide",
                        "sbb_core:cordage", "sbb_core:fired_vessel", "sbb_core:cordage",
                        "minecraft:oak_planks", "minecraft:oak_planks", "minecraft:oak_planks")),
                "proper-bed proof must match the pack-authored recipe matrix");
        helper.assertFalse(ProgressionPolicy.canCompleteMilestone(Milestone.FIRST_COOKED_MEAL, Set.of(), false).allowed(),
                "a supplied cooked item must not skip cutting-edge and protected-hearth causality");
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
    public static void highHeatKilnAndBasketOwnDistinctRuntimeState(GameTestHelper helper) {
        BlockPos kilnPos = new BlockPos(0, 1, 0);
        BlockPos basketPos = new BlockPos(1, 1, 0);
        helper.setBlock(kilnPos, SbbBlocks.HIGH_HEAT_KILN.get());
        helper.setBlock(basketPos, SbbBlocks.WOVEN_BASKET.get());
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(kilnPos)) instanceof PitKilnBlockEntity,
                "the distinct high-heat block must instantiate the persisted kiln process");
        helper.assertTrue(helper.getLevel().getBlockEntity(helper.absolutePos(basketPos)) instanceof WovenBasketBlockEntity basket
                        && basket.getContainerSize() == WovenBasketBlockEntity.SLOT_COUNT,
                "woven storage must instantiate its recoverable nine-slot container");
        helper.assertFalse(CopperCastingPolicy.canStart(false,
                        Set.of(Milestone.HIGH_HEAT_KILN, Milestone.PREPARED_COPPER), true, true, true, true).allowed(),
                "an ordinary pit kiln must never accept the prepared-copper casting contract");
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
        helper.assertTrue(gatherer.getInventory().countItem(SbbItems.WILD_ROOTS.get()) >= 2,
                "the finite visible tuft must guarantee one knife-gated forage input");
        helper.assertTrue(gatherer.getInventory().countItem(Items.CLAY_BALL) >= 2, "clay pickup missing");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void openingMaterialTagsStayNarrowAndBiomeIndependent(GameTestHelper helper) {
        helper.assertTrue(new ItemStack(Items.STICK).is(SbbTags.Items.FALLEN_BRANCHES),
                "a vanilla stick gathered from leaves or dead brush must count as legitimate fallen wood");
        helper.assertFalse(new ItemStack(Items.BLAZE_ROD).is(SbbTags.Items.FALLEN_BRANCHES),
                "unrelated rods must not bypass fallen wood");
        helper.assertTrue(new ItemStack(SbbItems.PLANT_FIBER.get()).is(SbbTags.Items.PLANT_FIBERS),
                "the authored fiber must satisfy the canonical recipe and pickup tag");
        helper.assertTrue(Blocks.VINE.defaultBlockState().is(SbbTags.Blocks.FIBER_PLANTS),
                "jungle vines must provide a real vegetation-to-fiber route");
        helper.assertTrue(Blocks.DEAD_BUSH.defaultBlockState().is(SbbTags.Blocks.FIBER_PLANTS),
                "dry starts must provide a real vegetation-to-fiber route");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void ordinaryVegetationDropsCanonicalFiber(GameTestHelper helper) {
        BlockPos plant = new BlockPos(1, 1, 1);
        helper.setBlock(plant, Blocks.SHORT_GRASS);
        Player gatherer = helper.makeMockPlayer(GameType.SURVIVAL);
        SbbGameEvents.onFiberPlantBreak(new BlockEvent.BreakEvent(helper.getLevel(), helper.absolutePos(plant),
                helper.getBlockState(plant), gatherer));
        helper.assertItemEntityPresent(SbbItems.PLANT_FIBER.get());
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void groundResourceFacingPersistsAndControlsSelectionShape(GameTestHelper helper) {
        BlockPos branchPos = new BlockPos(1, 1, 1);
        BlockState north = SbbBlocks.FALLEN_BRANCH.get().defaultBlockState();
        helper.assertTrue(north.getValue(GroundResourceBlock.FACING) == Direction.NORTH,
                "legacy states without a facing property must resolve to the stable north default");
        helper.setBlock(branchPos, north);
        BlockState loadedNorth = helper.getBlockState(branchPos);
        helper.assertTrue(loadedNorth.getValue(GroundResourceBlock.FACING) == Direction.NORTH,
                "placed branch orientation must persist in block state");
        var northShape = loadedNorth.getShape(helper.getLevel(), helper.absolutePos(branchPos));
        helper.assertTrue(northShape.min(Direction.Axis.X) == 1.0D / 16.0D
                        && northShape.max(Direction.Axis.X) == 15.0D / 16.0D
                        && northShape.min(Direction.Axis.Z) == 7.0D / 16.0D
                        && northShape.max(Direction.Axis.Z) == 9.0D / 16.0D,
                "north branch outline must match its visible X-oriented model");

        BlockState east = north.rotate(Rotation.CLOCKWISE_90);
        helper.setBlock(branchPos, east);
        BlockState loadedEast = helper.getBlockState(branchPos);
        helper.assertTrue(loadedEast.getValue(GroundResourceBlock.FACING) == Direction.EAST,
                "rotating a branch must rotate its saved presentation state");
        var eastShape = loadedEast.getShape(helper.getLevel(), helper.absolutePos(branchPos));
        helper.assertTrue(eastShape.min(Direction.Axis.X) == 7.0D / 16.0D
                        && eastShape.max(Direction.Axis.X) == 9.0D / 16.0D
                        && eastShape.min(Direction.Axis.Z) == 1.0D / 16.0D
                        && eastShape.max(Direction.Axis.Z) == 15.0D / 16.0D,
                "east branch outline must match its visible Z-oriented model");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void knappingWorkpieceRequiresThreeWorldStrikes(GameTestHelper helper) {
        BlockPos workpiece = new BlockPos(1, 1, 1);
        Player knapper = helper.makeMockPlayer(GameType.SURVIVAL);
        knapper.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(SbbItems.LOOSE_STONE.get()));
        helper.setBlock(workpiece, SbbBlocks.KNAPPING_SURFACE.get());
        for (int strike = 1; strike < KnappingPolicy.REQUIRED_STRIKES; strike++) {
            helper.useBlock(workpiece, knapper);
            helper.assertBlockPresent(SbbBlocks.KNAPPING_SURFACE.get(), workpiece);
        }
        helper.useBlock(workpiece, knapper);
        helper.assertBlockPresent(Blocks.AIR, workpiece);
        helper.assertTrue(knapper.getInventory().countItem(SbbItems.SHARP_FLAKE.get()) == 1,
                "three placed-workpiece strikes must yield exactly one sharp flake");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void deliberateFellingLeavesAThreeCutWorkingStump(GameTestHelper helper) {
        BlockPos base = new BlockPos(0, 1, 0);
        helper.setBlock(base, Blocks.OAK_LOG);
        helper.setBlock(base.above(), Blocks.OAK_LOG);
        helper.setBlock(base.above().east(), Blocks.OAK_LOG);
        helper.setBlock(base.above().east().south(), Blocks.OAK_LEAVES);
        Player woodworker = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack axe = new ItemStack(SbbItems.PRIMITIVE_AXE.get());
        woodworker.setItemInHand(InteractionHand.MAIN_HAND, axe);
        woodworker.setShiftKeyDown(true);
        BlockPos absoluteBase = helper.absolutePos(base);
        var firstStrike = SbbItems.PRIMITIVE_AXE.get().useOn(new UseOnContext(
                woodworker,
                InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(absoluteBase), Direction.UP, absoluteBase, false)));
        helper.assertTrue(firstStrike.consumesAction(),
                "the first felling strike must execute the primitive-axe item interaction");
        helper.assertBlockPresent(SbbBlocks.FELLING_LOG.get(), base);
        int remaining = TreeFellingPolicy.requiredStrikes(3) - 1;
        for (int strike = 0; strike < remaining; strike++) helper.useBlock(base, woodworker);
        helper.assertBlockPresent(SbbBlocks.PROCESSING_STUMP.get(), base);
        helper.assertTrue(woodworker.getInventory().countItem(Items.OAK_LOG) == 2,
                "bounded felling must recover each unchanged upper log exactly once");
        woodworker.setShiftKeyDown(false);
        for (int cut = 0; cut < 3; cut++) helper.useBlock(base, woodworker);
        helper.assertBlockPresent(Blocks.AIR, base);
        helper.assertTrue(woodworker.getInventory().countItem(SbbItems.WOOD_BILLET.get()) == 2, "billets missing");
        helper.assertTrue(woodworker.getInventory().countItem(SbbItems.BARK.get()) == 1, "bark missing");
        helper.assertTrue(woodworker.getInventory().countItem(SbbItems.FIREWOOD.get()) == 2, "firewood missing");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void earlySurvivalEvidenceIsPhysicalAndFailClosed(GameTestHelper helper) {
        helper.assertTrue(FireIgnitionPolicy.canIgnite(true, true, false).allowed(),
                "an unlit authored hearth must accept the friction tool");
        helper.assertFalse(FireIgnitionPolicy.canIgnite(true, false, false).allowed(),
                "alternate ignition must remain denied");
        helper.assertTrue(FireIgnitionPolicy.mustExtinguish(true, true, false),
                "a lit authored hearth without friction proof must be extinguished");
        helper.assertTrue(ShelterPolicy.evaluate(true, true, 5, 3).allowed(),
                "a roof with one doorway must satisfy the forgiving shelter contract");
        helper.assertTrue(FoodEvidencePolicy.admittedPickedCount("sbb_core:raw_cut_meat",
                "sbb_core:raw_cut_meat", 4, "sbb_core:raw_cut_meat", 1) == 3,
                "pickup evidence must use the actual original-minus-current transfer");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void herdDefenseIsProvokedTemporaryAndSpeciesBounded(GameTestHelper helper) {
        helper.assertTrue(ReactiveLivestockPolicy.reaction(ReactiveLivestockPolicy.Species.COW,
                        true, true, false, false, true)
                        == ReactiveLivestockPolicy.Reaction.TEMPORARY_DEFENSE,
                "adult cattle must temporarily defend a provoked herd");
        helper.assertTrue(ReactiveLivestockPolicy.reaction(ReactiveLivestockPolicy.Species.RABBIT,
                        true, true, true, true, true) == ReactiveLivestockPolicy.Reaction.FLEE,
                "rabbits must flee rather than become hostile");
        helper.assertTrue(ReactiveLivestockPolicy.reaction(ReactiveLivestockPolicy.Species.PIG,
                        true, true, true, true, false) == ReactiveLivestockPolicy.Reaction.NONE,
                "unprovoked livestock must stay passive");
        helper.assertFalse(ReactiveLivestockPolicy.active(100, 100),
                "herd defense must expire instead of persisting hostility");
        helper.succeed();
    }
}
