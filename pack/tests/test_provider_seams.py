import copy
import json
import sys
import unittest
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from validate_this_rocks_worldgen import (  # noqa: E402
    CONFIGURED_FEATURES,
    GROUND_ROCK_FEATURES,
    GROUND_SUPPORT_BLOCKS,
    NETHER_STICK_FEATURES,
    PLACED_FEATURES,
    SNOW_TARGET_BLOCKS,
    expected_configured_feature,
    expected_placed_feature,
    validate_configured_feature_document,
    validate_this_rocks_worldgen,
)


KNIFE_BLADE = (
    REPO
    / "pack/kubejs/data/simpleknapping/knapping_recipes/flint_knife_blade.json"
)
MIXIN_CONFIG = REPO / "core/sbb_core/src/main/resources/sbb_core.mixins.json"


class ProviderSeamTests(unittest.TestCase):
    def test_knife_blade_keeps_native_pattern_but_yields_one_blade(self) -> None:
        recipe = json.loads(KNIFE_BLADE.read_text(encoding="utf-8"))

        self.assertEqual("simpleknapping:flint", recipe["knapping_type"])
        self.assertEqual(
            [" X X ", "XX XX", "XX XX", "XX XX", "XX XX"],
            recipe["pattern"],
        )
        self.assertEqual(
            {"item": "simpleknapping:flint_knife_blade", "count": 1},
            recipe["result"],
        )

    def test_provider_compatibility_mixins_are_registered(self) -> None:
        mixins = json.loads(MIXIN_CONFIG.read_text(encoding="utf-8"))["mixins"]

        self.assertIn("ButchercraftAngryGoalMixin", mixins)
        self.assertIn("FriendlyOrNotSpeciesMixin", mixins)
        self.assertIn("SimpleKnappingDedicatedNetworkMixin", mixins)
        self.assertIn("SimpleKnappingSettingsNetworkInvoker", mixins)
        self.assertIn("ThisRocksRockShapeMixin", mixins)
        self.assertIn("ThisRocksStickShapeMixin", mixins)

    def test_this_rocks_native_cell_snow_contract_is_complete(self) -> None:
        errors, summary = validate_this_rocks_worldgen(REPO)

        self.assertEqual([], errors)
        self.assertEqual("PASS", summary["status"])
        self.assertEqual(11, summary["configured_feature_overrides"])
        self.assertEqual(11, summary["placed_feature_overrides"])
        self.assertEqual(
            "fresh_chunk_snowy_biome_acceptance_required",
            summary["runtime_boundary"],
        )

    def test_every_override_keeps_provider_ids_weights_and_pack_density(self) -> None:
        configured_root = REPO / "pack/kubejs/data/rocks/worldgen/configured_feature"
        placed_root = REPO / "pack/kubejs/data/rocks/worldgen/placed_feature"

        for feature in CONFIGURED_FEATURES:
            with self.subTest(configured_feature=feature):
                document = json.loads(
                    (configured_root / f"{feature}.json").read_text(encoding="utf-8")
                )
                self.assertEqual(expected_configured_feature(feature), document)
        for feature in PLACED_FEATURES:
            with self.subTest(placed_feature=feature):
                document = json.loads(
                    (placed_root / f"{feature}.json").read_text(encoding="utf-8")
                )
                self.assertEqual(expected_placed_feature(feature), document)

        for feature in NETHER_STICK_FEATURES:
            with self.subTest(upstream_owned_nether_feature=feature):
                self.assertFalse((configured_root / f"{feature}.json").exists())

    def test_snow_is_a_current_cell_target_and_never_thin_below_support(self) -> None:
        for feature in GROUND_ROCK_FEATURES:
            with self.subTest(feature=feature):
                document = expected_configured_feature(feature)
                predicates = document["config"]["feature"]["placement"][0]["predicate"]["predicates"]
                self.assertEqual(list(SNOW_TARGET_BLOCKS), predicates[0]["blocks"])
                self.assertEqual(list(GROUND_SUPPORT_BLOCKS), predicates[1]["blocks"])
                self.assertNotIn("minecraft:snow", predicates[1]["blocks"])
                self.assertIn("minecraft:snow_block", predicates[1]["blocks"])

                floating = copy.deepcopy(document)
                floating_predicates = floating["config"]["feature"]["placement"][0]["predicate"]["predicates"]
                floating_predicates[1]["blocks"].append("minecraft:snow")
                errors = validate_configured_feature_document(feature, floating)
                self.assertTrue(any("thin snow must not be admitted as below-support" in error for error in errors))

    def test_missing_snow_target_is_rejected(self) -> None:
        document = expected_configured_feature("oak_stick")
        predicates = document["config"]["feature"]["placement"][0]["predicate"]["predicates"]
        predicates[0]["blocks"] = ["minecraft:air"]

        errors = validate_configured_feature_document("oak_stick", document)

        self.assertTrue(any("current-cell target must be exactly air plus thin snow" in error for error in errors))


if __name__ == "__main__":
    unittest.main()
