from __future__ import annotations

import copy
import json
import sys
import unittest
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from generate_stone_age_content import (  # noqa: E402
    BUTCHERCRAFT_CARCASS_IDS,
    BUTCHERCRAFT_COOKED_FOOD_IDS,
    BUTCHERCRAFT_RAW_FOOD_IDS,
    EARNED_STAGE_ORDER,
    EMI_HIDDEN_FLUID_TAG_REL,
    EMI_HIDDEN_ITEM_TAG_REL,
    EMI_PERMANENTLY_HIDDEN_FLUID_IDS,
    EMI_PERMANENTLY_HIDDEN_ITEM_IDS,
    FUTURE_STAGE_ID,
    GROUND_ROCK_BLOCK_IDS,
    GROUND_STICK_BLOCK_IDS,
    MANIFEST_REL,
    OVERWORLD_LOG_ITEM_IDS,
    SPAWN_EMI_ITEM_ALLOWLIST,
    VANILLA_COOKED_FOOD_IDS,
    VANILLA_RAW_FOOD_IDS,
    build_emi_item_snapshots,
    build_outputs,
    build_stage_rules,
    stable_id,
)
from validate_stone_age import (  # noqa: E402
    EXPECTED_CHAPTERS,
    EXPECTED_EMI_SNAPSHOT_COUNTS,
    EXPECTED_FOOD_TASKS,
    EXPECTED_ROUTE,
    EXPECTED_STAGE_NAMES,
    EXPECTED_STAGE_ORDER,
    MILESTONE_PROOF_RESOURCES,
    SnbtError,
    SnbtParser,
    validate,
    validate_manifest,
)


class StoneAgeGeneratedContentTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.manifest_path = REPO / MANIFEST_REL
        cls.manifest = json.loads(cls.manifest_path.read_text(encoding="utf-8"))

    def test_full_static_first_hour_validation(self) -> None:
        errors, summary = validate(REPO, self.manifest_path)
        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual(12, summary["ftb_required_route"])
        self.assertEqual(5, summary["quest_chapters"])
        self.assertEqual(5, summary["ftb_chapters"])
        self.assertEqual(12, summary["ftb_quest_entries"])
        self.assertEqual(13, summary["access_stages"])
        self.assertEqual(12, summary["earned_access_stages"])
        self.assertEqual(14, summary["hidden_advancements"])
        self.assertEqual(34, summary["generated_files"])
        self.assertEqual(4, summary["emi_spawn_allowlist_count"])
        self.assertEqual(0, summary["sbb_registered_items_hidden"])
        self.assertEqual(0, summary["sbb_registered_blocks_classified"])
        self.assertEqual("static_only_owner_client_route_acceptance_required", summary["runtime_boundary"])

    def test_generator_is_byte_deterministic_and_preserves_surviving_ids(self) -> None:
        first = build_outputs(REPO, self.manifest_path)
        second = build_outputs(REPO, self.manifest_path)
        self.assertEqual(first, second)
        self.assertEqual(34, len(first))
        self.assertEqual("06D8EFDB32580B18", stable_id("quest", "read_the_ground"))
        self.assertEqual("6FC5DAFA5AF38F91", stable_id("quest", "first_tree"))
        self.assertRegex(stable_id("task", "food_route_fish"), r"^[0-7][0-9A-F]{15}$")

    def test_exact_route_chapters_and_stage_chain(self) -> None:
        self.assertEqual(EXPECTED_ROUTE, tuple(quest["slug"] for quest in self.manifest["quests"]))
        self.assertEqual(EXPECTED_CHAPTERS, tuple(chapter["slug"] for chapter in self.manifest["quest_chapters"]))
        self.assertEqual(EXPECTED_STAGE_ORDER, tuple(stage["id"] for stage in self.manifest["access_stages"]))
        self.assertEqual(EXPECTED_STAGE_NAMES, tuple(stage["name"] for stage in self.manifest["access_stages"]))
        self.assertEqual("read_the_ground", self.manifest["chapter"]["root"])
        for index, quest in enumerate(self.manifest["quests"]):
            self.assertEqual([] if index == 0 else [EXPECTED_ROUTE[index - 1]], quest["deps"])
            self.assertEqual("required", quest["kind"])
            self.assertNotIn("optional", quest)
            self.assertNotIn("invisible", quest)
        self.assertIsNone(self.manifest["access_stages"][-1]["milestone"])

    def test_food_routes_are_three_tasks_inside_one_required_quest(self) -> None:
        food = next(quest for quest in self.manifest["quests"] if quest["slug"] == "food_from_land")
        self.assertTrue(food["one_completed"])
        self.assertEqual(EXPECTED_FOOD_TASKS, tuple(task["slug"] for task in food["tasks"]))
        self.assertEqual(
            {
                "food_route_forage": "food_from_forage",
                "food_route_fish": "food_from_water",
                "food_route_hunt": "food_from_hunt",
            },
            {task["slug"]: task["milestone"] for task in food["tasks"]},
        )
        self.assertIn("forage", food["description"])
        self.assertIn("fishing rod", food["description"])
        self.assertIn("carcass", food["description"])
        self.assertIn("meat hook", food["description"])

    def test_manifest_rejects_branching_optional_and_placeholder_regressions(self) -> None:
        changed = copy.deepcopy(self.manifest)
        changed["quests"][2]["deps"] = ["read_the_ground"]
        changed["quests"][4]["kind"] = "optional"
        changed["quests"][5]["description"] = "What now?"
        changed["quests"][6]["one_completed"] = False
        errors, _ = validate_manifest(changed)
        self.assertTrue(any("direct predecessor" in error for error in errors))
        self.assertTrue(any("must be required" in error for error in errors))
        self.assertTrue(any("declarative sentence" in error for error in errors))
        self.assertTrue(any("one_completed convergence" in error for error in errors))

    def test_player_copy_names_the_exact_provider_mechanics(self) -> None:
        copy_by_slug = {quest["slug"]: quest["description"] for quest in self.manifest["quests"]}
        self.assertIn("main hand", copy_by_slug["first_edge"])
        self.assertIn("offhand", copy_by_slug["first_edge"])
        self.assertIn("Simple Knapping", copy_by_slug["first_edge"])
        self.assertIn("flint knife blade", copy_by_slug["tool_not_a_rock"])
        self.assertIn("Primitive Start knife", copy_by_slug["fibers_of_life"])
        self.assertIn("four large sticks", copy_by_slug["fire_by_design"])
        self.assertIn("flint in both hands", copy_by_slug["fire_by_design"])
        self.assertIn("without a bed", copy_by_slug["hungry_night"])
        self.assertIn("HT TreeChop", copy_by_slug["first_tree"])
        for description in copy_by_slug.values():
            self.assertEqual(1, sum(description.count(mark) for mark in ".!?"))
            self.assertNotIn("?", description)

    def test_snbt_parser_rejects_duplicate_keys(self) -> None:
        with self.assertRaises(SnbtError):
            SnbtParser('{id: "first" id: "second"}', "fixture.snbt").parse()
        self.assertEqual(
            {"id": "ok", "values": [1, 2, {"enabled": True}]},
            SnbtParser('{id: "ok" values: [1, 2, {enabled: true}]}', "fixture.snbt").parse(),
        )

    def test_stage_rules_are_provider_owned_and_do_not_self_lock_proofs(self) -> None:
        rules = build_stage_rules(self.manifest)
        self.assertEqual(set(EXPECTED_STAGE_ORDER), set(rules))
        self.assertFalse(
            any(
                "sbb_core:" in value
                for stage_rules in rules.values()
                for values in stage_rules.values()
                for value in values
            )
        )
        for stage_id, stage_rules in rules.items():
            locked = {
                value
                for surface in ("items", "blocks", "recipe_ids", "recipe_items", "loot")
                for value in stage_rules.get(surface, [])
            }
            with self.subTest(stage=stage_id):
                self.assertEqual(set(), locked & MILESTONE_PROOF_RESOURCES[stage_id])

    def test_future_gate_hides_every_non_route_item_and_recipe_without_namespace_carveouts(self) -> None:
        rules = build_stage_rules(self.manifest)
        future = rules[FUTURE_STAGE_ID]
        self.assertIn("all:*", future["items"])
        self.assertIn("all:*", future["recipe_items"])
        self.assertNotIn("unlocks_mods", future)
        self.assertFalse(any(item.startswith("sbb_core:") for item in future["unlocks_items"]))
        for current in (
            "ftbquests:book",
            "rocks:cobblestone_splitter",
            "simpleknapping:flint_knife_blade",
            "primitivestart:flint_knife",
            "primitivestart:plant_fiber",
            "primitivestart:twine",
            "better_campfires:firewood",
            "primitivestart:flint_hatchet",
            "minecraft:oak_log",
        ):
            self.assertIn(current, future["unlocks_items"])
        for late in ("minecraft:furnace", "minecraft:iron_ingot", "minecraft:raw_iron"):
            self.assertNotIn(late, future["unlocks_items"])

    def test_emi_snapshots_are_sparse_at_spawn_and_monotonic_through_first_tree(self) -> None:
        snapshots = build_emi_item_snapshots(self.manifest)
        self.assertEqual(sorted(SPAWN_EMI_ITEM_ALLOWLIST), snapshots["spawn"]["visible_items"])
        previous = set(snapshots["spawn"]["visible_items"])
        for stage_id in EARNED_STAGE_ORDER:
            current = set(snapshots[stage_id]["visible_items"])
            with self.subTest(stage=stage_id):
                self.assertLessEqual(previous, current)
            previous = current
        self.assertNotIn(FUTURE_STAGE_ID, snapshots["sbb:woodcraft_knowledge"]["owned_stages"])
        self.assertEqual(
            EXPECTED_EMI_SNAPSHOT_COUNTS,
            {state: snapshot["visible_entry_count"] for state, snapshot in snapshots.items()},
        )
        self.assertIn("minecraft:oak_log", snapshots["sbb:hatchet_knowledge"]["visible_items"])
        self.assertTrue(
            (set(OVERWORLD_LOG_ITEM_IDS) - {"minecraft:oak_log"}).isdisjoint(
                snapshots["sbb:hatchet_knowledge"]["visible_items"]
            )
        )
        self.assertTrue(all(not snapshot["visible_non_item_entries"] for snapshot in snapshots.values()))

    def test_exact_provider_food_and_world_object_contracts(self) -> None:
        self.assertEqual(
            {
                "butchercraft:black_rabbit_carcass",
                "butchercraft:brown_rabbit_carcass",
                "butchercraft:chicken_carcass",
                "butchercraft:cow_carcass",
                "butchercraft:gold_rabbit_carcass",
                "butchercraft:goat_carcass",
                "butchercraft:pig_carcass",
                "butchercraft:salt_rabbit_carcass",
                "butchercraft:sheep_carcass",
                "butchercraft:splotched_rabbit_carcass",
                "butchercraft:white_rabbit_carcass",
            },
            set(BUTCHERCRAFT_CARCASS_IDS),
        )
        self.assertEqual(6, len(BUTCHERCRAFT_RAW_FOOD_IDS))
        self.assertEqual(6, len(BUTCHERCRAFT_COOKED_FOOD_IDS))
        self.assertEqual(12, len(VANILLA_RAW_FOOD_IDS))
        self.assertEqual(4, len(VANILLA_COOKED_FOOD_IDS))
        self.assertIn("minecraft:kelp", VANILLA_RAW_FOOD_IDS)
        self.assertIn("minecraft:potato", VANILLA_RAW_FOOD_IDS)
        self.assertIn("minecraft:dried_kelp", VANILLA_COOKED_FOOD_IDS)
        self.assertIn("minecraft:baked_potato", VANILLA_COOKED_FOOD_IDS)
        self.assertEqual(8, len(OVERWORLD_LOG_ITEM_IDS))
        self.assertEqual(24, len(EMI_PERMANENTLY_HIDDEN_ITEM_IDS))
        classification = self.manifest["registry_classification"]
        self.assertEqual(
            set(GROUND_STICK_BLOCK_IDS | GROUND_ROCK_BLOCK_IDS),
            set(classification["spawn_world_blocks"]),
        )
        self.assertEqual([], classification["intentional_world_story_visible"])

    def test_incidental_variants_are_hidden_without_removing_route_items(self) -> None:
        hidden_tag = json.loads((REPO / EMI_HIDDEN_ITEM_TAG_REL).read_text(encoding="utf-8"))
        self.assertEqual(
            {"replace": False, "values": sorted(EMI_PERMANENTLY_HIDDEN_ITEM_IDS)},
            hidden_tag,
        )
        rules = build_stage_rules(self.manifest)
        future_unlocks = set(rules[FUTURE_STAGE_ID]["unlocks_items"])
        self.assertTrue(EMI_PERMANENTLY_HIDDEN_ITEM_IDS <= future_unlocks)
        self.assertTrue(set(OVERWORLD_LOG_ITEM_IDS) <= set(rules["sbb:hatchet_knowledge"]["items"]))

    def test_primitive_fishing_recipe_fits_the_opening_two_by_two_grid(self) -> None:
        recipe = json.loads(
            (REPO / "pack/kubejs/data/sbb/recipe/primitive_fishing_rod.json").read_text(encoding="utf-8")
        )
        self.assertEqual("minecraft:crafting_shapeless", recipe["type"])
        self.assertEqual(
            [
                {"item": "minecraft:stick"},
                {"item": "minecraft:stick"},
                {"item": "primitivestart:twine"},
                {"item": "primitivestart:twine"},
            ],
            recipe["ingredients"],
        )
        self.assertLessEqual(len(recipe["ingredients"]), 4)
        self.assertEqual({"count": 1, "id": "minecraft:fishing_rod"}, recipe["result"])
        gate = (REPO / "pack/kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
        self.assertIn("'minecraft:fishing_rod'", gate)

    def test_generated_ftb_content_has_no_optional_unknown_or_reward_nodes(self) -> None:
        outputs = build_outputs(REPO, self.manifest_path)
        chapters = [
            content.decode("utf-8")
            for path, content in outputs.items()
            if path.parent.name == "chapters"
        ]
        self.assertEqual(5, len(chapters))
        for chapter in chapters:
            self.assertNotIn("optional:", chapter)
            self.assertNotIn("\n      invisible:", chapter)
            self.assertNotIn("rewards:", chapter)
            self.assertNotIn("command", chapter.casefold())
            self.assertNotIn("?", chapter)
            self.assertEqual(chapter.count("hide_lock_icon: true"), chapter.count("      shape:"))

    def test_hidden_advancements_have_no_display_or_rewards(self) -> None:
        outputs = build_outputs(REPO, self.manifest_path)
        advancements = [
            json.loads(content)
            for path, content in outputs.items()
            if "advancement" in path.parts
        ]
        self.assertEqual(14, len(advancements))
        for advancement in advancements:
            self.assertEqual({"criteria", "requirements"}, set(advancement))
            self.assertNotIn("display", advancement)
            self.assertNotIn("rewards", advancement)

    def test_emi_source_fluids_use_the_standard_presentation_only_tag(self) -> None:
        fluid_tag = json.loads((REPO / EMI_HIDDEN_FLUID_TAG_REL).read_text(encoding="utf-8"))
        self.assertEqual(
            {"replace": False, "values": sorted(EMI_PERMANENTLY_HIDDEN_FLUID_IDS)},
            fluid_tag,
        )
        provider_fluid_ids = {
            fluid_id
            for fluid_id in EMI_PERMANENTLY_HIDDEN_FLUID_IDS
            if not fluid_id.startswith("minecraft:")
        }
        self.assertEqual({"butchercraft:blood_fluid"}, provider_fluid_ids)
        manifest_source = self.manifest_path.read_text(encoding="utf-8")
        generated_route = build_outputs(REPO, self.manifest_path)
        for fluid_id in provider_fluid_ids:
            self.assertNotIn(fluid_id, manifest_source)
            for path, content in generated_route.items():
                self.assertNotIn(fluid_id.encode("utf-8"), content, path)


if __name__ == "__main__":
    unittest.main()
