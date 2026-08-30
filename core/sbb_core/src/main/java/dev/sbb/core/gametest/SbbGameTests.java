package dev.sbb.core.gametest;

import dev.sbb.core.SbbCore;
import dev.sbb.core.integration.PrimitiveFoundationIds;
import dev.sbb.core.integration.StoneAgeStagePlan;
import dev.sbb.core.policy.AutomaticStagePolicy;
import dev.sbb.core.policy.MilestoneDependencyPolicy;
import dev.sbb.core.policy.QuarantinePolicy;
import dev.sbb.core.policy.VanillaGate;
import dev.sbb.core.policy.ProgressionPolicy;
import dev.sbb.core.state.CivilizationStage;
import dev.sbb.core.state.HeatTier;
import dev.sbb.core.state.Milestone;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Runtime smoke contracts for the orchestrator-only v0.0.4 core. */
@GameTestHolder(SbbCore.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SbbGameTests {
    private SbbGameTests() {}

    @GameTest(template = "empty")
    public static void firstHourRouteIsCausalAndStopsAtFirstTree(GameTestHelper helper) {
        List<Milestone> route = List.of(
                Milestone.AWAKENED,
                Milestone.READ_THE_LAND,
                Milestone.FALLEN_WOOD,
                Milestone.CUTTING_EDGE,
                Milestone.PRIMITIVE_KNIFE,
                Milestone.FIBERS_OF_LIFE,
                Milestone.TWIST_AND_BIND,
                Milestone.FOOD_FROM_FORAGE,
                Milestone.FOOD_FROM_LAND,
                Milestone.FIRE_BY_DESIGN,
                Milestone.FIRST_COOKED_MEAL,
                Milestone.HUNGRY_NIGHT,
                Milestone.HATCHET,
                Milestone.FIRST_TREE
        );
        EnumSet<Milestone> completed = EnumSet.noneOf(Milestone.class);
        for (Milestone milestone : route) {
            helper.assertTrue(MilestoneDependencyPolicy.canComplete(milestone, completed).allowed(),
                    "route milestone must be reachable after its physical prerequisites: " + milestone.id());
            completed.add(milestone);
        }
        helper.assertFalse(MilestoneDependencyPolicy.canComplete(Milestone.HATCHET,
                        Set.of(Milestone.CUTTING_EDGE, Milestone.TWIST_AND_BIND, Milestone.FALLEN_WOOD)).allowed(),
                "hatchet must not appear before the first-night proof");
        helper.assertTrue(AutomaticStagePolicy.nextStage(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE,
                        completed).isEmpty(),
                "the first tree must not advance civilization into later Stone Age content");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void stageProjectionContainsOnlyOpeningKnowledge(GameTestHelper helper) {
        List<String> expected = List.of(
                "sbb:awakened", "sbb:stone_knowledge", "sbb:edge_knowledge", "sbb:knife_knowledge",
                "sbb:fiber_knowledge", "sbb:twine_knowledge", "sbb:food_knowledge",
                "sbb:firecraft_knowledge", "sbb:cooking_knowledge", "sbb:night_knowledge",
                "sbb:hatchet_knowledge", "sbb:woodcraft_knowledge");
        helper.assertTrue(StoneAgeStagePlan.entries().stream().map(StoneAgeStagePlan.Entry::stageId).toList().equals(expected),
                "projection must expose only the twelve monotonic first-hour knowledge tokens");
        helper.assertFalse(expected.contains("sbb:hearth_knowledge"),
                "the retired protected-hearth stage must not be projected");
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void providerIdsAndLeakProtectionRemainExplicit(GameTestHelper helper) {
        helper.assertTrue(PrimitiveFoundationIds.PRIMITIVE_KNIFE.toString().equals("primitivestart:flint_knife"),
                "Primitive Start must remain the canonical knife owner");
        helper.assertTrue(PrimitiveFoundationIds.KNAPPED_KNIFE_BLADE.toString().equals("simpleknapping:flint_knife_blade"),
                "Simple Knapping must remain the physical blade owner");
        helper.assertTrue(PrimitiveFoundationIds.FIREWOOD.toString().equals("better_campfires:firewood"),
                "Build Your Campfire must remain the physical campfire owner");
        helper.assertFalse(ProgressionPolicy.canUseVanillaGate(CivilizationStage.PROLOGUE, HeatTier.OPEN_FIRE,
                VanillaGate.CRAFTING_TABLE).allowed(), "the vanilla crafting-table shortcut must remain closed");
        QuarantinePolicy.Plan plan = QuarantinePolicy.plan(true, 32, true);
        helper.assertTrue(plan.totalPreserved() == 32 && plan.movedToRecoverableStorage() == 32,
                "denied stacks must be preserved intact");
        helper.succeed();
    }
}
