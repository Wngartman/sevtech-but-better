from __future__ import annotations

import copy
import json
import sys
import unittest
from pathlib import Path


SPEC_ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SPEC_ROOT))

from policy_validation import (  # noqa: E402
    classification_report,
    declared_runtime_boundaries,
    load_json_yaml,
    validate_schema,
    validate_semantics,
)


class ProgressionPolicyTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls) -> None:
        cls.schema = load_json_yaml(SPEC_ROOT / "schema.yaml")
        cls.manifest = load_json_yaml(SPEC_ROOT / "vertical-slice.yaml")
        cls.snapshot = load_json_yaml(SPEC_ROOT / "registry-snapshot.prototype.yaml")
        cls.resources = {entry["id"]: entry for entry in cls.manifest["resources"]}
        cls.gates = {entry["id"]: entry for entry in cls.manifest["policy_gates"]}
        cls.stages = {entry["id"]: entry for entry in cls.manifest["stages"]}
        cls.capabilities = {entry["id"]: entry for entry in cls.manifest["capabilities"]}
        cls.edges = {entry["id"]: entry for entry in cls.manifest["acquisition_edges"]}

    def test_schema_and_semantic_validation(self) -> None:
        self.assertEqual([], validate_schema(self.manifest, self.schema))
        self.assertEqual([], validate_semantics(self.manifest))

    def test_no_tree_punching_and_log_gate(self) -> None:
        logs = self.resources["sbb:vanilla_logs"]
        self.assertEqual("prologue.cutting_edge", logs["obtain_policy"]["stage"])
        self.assertEqual("deny", logs["obtain_policy"]["before_stage"])
        self.assertIn("fake_player", self.gates["no_tree_punching"]["surfaces"])
        self.assertEqual("sbb:primitive_cutting_tool", self.edges["sbb:cut_log"]["inputs"][0])

    def test_primitive_chain_keeps_full_planks_and_table_out_of_prologue(self) -> None:
        rough = self.resources["sbb:primitive_wood_components"]
        full = self.resources["sbb:planks_and_crafting_table"]
        self.assertEqual("prologue.cutting_edge", rough["obtain_policy"]["stage"])
        self.assertEqual("age_0.fire_in_earth", full["reveal_policy"]["stage"])
        self.assertEqual("age_0.fire_in_earth", full["obtain_policy"]["stage"])
        self.assertEqual(["sbb:primitive_wood_components"], self.edges["sbb:process_wood"]["outputs"])
        self.assertEqual(["sbb:planks_and_crafting_table"], self.edges["sbb:settlement_carpentry"]["outputs"])

    def test_carcass_and_food_gate(self) -> None:
        carcass = self.resources["sbb:animal_carcass"]
        self.assertEqual("replace", carcass["loot_policy"]["before_stage"])
        self.assertIn("village_livestock", self.gates["carcass_food"]["surfaces"])
        self.assertIn("sbb:animal_carcass", self.edges["sbb:butcher_carcass"]["inputs"])
        self.assertEqual(["sbb:cooked_meal"], self.edges["sbb:cook_first_meal"]["outputs"])

    def test_protected_fire_gate(self) -> None:
        fire = self.resources["sbb:protected_fire"]
        self.assertEqual("prologue.prepared_fire", fire["use_policy"]["stage"])
        self.assertIn("rain", self.gates["protected_fire"]["surfaces"])
        self.assertEqual("sbb:cook_on_protected_fire", self.edges["sbb:cook_first_meal"]["process"])

    def test_bedroll_and_proper_bed_are_separate(self) -> None:
        self.assertEqual("prologue.hungry_night", self.resources["sbb:bedroll"]["use_policy"]["stage"])
        self.assertEqual("age_0.fire_in_earth", self.resources["sbb:proper_bed"]["obtain_policy"]["stage"])
        self.assertEqual("age_0.charcoal", self.resources["sbb:proper_bed"]["use_policy"]["stage"])
        self.assertEqual("age_0.fire_in_earth", self.edges["sbb:construct_proper_bed"]["minimum_stage"])
        self.assertEqual(["sbb:planks_and_crafting_table", "sbb:bedroll"], self.edges["sbb:construct_proper_bed"]["inputs"])
        self.assertIn("multiplayer_sleep_percentage", self.gates["bedroll_and_bed"]["surfaces"])
        sleep_rule = next(rule for rule in self.manifest["world_rules"] if rule["id"] == "sbb:proper_bed_sleep")
        self.assertIs(sleep_rule["values"]["prologue.read_land"], False)
        self.assertIs(sleep_rule["values"]["age_0.charcoal"], True)
        self.assertEqual(["age_0.charcoal"], self.stages["age_0.home_not_hole"]["parents"])
        self.assertIn("age_0.stranger_at_gate", self.stages["age_0.echoes_beneath_soil"]["parents"])

    def test_furnace_and_heat_gate(self) -> None:
        furnace = self.resources["sbb:furnace_family"]
        self.assertEqual("age_1.controlled_heat", furnace["reveal_policy"]["stage"])
        self.assertEqual("age_1.controlled_heat", furnace["use_policy"]["stage"])
        self.assertEqual("deny", furnace["automation_policy"]["before_stage"])
        self.assertIn("village_workstation", self.gates["furnace_heat"]["surfaces"])
        self.assertEqual("future_unimplemented", self.stages["age_1.controlled_heat"]["implementation_status"])
        self.assertTrue(self.stages["age_1.controlled_heat"]["transition"]["trigger"].startswith("sbb_future:"))

    def test_early_iron_contract_names_every_bypass_surface(self) -> None:
        for resource_id in ("sbb:early_iron_forms", "sbb:shield", "sbb:bucket_family"):
            resource = self.resources[resource_id]
            self.assertEqual("age_1.controlled_heat", resource["reveal_policy"]["stage"])
            self.assertEqual("age_1.controlled_heat", resource["obtain_policy"]["stage"])
            self.assertEqual("age_1.controlled_heat", resource["use_policy"]["stage"])
            self.assertEqual("deny", resource["obtain_policy"]["before_stage"])
            self.assertEqual("replace", resource["loot_policy"]["before_stage"])
            self.assertEqual("reject_and_return", resource["multiplayer_transfer_policy"]["before_stage"])
            self.assertEqual("hide_all_surfaces", resource["information_policy"]["before_stage"])
        gate = self.gates["early_iron_utilities"]
        for surface in ("shield_use", "bucket_use", "fluid_pickup", "entity_pickup", "container", "hopper", "fake_player"):
            self.assertIn(surface, gate["surfaces"])
        self.assertEqual(["sbb:early_iron_forms"], self.edges["sbb:forge_bucket"]["inputs"])
        self.assertEqual(["sbb:shield"], self.edges["sbb:forge_shield"]["outputs"])

    def test_named_structure_loot_contract_declares_fail_closed_policy(self) -> None:
        gate = self.gates["structure_loot_bypass"]
        for surface in (
            "shipwreck", "ruined_portal", "buried_treasure", "trial_chamber",
            "dungeon", "mineshaft", "village_chests", "archaeology", "fishing", "container_transfer",
        ):
            self.assertIn(surface, gate["surfaces"])
        self.assertEqual("replace", self.resources["sbb:structure_shortcuts"]["loot_policy"]["before_stage"])
        self.assertIn("stage-aware adapter", " ".join(gate["manual_checks"]))

    def test_pit_kiln_and_charcoal_gate(self) -> None:
        gate = self.gates["pit_kiln_charcoal"]
        self.assertIn("save_reload", gate["surfaces"])
        self.assertIn("thermal_state", gate["surfaces"])
        self.assertEqual("age_0.fire_in_earth", self.resources["sbb:charcoal"]["obtain_policy"]["stage"])
        self.assertEqual("age_0.charcoal", self.resources["sbb:charcoal"]["use_policy"]["stage"])
        self.assertIn("sbb:pit_kiln", self.edges["sbb:make_charcoal"]["inputs"])

    def test_save_policy_representation(self) -> None:
        authority = self.manifest["authority"]
        self.assertEqual("level_saved_data", authority["civilization"]["scope"])
        self.assertEqual("level_saved_data_player_records", authority["personal_expertise"]["scope"])
        for key in ("civilization", "personal_expertise", "village_reputation"):
            self.assertEqual("restart_safe", authority[key]["persistence"])
            self.assertEqual("explicit_safe_mode", authority[key]["failure_mode"])
            self.assertEqual("versioned_and_repairable", authority[key]["migration"])
        self.assertIs(authority["recovery"]["silent_fallback"], False)

    def test_future_hiding_and_create_exclusion_policy(self) -> None:
        create = self.resources["sbb:future_create"]
        self.assertEqual("forbidden_until_audit", create["classification"])
        self.assertEqual("hide_all_surfaces", create["information_policy"]["before_stage"])
        for surface in ("emi", "ponder", "tooltip", "manual"):
            self.assertIn(surface, create["information_policy"]["surfaces"])
        self.assertIn("fake_player", self.gates["future_hiding"]["surfaces"])
        self.assertIn("static_recipe_viewer_removal", self.gates["future_hiding"]["automated_checks"])
        self.assertTrue(any("live EMI stage refresh" in check for check in self.gates["future_hiding"]["manual_checks"]))

    def test_stage_transition_is_atomic_shared_and_join_safe(self) -> None:
        for stage in self.manifest["stages"]:
            self.assertIs(stage["transition"]["atomic"], True)
            self.assertEqual("server", stage["transition"]["authority"])
        self.assertEqual("server_snapshot_before_interaction", self.manifest["authority"]["join_in_progress"]["civilization_sync"])
        expected = {
            "sbb_core:read_the_land", "sbb_core:cutting_edge", "sbb_core:food_from_water",
            "sbb_core:first_cooked_meal", "sbb_core:hungry_night", "sbb_core:place_to_return",
            "sbb_core:stranger_at_gate", "sbb_core:fire_in_earth", "sbb_core:charcoal",
            "sbb_core:home_not_hole", "sbb_core:echoes_beneath_soil", "sbb_core:copper_proof",
        }
        triggers = {stage["transition"]["trigger"] for stage in self.manifest["stages"]}
        self.assertTrue(expected.issubset(triggers))
        copper = self.stages["age_0.copper_foreshadowing"]
        self.assertIs(copper["optional"], True)
        self.assertEqual("sbb_core:copper_proof", copper["transition"]["trigger"])
        self.assertNotEqual("sbb_core:copper_proof", self.stages["age_1.controlled_heat"]["transition"]["trigger"])

    def test_no_ordinary_edge_promotes_beyond_implemented_settlement(self) -> None:
        future = {stage_id for stage_id, stage in self.stages.items() if stage.get("implementation_status") == "future_unimplemented"}
        self.assertEqual({"age_1.controlled_heat", "age_2.mechanical_power"}, future)
        for edge in self.manifest["acquisition_edges"]:
            if edge["minimum_stage"] in future:
                self.assertEqual("future_unimplemented", edge.get("implementation_status"), edge["id"])
        self.assertEqual("future_unimplemented", self.edges["sbb:discover_ruin"]["implementation_status"])

    def test_village_reputation_gate(self) -> None:
        village = self.resources["sbb:village_assets"]
        self.assertEqual("village_and_player", self.manifest["authority"]["village_reputation"]["scope"])
        self.assertEqual("quarantine", village["multiplayer_transfer_policy"]["before_stage"])
        self.assertEqual("stolen_origin_and_laundering", village["multiplayer_transfer_policy"]["audit"])
        for surface in ("witness", "restitution", "group_laundering", "golem"):
            self.assertIn(surface, self.gates["village_reputation"]["surfaces"])
        self.assertIn("manifest_contract_only", self.gates["village_reputation"]["automated_checks"])
        evidence = " ".join(self.gates["village_reputation"]["manual_checks"])
        self.assertIn("source-wired but not executed", evidence)
        self.assertIn("no villager price modifier, stolen item provenance, or group laundering adapter", evidence)

    def test_multiplayer_transfer_gate(self) -> None:
        for resource in self.resources.values():
            self.assertIn(resource["multiplayer_transfer_policy"]["before_stage"], {"reject_and_return", "quarantine"})
            self.assertTrue(resource["multiplayer_transfer_policy"]["audit"])
        for surface in ("container", "hopper", "pipe", "fake_player", "stolen_provenance"):
            self.assertIn(surface, self.gates["multiplayer_transfer"]["surfaces"])
        self.assertIn("manifest_contract_only", self.gates["multiplayer_transfer"]["automated_checks"])
        self.assertIn("transfer_policy_unit_only", self.gates["multiplayer_transfer"]["automated_checks"])
        boundaries = declared_runtime_boundaries(self.manifest)
        self.assertTrue(any("no item provenance, group laundering, hopper, pipe, or fake-player transfer adapter" in entry for entry in boundaries))

    def test_mob_profile_transition(self) -> None:
        rule = next(rule for rule in self.manifest["world_rules"] if rule["id"] == "sbb:mob_profile")
        self.assertGreaterEqual(len(rule["values"]), 2)
        self.assertNotEqual(rule["values"]["prologue.read_land"], rule["values"]["age_0.fire_in_earth"])
        self.assertTrue(rule["dev_toggle"].startswith("/sbb mobprofile test"))
        self.assertIn("health_multiplier", self.gates["mob_profile"]["surfaces"])

    def test_optional_expertise_never_advances_civilization(self) -> None:
        stage = self.stages["expertise.kiln_sense"]
        capability = self.capabilities["sbb:kiln_state_clarity"]
        self.assertEqual("personal_expertise", stage["scope"])
        self.assertIs(stage["optional"], True)
        self.assertEqual("sbb_core:kiln_sense", stage["transition"]["trigger"])
        self.assertEqual("personal_expertise", capability["scope"])
        self.assertIs(capability["mandatory"], False)
        self.assertIn("Precise personal kiln progress", capability["reward"])
        self.assertIn("no civilization stage change", capability["reward"])

    def test_field_journal_classifies_only_the_custom_first_party_item(self) -> None:
        journal = self.resources["sbb:field_journal"]
        self.assertEqual([{"type": "id", "value": "sbb_core:field_journal"}], journal["selectors"])
        self.assertIn("patchouli_custom_book_binding", journal["sources"])
        self.assertNotIn("patchouli:guide_book", json.dumps(journal))

    def test_unclassified_report_is_actionable(self) -> None:
        report = classification_report(self.manifest, self.snapshot)
        self.assertEqual(0, report["blocking_count"])
        self.assertEqual("ACTION_REQUIRED", report["status"])
        self.assertEqual("RUNTIME_REGISTRY_CAPTURE_REQUIRED", report["actions"][0]["code"])
        mutated = copy.deepcopy(self.snapshot)
        mutated["entries"].append({
            "id": "sbb_core:unclassified_machine",
            "kind": "block",
            "namespace": "sbb_core",
            "player_facing": True,
            "source": "test",
        })
        failed = classification_report(self.manifest, mutated)
        self.assertEqual(1, failed["blocking_count"])
        self.assertIn("Add a manifest resource classification", failed["findings"][0]["action"])

    def test_static_reachability_detects_an_early_bypass(self) -> None:
        mutated = copy.deepcopy(self.manifest)
        edge = next(edge for edge in mutated["acquisition_edges"] if edge["id"] == "sbb:construct_masonry_furnace")
        edge["minimum_stage"] = "prologue.read_land"
        errors = validate_semantics(mutated)
        self.assertTrue(any("EARLY_REACHABILITY" in error and "furnace" in error for error in errors), errors)

    def test_static_reachability_detects_iron_shield_and_bucket_bypasses(self) -> None:
        for edge_id in ("sbb:refine_early_iron", "sbb:forge_shield", "sbb:forge_bucket"):
            with self.subTest(edge=edge_id):
                mutated = copy.deepcopy(self.manifest)
                edge = next(edge for edge in mutated["acquisition_edges"] if edge["id"] == edge_id)
                edge["minimum_stage"] = "prologue.read_land"
                errors = validate_semantics(mutated)
                self.assertTrue(any("EARLY_REACHABILITY" in error and edge_id in error for error in errors), errors)


if __name__ == "__main__":
    unittest.main()
