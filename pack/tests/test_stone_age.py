from __future__ import annotations

import copy
import json
import sys
import unittest
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from build_artifacts import CLIENT_NAME, CORE_NAME, SERVER_NAME, VERSION  # noqa: E402
from generate_stone_age_content import (  # noqa: E402
    EMI_HIDDEN_FLUID_TAG_REL,
    EMI_PERMANENTLY_HIDDEN_FLUID_IDS,
    FIBER_PLANT_NATURAL_DROP_IDS,
    FUTURE_STAGE_ID,
    MANIFEST_REL,
    OVERWORLD_LOG_ITEM_IDS,
    PIT_KILN_EARTH_ITEM_IDS,
    SPAWN_EMI_ITEM_ALLOWLIST,
    build_emi_item_snapshots,
    build_stage_rules,
    build_outputs,
    stable_id,
)
from validate_stone_age import (  # noqa: E402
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

    def test_full_static_stone_age_validation(self) -> None:
        errors, summary = validate(REPO, self.manifest_path)
        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual(36, summary["ftb_required_route"])
        self.assertEqual(8, summary["quest_chapters"])
        self.assertEqual(8, summary["ftb_chapters"])
        self.assertEqual(61, summary["ftb_quest_entries"])
        self.assertEqual(18, summary["access_stages"])
        self.assertEqual(61, summary["hidden_advancements"])
        self.assertEqual(4, summary["emi_spawn_allowlist_count"])
        self.assertEqual(3, summary["emi_permanently_hidden_fluid_entries"])
        self.assertEqual(4, summary["emi_entry_snapshot_counts"]["spawn"])
        self.assertEqual(44, summary["emi_cross_stage_process_items"])

    def test_generator_is_byte_deterministic(self) -> None:
        first = build_outputs(REPO, self.manifest_path)
        second = build_outputs(REPO, self.manifest_path)
        self.assertEqual(first, second)
        self.assertEqual(89, len(first))
        self.assertEqual("6FF81E82DC9676A2", stable_id("quest", "awakened_empty_handed"))
        self.assertRegex(stable_id("task", "copper_dawn"), r"^[0-7][0-9A-F]{15}$")

    def test_snbt_parser_rejects_duplicate_keys(self) -> None:
        with self.assertRaises(SnbtError):
            SnbtParser('{id: "first" id: "second"}', "fixture.snbt").parse()
        self.assertEqual(
            {"id": "ok", "values": [1, 2, {"enabled": True}]},
            SnbtParser('{id: "ok" values: [1, 2, {enabled: true}]}', "fixture.snbt").parse(),
        )

    def test_food_convergence_is_fail_closed(self) -> None:
        changed = copy.deepcopy(self.manifest)
        convergence = next(quest for quest in changed["quests"] if quest["slug"] == "food_from_land")
        convergence["dependency_requirement"] = "all_completed"
        errors, _ = validate_manifest(changed)
        self.assertTrue(any("food route convergence" in error for error in errors))

    def test_player_copy_gate_rejects_templates_meta_language_and_raw_ids(self) -> None:
        changed = copy.deepcopy(self.manifest)
        root = next(quest for quest in changed["quests"] if quest["slug"] == "awakened_empty_handed")
        root["title"] = "Awakened"
        root["problem"] = "Problem: Validation grants sbb:stone_knowledge progression."
        root["unlock"] = "A" * 161 + "."
        errors, _ = validate_manifest(changed)
        self.assertTrue(any("two to five words" in error for error in errors))
        self.assertTrue(any("forbidden template heading" in error for error in errors))
        self.assertTrue(any("implementation vocabulary" in error for error in errors))
        self.assertTrue(any("internal identifier" in error for error in errors))
        self.assertTrue(any("maximum" in error for error in errors))

    def test_core_player_language_uses_natural_tree_denial(self) -> None:
        language = json.loads(
            (REPO / "core/sbb_core/src/main/resources/assets/sbb_core/lang/en_us.json").read_text(
                encoding="utf-8"
            )
        )
        self.assertEqual(
            "You need a proper cutting tool to fell this tree.",
            language["message.sbb_core.logs.need_cutting_tool"],
        )
        player_values = "\n".join(language.values()).casefold()
        for rejected in (
            "bare hands cannot work a trunk.",
            "authored",
            "validation",
            "proof",
            "bypass",
            "access token",
            "progression",
            "visible-state",
        ):
            with self.subTest(rejected=rejected):
                self.assertNotIn(rejected, player_values)

    def test_no_stage_locks_its_own_physical_proof(self) -> None:
        for stage_id, rules in build_stage_rules(self.manifest).items():
            locks = {
                resource
                for surface in ("items", "blocks", "recipe_ids", "recipe_items", "loot")
                for resource in rules.get(surface, [])
                if ":" in resource
            }
            with self.subTest(stage=stage_id):
                self.assertEqual(set(), locks & MILESTONE_PROOF_RESOURCES[stage_id])

    def test_emi_is_deny_by_default_with_deterministic_stage_snapshots(self) -> None:
        rules = build_stage_rules(self.manifest)
        future = rules[FUTURE_STAGE_ID]
        self.assertIn("all:*", future["items"])
        self.assertEqual(["mod:sbb_core"], future["unlocks_mods"])
        self.assertEqual(
            set(OVERWORLD_LOG_ITEM_IDS),
            set(OVERWORLD_LOG_ITEM_IDS) & set(future["unlocks_items"]),
        )
        self.assertTrue(set(PIT_KILN_EARTH_ITEM_IDS) <= set(future["unlocks_items"]))
        self.assertTrue(set(FIBER_PLANT_NATURAL_DROP_IDS) <= set(future["unlocks_items"]))

        snapshots = build_emi_item_snapshots(self.manifest, rules)
        self.assertEqual(
            sorted(SPAWN_EMI_ITEM_ALLOWLIST),
            snapshots["spawn"]["visible_items"],
        )
        self.assertEqual(len(self.manifest["access_stages"]) + 1, len(snapshots))
        self.assertEqual(
            {
                "spawn": 4,
                "sbb:awakened": 4,
                "sbb:stone_knowledge": 6,
                "sbb:fiber_knowledge": 7,
                "sbb:edge_knowledge": 6,
                "sbb:knife_knowledge": 53,
                "sbb:food_knowledge": 55,
                "sbb:hearth_knowledge": 57,
                "sbb:night_knowledge": 58,
                "sbb:woodcraft_knowledge": 48,
                "sbb:stone_tool_knowledge": 52,
                "sbb:clay_knowledge": 79,
                "sbb:pottery_knowledge": 84,
                "sbb:settlement_knowledge": 102,
                "sbb:charcoal_knowledge": 86,
                "sbb:prospecting_knowledge": 88,
                "sbb:copperwork_knowledge": 93,
                "sbb:age_1_dawn": 111,
                FUTURE_STAGE_ID: 141,
            },
            {state: snapshot["visible_item_count"] for state, snapshot in snapshots.items()},
        )
        self.assertEqual(
            {state: snapshot["visible_item_count"] for state, snapshot in snapshots.items()},
            {state: snapshot["visible_entry_count"] for state, snapshot in snapshots.items()},
        )
        self.assertTrue(
            all(not snapshot["visible_non_item_entries"] for snapshot in snapshots.values())
        )
        self.assertTrue(
            set(OVERWORLD_LOG_ITEM_IDS).isdisjoint(snapshots["spawn"]["visible_items"])
        )
        for one_prerequisite in ("sbb:edge_knowledge", "sbb:fiber_knowledge"):
            self.assertTrue(
                set(OVERWORLD_LOG_ITEM_IDS).isdisjoint(
                    snapshots[one_prerequisite]["visible_items"]
                )
            )
        self.assertTrue(
            set(OVERWORLD_LOG_ITEM_IDS)
            <= set(snapshots["sbb:knife_knowledge"]["visible_items"])
        )
        self.assertNotIn("sbb_core:field_journal", snapshots["spawn"]["visible_items"])
        for stage_id in ("sbb:fiber_knowledge", "sbb:woodcraft_knowledge"):
            self.assertIn("sbb_core:field_journal", rules[stage_id]["items"])
        self.assertIn("sbb_core:field_journal", rules["sbb:woodcraft_knowledge"]["recipe_ids"])
        self.assertIn("sbb_core:bedroll", rules["sbb:night_knowledge"]["items"])
        self.assertNotIn("sbb_core:bedroll", rules["sbb:hearth_knowledge"]["items"])
        for hidden_copper_item in (
            "minecraft:copper_ore",
            "minecraft:deepslate_copper_ore",
            "minecraft:raw_copper",
            "minecraft:raw_copper_block",
        ):
            self.assertNotIn(hidden_copper_item, future["unlocks_items"])

    def test_emi_source_fluids_use_the_standard_presentation_only_tag(self) -> None:
        fluid_tag = json.loads((REPO / EMI_HIDDEN_FLUID_TAG_REL).read_text(encoding="utf-8"))
        self.assertEqual(
            {
                "replace": False,
                "values": sorted(EMI_PERMANENTLY_HIDDEN_FLUID_IDS),
            },
            fluid_tag,
        )
        self.assertEqual(
            {"minecraft:lava", "minecraft:milk", "minecraft:water"},
            set(fluid_tag["values"]),
        )

    def test_registry_classification_drives_exact_new_item_locks(self) -> None:
        rules = build_stage_rules(self.manifest)
        self.assertIn("sbb_core:prepared_roots", rules["sbb:knife_knowledge"]["items"])
        self.assertNotIn(
            "sbb_core:prepared_roots",
            rules["sbb:knife_knowledge"].get("recipe_items", []),
        )
        for surface in ("items", "recipe_items"):
            self.assertIn("sbb_core:roasted_roots", rules["sbb:hearth_knowledge"][surface])
            self.assertIn("sbb_core:unfired_mold", rules["sbb:copperwork_knowledge"][surface])

    def test_sparse_story_marker_is_visible_and_never_stage_locked(self) -> None:
        visible = self.manifest["registry_classification"]["intentional_world_story_visible"]
        self.assertEqual(["sbb_core:sealed_hearth_marker"], [entry["id"] for entry in visible])
        outputs = build_outputs(REPO, self.manifest_path)
        stage_outputs = [
            content
            for path, content in outputs.items()
            if "progressivestages" in path.parts
        ]
        self.assertFalse(any(b"sbb_core:sealed_hearth_marker" in content for content in stage_outputs))

    def test_sparse_story_marker_stage_lock_is_rejected(self) -> None:
        changed = copy.deepcopy(self.manifest)
        changed["registry_classification"]["stage_locked"].append(
            {
                "id": "sbb_core:sealed_hearth_marker",
                "kind": "block",
                "stage": "sbb:stone_knowledge",
                "surfaces": ["blocks"],
            }
        )
        errors, _ = validate_manifest(changed)
        self.assertTrue(any("world-story resources must not be stage-locked" in error for error in errors))

    def test_access_tokens_are_hidden_and_stage_varying_recipes_can_reappear(self) -> None:
        self.assertTrue(all(stage.get("hidden") is True for stage in self.manifest["access_stages"]))
        rules = build_stage_rules(self.manifest)
        self.assertEqual(
            {
                "sbb:settlement_oak_planks",
                "sbb:settlement_crafting_table",
                "sbb:settlement_proper_bed",
            },
            set(rules["sbb:settlement_knowledge"]["recipe_ids"]),
        )
        viewer = (REPO / "pack/kubejs/server_scripts/sbb_recipe_viewer_gates.js").read_text(encoding="utf-8")
        for recipe in rules["sbb:settlement_knowledge"]["recipe_ids"]:
            self.assertNotIn(recipe, viewer)

    def test_generated_content_has_no_pseudo_hearth_registry_id(self) -> None:
        outputs = build_outputs(REPO, self.manifest_path)
        self.assertFalse(
            any(b"sbb_core:protected_hearth" in content for content in outputs.values())
        )

    def test_release_pipeline_runs_all_static_content_gates_at_0_0_3(self) -> None:
        automated = (REPO / "tools/RUN_AUTOMATED_TESTS.ps1").read_text(encoding="utf-8")
        export = (REPO / "tools/BUILD_AND_EXPORT.ps1").read_text(encoding="utf-8")
        ci = (REPO / ".github/workflows/ci.yml").read_text(encoding="utf-8")
        for source in (automated, export, ci):
            for gate in (
                "generate_stone_age_content.py",
                "validate_stone_age.py",
                "validate_kubejs_scripts.py",
                "scan_runtime_log.py",
            ):
                self.assertIn(gate, source)
        for source in (automated, export, ci):
            self.assertIn("runtime-clean.txt", source)
        self.assertEqual("0.0.3-prealpha", VERSION)
        self.assertEqual("SevTech-But-Better-0.0.3-prealpha.mrpack", CLIENT_NAME)
        self.assertEqual("SevTech-But-Better-0.0.3-prealpha-server.zip", SERVER_NAME)
        self.assertEqual("sbb_core-0.0.3-prealpha.jar", CORE_NAME)


if __name__ == "__main__":
    unittest.main()
