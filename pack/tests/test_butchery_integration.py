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
    def test_exact_static_admission_and_narrow_route(self) -> None:
        errors, summary = validate_butchery_integration(REPO)
        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual("static_only", summary["runtime_status"])
        self.assertEqual(2, summary["admitted_mods"])
        self.assertEqual(6, summary["authored_recipes"])

    def test_treated_hide_requires_the_completed_tannery_route(self) -> None:
        finish = json.loads(
            (REPO / "pack/kubejs/data/sbb/recipe/finish_treated_hide.json").read_text(encoding="utf-8")
        )
        self.assertEqual(
            [{"item": "minecraft:leather"}, {"item": "sbb_core:cordage"}],
            finish["ingredients"],
        )
        self.assertEqual({"id": "sbb_core:treated_hide", "count": 1}, finish["result"])
        serialized = json.dumps(finish, sort_keys=True)
        self.assertNotIn("butchercrafttannery:raw_hide", serialized)
        self.assertNotIn("butchercrafttannery:scraped_hide", serialized)

    def test_fantasy_effects_cannot_enter_the_primitive_hook_recipe(self) -> None:
        with tempfile.TemporaryDirectory() as temporary:
            fixture_repo = Path(temporary)
            shutil.copytree(REPO / "pack", fixture_repo / "pack")
            recipe_path = fixture_repo / "pack/kubejs/data/sbb/recipe/primitive_carcass_on_hook.json"
            recipe = json.loads(recipe_path.read_text(encoding="utf-8"))
            recipe["tools"][0]["effects"] = [
                {"location": "butchercraft:blood_splatter", "chance": 1.0}
            ]
            recipe_path.write_text(json.dumps(recipe), encoding="utf-8")
            errors, summary = validate_butchery_integration(fixture_repo)
            self.assertEqual("FAIL", summary["status"])
            self.assertTrue(any("codec shape" in error for error in errors))


if __name__ == "__main__":
    unittest.main()
