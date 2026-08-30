#!/usr/bin/env python3
"""Validate the bounded This Rocks native-cell snow replacement seam."""

from __future__ import annotations

import argparse
import json
from pathlib import Path
from typing import Any


OVERWORLD_STICK_FEATURES = (
    "acacia_stick",
    "bamboo_stick",
    "birch_stick",
    "cherry_stick",
    "dark_oak_stick",
    "jungle_stick",
    "mangrove_stick",
    "oak_stick",
    "spruce_stick",
)
NETHER_STICK_FEATURES = ("crimson_stick", "warped_stick")
GROUND_ROCK_FEATURES = ("gravel_rock", "rock")
CONFIGURED_FEATURES = GROUND_ROCK_FEATURES + OVERWORLD_STICK_FEATURES
PLACED_FEATURES = GROUND_ROCK_FEATURES + OVERWORLD_STICK_FEATURES
SNOW_TARGET_BLOCKS = ("minecraft:air", "minecraft:snow")
GROUND_SUPPORT_BLOCKS = (
    "minecraft:grass_block",
    "minecraft:dirt",
    "minecraft:coarse_dirt",
    "minecraft:podzol",
    "minecraft:rooted_dirt",
    "minecraft:mycelium",
    "minecraft:moss_block",
    "minecraft:mud",
    "minecraft:muddy_mangrove_roots",
    "minecraft:sand",
    "minecraft:red_sand",
    "minecraft:gravel",
    "minecraft:stone",
    "minecraft:calcite",
    "minecraft:snow_block",
    "minecraft:ice",
    "minecraft:packed_ice",
    "minecraft:blue_ice",
    "minecraft:clay",
    "minecraft:terracotta",
    "minecraft:white_terracotta",
    "minecraft:orange_terracotta",
    "minecraft:yellow_terracotta",
    "minecraft:brown_terracotta",
    "minecraft:red_terracotta",
    "minecraft:light_gray_terracotta",
)


def _weighted_state(feature: str, variation: str, weight: int) -> dict[str, Any]:
    return {
        "data": {
            "Name": f"rocks:{feature}",
            "Properties": {"variation": variation, "waterlogged": "false"},
        },
        "weight": weight,
    }


def expected_configured_feature(feature: str) -> dict[str, Any]:
    if feature not in CONFIGURED_FEATURES:
        raise ValueError(f"unsupported This Rocks feature {feature!r}")
    variations = (
        (("tiny", 10), ("small", 7), ("medium", 5), ("large", 1))
        if feature in GROUND_ROCK_FEATURES
        else (("small", 7), ("medium", 5), ("large", 1))
    )
    predicates: list[dict[str, Any]] = [
        {
            "type": "minecraft:matching_blocks",
            "blocks": list(SNOW_TARGET_BLOCKS),
        }
    ]
    if feature in GROUND_ROCK_FEATURES:
        predicates.append(
            {
                "type": "minecraft:matching_blocks",
                "blocks": list(GROUND_SUPPORT_BLOCKS),
                "offset": [0, -1, 0],
            }
        )
    return {
        "type": "minecraft:random_patch",
        "config": {
            "feature": {
                "feature": {
                    "type": "minecraft:simple_block",
                    "config": {
                        "to_place": {
                            "type": "minecraft:weighted_state_provider",
                            "entries": [
                                _weighted_state(feature, variation, weight)
                                for variation, weight in variations
                            ],
                        }
                    },
                },
                "placement": [
                    {
                        "type": "minecraft:block_predicate_filter",
                        "predicate": {
                            "type": "minecraft:all_of",
                            "predicates": predicates,
                        },
                    }
                ],
            },
            "tries": 128,
            "xz_spread": 0,
            "y_spread": 0,
        },
    }


def expected_placed_feature(feature: str) -> dict[str, Any]:
    if feature not in PLACED_FEATURES:
        raise ValueError(f"unsupported placed This Rocks feature {feature!r}")
    return {
        "feature": f"rocks:{feature}",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 2},
            {"type": "minecraft:count", "count": 2},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:heightmap", "heightmap": "MOTION_BLOCKING_NO_LEAVES"},
            {"type": "minecraft:biome"},
        ],
    }


def validate_configured_feature_document(feature: str, document: Any) -> list[str]:
    expected = expected_configured_feature(feature)
    if document == expected:
        return []
    errors = [f"{feature}: configured feature differs from the exact native-cell snow contract"]
    try:
        predicates = document["config"]["feature"]["placement"][0]["predicate"]["predicates"]
        target_blocks = tuple(predicates[0]["blocks"])
        if target_blocks != SNOW_TARGET_BLOCKS:
            errors.append(f"{feature}: current-cell target must be exactly air plus thin snow")
        if feature in GROUND_ROCK_FEATURES:
            support_blocks = tuple(predicates[1]["blocks"])
            if "minecraft:snow" in support_blocks:
                errors.append(f"{feature}: thin snow must not be admitted as below-support")
            if support_blocks != GROUND_SUPPORT_BLOCKS:
                errors.append(f"{feature}: below-support surface contract differs")
    except (KeyError, IndexError, TypeError):
        errors.append(f"{feature}: configured feature predicate structure is malformed")
    return errors


def _load_json(path: Path) -> Any:
    return json.loads(path.read_text(encoding="utf-8"))


def validate_this_rocks_worldgen(repo: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    configured_root = repo / "pack/kubejs/data/rocks/worldgen/configured_feature"
    placed_root = repo / "pack/kubejs/data/rocks/worldgen/placed_feature"

    actual_configured = {path.stem for path in configured_root.glob("*.json")}
    if actual_configured != set(CONFIGURED_FEATURES):
        errors.append(
            "configured-feature override coverage differs: "
            f"missing={sorted(set(CONFIGURED_FEATURES) - actual_configured)}, "
            f"extra={sorted(actual_configured - set(CONFIGURED_FEATURES))}"
        )
    for feature in NETHER_STICK_FEATURES:
        if (configured_root / f"{feature}.json").exists():
            errors.append(f"{feature}: Nether provider configuration must remain upstream-owned")
    for feature in CONFIGURED_FEATURES:
        path = configured_root / f"{feature}.json"
        try:
            document = _load_json(path)
        except (OSError, json.JSONDecodeError) as exc:
            errors.append(f"{feature}: configured feature is unreadable: {exc}")
            continue
        errors.extend(validate_configured_feature_document(feature, document))

    actual_placed = {path.stem for path in placed_root.glob("*.json")}
    if actual_placed != set(PLACED_FEATURES):
        errors.append(
            "placed-feature override coverage differs: "
            f"missing={sorted(set(PLACED_FEATURES) - actual_placed)}, "
            f"extra={sorted(actual_placed - set(PLACED_FEATURES))}"
        )
    for feature in PLACED_FEATURES:
        path = placed_root / f"{feature}.json"
        try:
            document = _load_json(path)
        except (OSError, json.JSONDecodeError) as exc:
            errors.append(f"{feature}: placed feature is unreadable: {exc}")
            continue
        if document != expected_placed_feature(feature):
            errors.append(f"{feature}: provider ID or pack density/heightmap contract differs")

    for feature in ("rock", "gravel_rock"):
        modifier_path = repo / f"pack/kubejs/data/rocks/neoforge/biome_modifier/{feature}.json"
        try:
            modifier = _load_json(modifier_path)
        except (OSError, json.JSONDecodeError) as exc:
            errors.append(f"{feature}: biome modifier is unreadable: {exc}")
            continue
        expected_modifier = {
            "type": "rocks:add_features_with_blacklist",
            "blacklist": ["#minecraft:is_nether", "#minecraft:is_end"],
            "features": f"rocks:{feature}",
            "step": "top_layer_modification",
            "whitelist": ["#minecraft:is_overworld"],
        }
        if modifier != expected_modifier:
            errors.append(f"{feature}: provider-owned Overworld biome modifier contract differs")

    fallback_path = repo / "pack/kubejs/data/sbb/neoforge/biome_modifier/overworld_oak_stick_fallback.json"
    try:
        fallback = _load_json(fallback_path)
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"oak fallback biome modifier is unreadable: {exc}")
    else:
        if fallback.get("features") != "rocks:oak_stick" or fallback.get("type") != "rocks:add_features_with_blacklist":
            errors.append("oak fallback must continue referencing the provider-owned rocks:oak_stick feature")
        expected_fallback_blacklist = {
            "#c:is_cherry_grove",
            "#c:is_dark_forest",
            "#c:is_mangrove_swamp",
            "#c:is_plains",
            "#c:is_swamp",
            "#minecraft:is_forest",
            "#minecraft:is_jungle",
            "#minecraft:is_ocean",
            "#minecraft:is_savanna",
            "#minecraft:is_taiga",
        }
        actual_fallback_blacklist = fallback.get("blacklist", [])
        if (
            set(actual_fallback_blacklist) != expected_fallback_blacklist
            or len(actual_fallback_blacklist) != len(set(actual_fallback_blacklist))
        ):
            errors.append("oak fallback must exclude every provider-owned stick biome plus oceans exactly once")

    mixin_config_path = repo / "core/sbb_core/src/main/resources/sbb_core.mixins.json"
    try:
        registered_mixins = _load_json(mixin_config_path).get("mixins", [])
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"sbb_core.mixins.json is unreadable: {exc}")
        registered_mixins = []
    for mixin_stem in ("ThisRocksRockShapeMixin", "ThisRocksStickShapeMixin"):
        mixin_path = repo / "core/sbb_core/src/main/java/dev/sbb/core/mixin" / f"{mixin_stem}.java"
        try:
            source = mixin_path.read_text(encoding="utf-8")
        except OSError as exc:
            errors.append(f"{mixin_stem}: shape-only compatibility source is unreadable: {exc}")
            continue
        if mixin_stem not in registered_mixins:
            errors.append(f"{mixin_stem}: shape-only compatibility mixin is not registered")
        if 'method = "getShape"' not in source:
            errors.append(f"{mixin_stem}: compact provider getShape seam is missing")
        if "canSurvive" in source or "allowThinSnowSupport" in source or "SnowSupport" in source:
            errors.append(f"{mixin_stem}: snow placement must not use a survival mixin")

    retired_policy = repo / "core/sbb_core/src/main/java/dev/sbb/core/integration/ThisRocksSnowSupportPolicy.java"
    if retired_policy.exists():
        errors.append("retired ThisRocksSnowSupportPolicy still exists")

    return errors, {
        "status": "PASS" if not errors else "FAIL",
        "configured_feature_overrides": len(CONFIGURED_FEATURES),
        "placed_feature_overrides": len(PLACED_FEATURES),
        "target_contract": "air_or_thin_snow_at_native_heightmap_cell",
        "below_support_contract": "thin_snow_rejected_snow_block_retained",
        "density_contract": "rarity_2_count_2_motion_blocking_no_leaves",
        "runtime_boundary": "fresh_chunk_snowy_biome_acceptance_required",
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    args = parser.parse_args(argv)
    try:
        errors, summary = validate_this_rocks_worldgen(args.repo.resolve())
    except (OSError, ValueError, KeyError, TypeError, json.JSONDecodeError) as exc:
        errors, summary = [str(exc)], {"status": "FAIL"}
    print(json.dumps({"summary": summary, "errors": errors}, indent=2, sort_keys=True))
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
