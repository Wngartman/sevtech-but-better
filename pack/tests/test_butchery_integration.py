from __future__ import annotations

import json
import shutil
import sys
import tempfile
import unittest
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from validate_butchery_integration import validate_butchery_integration  # noqa: E402


class ButcheryIntegrationTests(unittest.TestCase):
    def test_exact_provider_owned_seam_and_runtime_boundary(self) -> None:
        errors, summary = validate_butchery_integration(REPO)
        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual(
            "dedicated_startup_passed_live_acceptance_pending",
            summary["runtime_status"],
        )
        self.assertEqual(2, summary["admitted_mods"])
        self.assertEqual(13, summary["authored_recipes"])
        self.assertEqual(6, summary["carcass_recipes"])
        self.assertEqual(6, summary["campfire_recipes"])
        self.assertEqual(6, summary["yield_tables"])
        self.assertEqual(
            "dependency_retained_recipes_disabled_separate_admission_required",
            summary["tannery_status"],
        )

    def test_canonical_knife_and_hook_are_inventory_craftable(self) -> None:
        knife_tag = json.loads(
            (REPO / "pack/kubejs/data/c/tags/item/tools/knife.json").read_text(encoding="utf-8")
        )
        self.assertEqual(
            {"replace": False, "values": ["primitivestart:flint_knife"]},
            knife_tag,
        )

        hook = json.loads(
            (REPO / "pack/kubejs/data/sbb/recipe/primitive_meat_hook.json").read_text(encoding="utf-8")
        )
        self.assertEqual("minecraft:crafting_shapeless", hook["type"])
        self.assertEqual(
            [
                {"item": "minecraft:stick"},
                {"item": "minecraft:stick"},
                {"item": "primitivestart:twine"},
            ],
            hook["ingredients"],
        )
        self.assertEqual({"id": "butchercraft:meat_hook_item", "count": 1}, hook["result"])

    def test_all_six_carcasses_use_bounded_loot_and_provider_models(self) -> None:
        recipe_root = REPO / "pack/kubejs/data/sbb/recipe"
        species = {"cow", "pig", "sheep", "goat", "chicken", "rabbit"}
        paths = {
            path.stem.removeprefix("primitive_").removesuffix("_on_hook"): path
            for path in recipe_root.glob("primitive_*_on_hook.json")
        }
        self.assertEqual(species, set(paths))
        for name, path in paths.items():
            with self.subTest(species=name):
                recipe = json.loads(path.read_text(encoding="utf-8"))
                self.assertEqual("butchercraft:meat_hook", recipe["type"])
                self.assertEqual(1, len(recipe["tools"]))
                tool = recipe["tools"][0]
                self.assertEqual({"tag": "c:tools/knife"}, tool["tool"])
                self.assertEqual(f"sbb:butchery/{name}", tool["loot_table"])
                self.assertFalse(tool["loot_table"].startswith("butchercraft:"))
                self.assertEqual([], tool["effects"])
                self.assertEqual(1, len(tool["models"]))
                self.assertTrue(tool["models"][0]["location"].startswith("butchercraft:meathook/"))

    def test_species_scaled_yields_are_exact_and_deterministic(self) -> None:
        expected = {
            "cow": ("butchercraft:beef_ribs", 2.0, "minecraft:bone", 2.0),
            "pig": ("butchercraft:pork_roast", 2.0, "minecraft:bone", 1.0),
            "sheep": ("butchercraft:lamb_roast", 1.0, "minecraft:bone", 1.0),
            "goat": ("butchercraft:goat_chop", 1.0, "minecraft:bone", 1.0),
            "chicken": ("butchercraft:chicken_breast", 2.0, "minecraft:bone_meal", 1.0),
            "rabbit": ("butchercraft:rabbit_leg", 2.0, "minecraft:bone_meal", 1.0),
        }
        loot_root = REPO / "pack/kubejs/data/sbb/loot_table/butchery"
        self.assertEqual({f"{species}.json" for species in expected}, {path.name for path in loot_root.glob("*.json")})
        for species, expected_yield in expected.items():
            with self.subTest(species=species):
                table = json.loads((loot_root / f"{species}.json").read_text(encoding="utf-8"))
                self.assertEqual(f"sbb:butchery/{species}", table["random_sequence"])
                self.assertEqual(2, len(table["pools"]))
                actual_yield: list[str | float] = []
                for pool in table["pools"]:
                    self.assertEqual(1.0, pool["rolls"])
                    self.assertEqual(0.0, pool["bonus_rolls"])
                    self.assertEqual(1, len(pool["entries"]))
                    self.assertEqual(1, len(pool["functions"]))
                    self.assertEqual("minecraft:set_count", pool["functions"][0]["function"])
                    self.assertIs(pool["functions"][0]["add"], False)
                    actual_yield.extend((pool["entries"][0]["name"], pool["functions"][0]["count"]))
                self.assertEqual(expected_yield, tuple(actual_yield))

    def test_selected_six_campfire_item_pairs_are_exact(self) -> None:
        expected = {
            "cooked_beef_ribs_from_campfire.json": ("beef_ribs", "cooked_beef_ribs"),
            "cooked_pork_roast_from_campfire.json": ("pork_roast", "cooked_pork_roast"),
            "cooked_lamb_roast_from_campfire.json": ("lamb_roast", "cooked_lamb_roast"),
            "cooked_goat_chop_from_campfire.json": ("goat_chop", "cooked_goat_chop"),
            "cooked_chicken_breast_from_campfire.json": ("chicken_breast", "cooked_chicken_breast"),
            "cooked_rabbit_leg_from_campfire.json": ("rabbit_leg", "cooked_rabbit_leg"),
        }
        recipe_root = REPO / "pack/kubejs/data/sbb/recipe"
        for filename, (input_path, output_path) in expected.items():
            with self.subTest(recipe=filename):
                recipe = json.loads((recipe_root / filename).read_text(encoding="utf-8"))
                self.assertEqual("minecraft:campfire_cooking", recipe["type"])
                self.assertEqual({"item": f"butchercraft:{input_path}"}, recipe["ingredient"])
                self.assertEqual(
                    {"count": 1, "id": f"butchercraft:{output_path}"},
                    recipe["result"],
                )
                self.assertEqual(600, recipe["cookingtime"])
                self.assertEqual(0.35, recipe["experience"])

    def test_tannery_is_retained_but_has_no_admitted_recipes(self) -> None:
        lock = json.loads((REPO / "pack/runtime-mods.lock.json").read_text(encoding="utf-8"))
        tannery = next(mod for mod in lock["mods"] if mod["slug"] == "butchercraft-tannery")
        self.assertEqual(["MT2Xm0ih"], tannery["dependencies"])
        self.assertEqual(
            {"type": "required", "version_range": "[2.6.4,)", "side": "BOTH"},
            tannery["jar_metadata_evidence"]["declared_dependencies"]["butchercraft"],
        )

        gate = (REPO / "pack/kubejs/server_scripts/sbb_butchery_tannery_gates.js").read_text(encoding="utf-8")
        self.assertEqual(1, gate.count("event.remove({ mod: 'butchercraft' });"))
        self.assertEqual(1, gate.count("event.remove({ mod: 'butchercrafttannery' });"))
        for path in (REPO / "pack/kubejs/data/sbb/recipe").glob("*.json"):
            self.assertNotIn("butchercrafttannery:", path.read_text(encoding="utf-8"), path.name)

    def test_validator_rejects_generic_or_deleted_sbb_content(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            fixture_repo = Path(temporary)
            shutil.copytree(REPO / "pack", fixture_repo / "pack")
            recipe_path = fixture_repo / "pack/kubejs/data/sbb/recipe/primitive_carcass_on_hook.json"
            recipe_path.write_text(
                json.dumps(
                    {
                        "type": "butchercraft:meat_hook",
                        "carcass": {"item": "sbb_core:carcass"},
                    }
                ),
                encoding="utf-8",
            )
            errors, summary = validate_butchery_integration(fixture_repo)
            self.assertEqual("FAIL", summary["status"])
            self.assertTrue(any("recipe surface" in error for error in errors))
            self.assertTrue(any("generic SBB carcass/tanning" in error for error in errors))
            self.assertTrue(any("deleted SBB item/block IDs" in error for error in errors))

    def test_validator_rejects_non_provider_loot_or_model_references(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            fixture_repo = Path(temporary)
            shutil.copytree(REPO / "pack", fixture_repo / "pack")
            recipe_path = fixture_repo / "pack/kubejs/data/sbb/recipe/primitive_cow_on_hook.json"
            recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
            recipe["tools"][0]["loot_table"] = "sbb:butchery/generic_carcass"
            recipe["tools"][0]["models"][0]["location"] = "minecraft:block/air"
            recipe_path.write_text(json.dumps(recipe), encoding="utf-8")
            errors, summary = validate_butchery_integration(fixture_repo)
            self.assertEqual("FAIL", summary["status"])
            self.assertTrue(any("provider loot/model seam" in error for error in errors))

    def test_validator_rejects_native_high_yield_tables_and_count_inflation(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            fixture_repo = Path(temporary)
            shutil.copytree(REPO / "pack", fixture_repo / "pack")
            recipe_path = fixture_repo / "pack/kubejs/data/sbb/recipe/primitive_cow_on_hook.json"
            recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
            recipe["tools"][0]["loot_table"] = "butchercraft:meat_hook/butcher_cow"
            recipe_path.write_text(json.dumps(recipe), encoding="utf-8")
            loot_path = fixture_repo / "pack/kubejs/data/sbb/loot_table/butchery/cow.json"
            loot = json.loads(loot_path.read_text(encoding="utf-8"))
            loot["pools"][0]["functions"][0]["count"] = 65.0
            loot_path.write_text(json.dumps(loot), encoding="utf-8")
            errors, summary = validate_butchery_integration(fixture_repo)
            self.assertEqual("FAIL", summary["status"])
            self.assertTrue(any("native high-yield" in error for error in errors))
            self.assertTrue(any("exact bounded count" in error for error in errors))


if __name__ == "__main__":
    unittest.main()
