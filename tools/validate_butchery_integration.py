#!/usr/bin/env python3
"""Validate the v0.0.4 provider-owned Butchercraft opening seam.

This validation proves exact dependency pins and pack-authored data shapes,
and preserves the separately established dedicated-startup boundary. It does
not claim that the full client route or multiplayer behavior has passed.
Tannery remains pinned as a dependency whose recipes are disabled. Any future
hide-processing route requires a separate admission decision and live test.
"""

from __future__ import annotations

import argparse
import json
import sys
import tomllib
from pathlib import Path
from typing import Any


EXPECTED_RUNTIME_STATUS = {
    "butchercraft": (
        "dedicated_startup_and_static_contracts_passed_"
        "full_client_route_and_multiplayer_acceptance_pending"
    ),
    "butchercraft-tannery": (
        "dedicated_startup_and_static_contracts_passed_"
        "recipes_disabled_separate_admission_required"
    ),
}

EXPECTED_PINS: dict[str, dict[str, Any]] = {
    "butchercraft": {
        "project_id": "MT2Xm0ih",
        "version_id": "zv719GLo",
        "version": "2.6.5",
        "filename": "butchercraft-2.6.5.jar",
        "size": 1_981_194,
        "sha1": "6e58dfdf94c997ba288dd12460d2746852147eba",
        "sha512": "85d761f865e39d80a1746f1e75d26da75bc7ff5f3b647555877adadd65acbd75f4577d731208a72bd7846796e0bde515e1612f824d034a96d3c26d43bba572ee",
        "dependencies": [],
    },
    "butchercraft-tannery": {
        "project_id": "pJIcKIfo",
        "version_id": "gvBK4DPJ",
        "version": "1.0.3",
        "filename": "butchercrafttannery-1.0.3.jar",
        "size": 65_934,
        "sha1": "e4d0f093d12db6e51f0d6e1276013ae6a30b1dda",
        "sha512": "c1714811900a724a171f17fa5040fc1fb6dcbefc8536f050de8ecdca2a7de590871bb269e4ddaaa1f6a1afb7b74d6f540ca35514c6dd2e725484e301ac1c200c",
        "dependencies": ["MT2Xm0ih"],
    },
}

EXPECTED_KNIFE_TAG = {
    "replace": False,
    "values": ["primitivestart:flint_knife"],
}

EXPECTED_MEAT_HOOK_RECIPE = {
    "type": "minecraft:crafting_shapeless",
    "category": "equipment",
    "ingredients": [
        {"item": "minecraft:stick"},
        {"item": "minecraft:stick"},
        {"item": "primitivestart:twine"},
    ],
    "result": {"id": "butchercraft:meat_hook_item", "count": 1},
}

MODEL_ANIMATION = {
    "location": {"x": {"speed": 1.0}},
    "rotation": {},
    "scale": {
        "x": {"min": 1.0, "max": 1.0, "speed": 1.0},
        "y": {"min": 1.0, "max": 1.0, "speed": 1.0},
        "z": {"min": 1.0, "max": 1.0, "speed": 1.0},
    },
}

CARCASS_ROUTE: dict[str, dict[str, Any]] = {
    "cow": {
        "carcass": {"item": "butchercraft:cow_carcass"},
        "jei": ["butchercraft:beef_ribs", "minecraft:bone"],
        "uses": 6,
        "loot_table": "sbb:butchery/cow",
        "model": "butchercraft:meathook/cow",
        "yield": ("butchercraft:beef_ribs", 2.0, "minecraft:bone", 2.0),
    },
    "pig": {
        "carcass": {"item": "butchercraft:pig_carcass"},
        "jei": ["butchercraft:pork_roast", "minecraft:bone"],
        "uses": 6,
        "loot_table": "sbb:butchery/pig",
        "model": "butchercraft:meathook/pig",
        "yield": ("butchercraft:pork_roast", 2.0, "minecraft:bone", 1.0),
    },
    "sheep": {
        "carcass": {"item": "butchercraft:sheep_carcass"},
        "jei": ["butchercraft:lamb_roast", "minecraft:bone"],
        "uses": 6,
        "loot_table": "sbb:butchery/sheep",
        "model": "butchercraft:meathook/sheep",
        "yield": ("butchercraft:lamb_roast", 1.0, "minecraft:bone", 1.0),
    },
    "goat": {
        "carcass": {"item": "butchercraft:goat_carcass"},
        "jei": ["butchercraft:goat_chop", "minecraft:bone"],
        "uses": 6,
        "loot_table": "sbb:butchery/goat",
        "model": "butchercraft:meathook/goat",
        "yield": ("butchercraft:goat_chop", 1.0, "minecraft:bone", 1.0),
    },
    "chicken": {
        "carcass": {"tag": "butchercraft:chicken_carcass"},
        "jei": ["butchercraft:chicken_breast", "minecraft:bone_meal"],
        "uses": 4,
        "loot_table": "sbb:butchery/chicken",
        "model": "butchercraft:meathook/chicken",
        "yield": ("butchercraft:chicken_breast", 2.0, "minecraft:bone_meal", 1.0),
    },
    "rabbit": {
        "carcass": {"tag": "butchercraft:rabbit_carcass"},
        "jei": ["butchercraft:rabbit_leg", "minecraft:bone_meal"],
        "uses": 4,
        "loot_table": "sbb:butchery/rabbit",
        "model": "butchercraft:meathook/rabbit_gutted",
        "yield": ("butchercraft:rabbit_leg", 2.0, "minecraft:bone_meal", 1.0),
    },
}

CAMPFIRE_ROUTE: dict[str, tuple[str, str]] = {
    "cooked_beef_ribs_from_campfire.json": (
        "butchercraft:beef_ribs",
        "butchercraft:cooked_beef_ribs",
    ),
    "cooked_pork_roast_from_campfire.json": (
        "butchercraft:pork_roast",
        "butchercraft:cooked_pork_roast",
    ),
    "cooked_lamb_roast_from_campfire.json": (
        "butchercraft:lamb_roast",
        "butchercraft:cooked_lamb_roast",
    ),
    "cooked_goat_chop_from_campfire.json": (
        "butchercraft:goat_chop",
        "butchercraft:cooked_goat_chop",
    ),
    "cooked_chicken_breast_from_campfire.json": (
        "butchercraft:chicken_breast",
        "butchercraft:cooked_chicken_breast",
    ),
    "cooked_rabbit_leg_from_campfire.json": (
        "butchercraft:rabbit_leg",
        "butchercraft:cooked_rabbit_leg",
    ),
}


def _carcass_recipe(species: str) -> dict[str, Any]:
    route = CARCASS_ROUTE[species]
    return {
        "type": "butchercraft:meat_hook",
        "carcass": route["carcass"],
        "jei": [{"item": item_id} for item_id in route["jei"]],
        "tools": [
            {
                "uses": route["uses"],
                "tool": {"tag": "c:tools/knife"},
                "count": 1,
                "damage": True,
                "loot_table": route["loot_table"],
                "effects": [],
                "models": [
                    {
                        "IsBlock": True,
                        "location": route["model"],
                        "animation": MODEL_ANIMATION,
                    }
                ],
            }
        ],
    }


EXPECTED_CARCASS_RECIPES = {
    f"primitive_{species}_on_hook.json": _carcass_recipe(species)
    for species in CARCASS_ROUTE
}


def _loot_pool(item_id: str, count: float) -> dict[str, Any]:
    return {
        "rolls": 1.0,
        "bonus_rolls": 0.0,
        "entries": [{"type": "minecraft:item", "name": item_id}],
        "functions": [
            {
                "function": "minecraft:set_count",
                "count": count,
                "add": False,
            }
        ],
    }


def _yield_table(species: str) -> dict[str, Any]:
    cut_id, cut_count, byproduct_id, byproduct_count = CARCASS_ROUTE[species]["yield"]
    return {
        "pools": [
            _loot_pool(cut_id, cut_count),
            _loot_pool(byproduct_id, byproduct_count),
        ],
        "random_sequence": f"sbb:butchery/{species}",
    }


EXPECTED_YIELD_TABLES = {
    f"{species}.json": _yield_table(species)
    for species in CARCASS_ROUTE
}

EXPECTED_CAMPFIRE_RECIPES = {
    filename: {
        "type": "minecraft:campfire_cooking",
        "category": "food",
        "cookingtime": 600,
        "experience": 0.35,
        "ingredient": {"item": input_id},
        "result": {"count": 1, "id": output_id},
    }
    for filename, (input_id, output_id) in CAMPFIRE_ROUTE.items()
}

EXPECTED_RECIPE_FILES = {
    "primitive_meat_hook.json",
    *EXPECTED_CARCASS_RECIPES,
    *EXPECTED_CAMPFIRE_RECIPES,
}

FORBIDDEN_GENERIC_RECIPES = {
    "primitive_carcass_on_hook.json",
    "primitive_tanning_rack.json",
    "scrape_raw_hide.json",
    "tan_scraped_hide.json",
    "finish_treated_hide.json",
}


def _json(path: Path) -> Any:
    return json.loads(path.read_text(encoding="utf-8"))


def _toml(path: Path) -> Any:
    with path.open("rb") as stream:
        return tomllib.load(stream)


def _load(errors: list[str], path: Path, loader: Any) -> Any:
    try:
        return loader(path)
    except (OSError, json.JSONDecodeError, tomllib.TOMLDecodeError) as exc:
        errors.append(f"{path.as_posix()}: parse failed: {exc}")
        return {}


def _require(errors: list[str], condition: bool, message: str) -> None:
    if not condition:
        errors.append(message)


def _validate_pins(errors: list[str], pack: Path, lock: dict[str, Any]) -> dict[str, Any]:
    mods = {entry.get("slug"): entry for entry in lock.get("mods", [])}
    for slug, expected in EXPECTED_PINS.items():
        mod = mods.get(slug, {})
        for field, value in expected.items():
            _require(errors, mod.get(field) == value, f"{slug}: immutable {field} mismatch")
        _require(errors, mod.get("provider") == "modrinth", f"{slug}: provider must be Modrinth")
        _require(errors, mod.get("license") == "CC-BY-NC-SA-4.0", f"{slug}: license mismatch")
        _require(
            errors,
            mod.get("provider_environment") == {"client": "required", "server": "required"}
            and mod.get("pack_environment") == {"client": "required", "server": "required"},
            f"{slug}: client/server admission must be explicit",
        )
        evidence = mod.get("jar_metadata_evidence", {})
        _require(errors, evidence.get("sha512_verified") == expected["sha512"], f"{slug}: inspected JAR hash mismatch")
        _require(
            errors,
            evidence.get("runtime_status") == EXPECTED_RUNTIME_STATUS[slug],
            f"{slug}: dedicated-startup/live-acceptance boundary mismatch",
        )
        _require(errors, evidence.get("nested_jars") == [], f"{slug}: unexpected nested JAR evidence")

        metadata = _load(errors, pack / f"mods/{slug}.pw.toml", _toml)
        _require(errors, metadata.get("filename") == expected["filename"], f"{slug}: Packwiz filename mismatch")
        _require(errors, metadata.get("side") == "both", f"{slug}: Packwiz side must be both")
        _require(
            errors,
            metadata.get("download") == {
                "url": mod.get("url"),
                "hash-format": "sha512",
                "hash": expected["sha512"],
            },
            f"{slug}: Packwiz download pin mismatch",
        )
        _require(
            errors,
            metadata.get("update", {}).get("modrinth")
            == {"mod-id": expected["project_id"], "version": expected["version_id"]},
            f"{slug}: Packwiz update identity mismatch",
        )

    tannery = mods.get("butchercraft-tannery", {})
    evidence = tannery.get("jar_metadata_evidence", {})
    _require(errors, evidence.get("provider_version") == "1.0.3", "Tannery provider version mismatch is not recorded")
    _require(errors, evidence.get("embedded_mod_version") == "1.0.2", "Tannery embedded version mismatch is not recorded")
    _require(
        errors,
        evidence.get("declared_dependencies", {}).get("butchercraft")
        == {"type": "required", "version_range": "[2.6.4,)", "side": "BOTH"},
        "Tannery must retain its exact required Butchercraft dependency",
    )
    _require(
        errors,
        "runtime_acceptance" in str(evidence.get("version_mismatch_policy", "")),
        "Tannery embedded-version mismatch lacks a machine-readable acceptance gate",
    )
    excluded = {entry.get("slug") for entry in lock.get("excluded_runtime", [])}
    _require(errors, not (excluded & set(EXPECTED_PINS)), "admitted butchery mods remain in excluded_runtime")
    return mods


def _validate_recipe_surface(errors: list[str], pack: Path) -> None:
    recipe_root = pack / "kubejs/data/sbb/recipe"
    actual_files: set[str] = set()
    for path in recipe_root.glob("*.json"):
        try:
            source = path.read_text(encoding="utf-8")
        except OSError as exc:
            errors.append(f"{path.as_posix()}: read failed: {exc}")
            continue
        if (
            path.name in EXPECTED_RECIPE_FILES
            or path.name in FORBIDDEN_GENERIC_RECIPES
            or "butchercraft:" in source
            or "butchercrafttannery:" in source
            or "sbb_core:" in source
        ):
            actual_files.add(path.name)
    _require(
        errors,
        actual_files == EXPECTED_RECIPE_FILES,
        "provider-owned SBB recipe surface differs: "
        f"missing={sorted(EXPECTED_RECIPE_FILES - actual_files)}, "
        f"extra={sorted(actual_files - EXPECTED_RECIPE_FILES)}",
    )
    _require(
        errors,
        not (actual_files & FORBIDDEN_GENERIC_RECIPES),
        f"generic SBB carcass/tanning recipes remain: {sorted(actual_files & FORBIDDEN_GENERIC_RECIPES)}",
    )

    meat_hook = _load(errors, recipe_root / "primitive_meat_hook.json", _json)
    _require(
        errors,
        meat_hook == EXPECTED_MEAT_HOOK_RECIPE,
        "primitive_meat_hook.json must be the exact inventory-craftable two-stick-plus-twine recipe",
    )

    for filename, expected in EXPECTED_CARCASS_RECIPES.items():
        actual = _load(errors, recipe_root / filename, _json)
        _require(
            errors,
            actual == expected,
            f"{filename}: carcass route differs from the source-verified provider loot/model seam",
        )
        tools = actual.get("tools", []) if isinstance(actual, dict) else []
        loot_reference = tools[0].get("loot_table", "") if len(tools) == 1 else ""
        _require(
            errors,
            not str(loot_reference).startswith("butchercraft:"),
            f"{filename}: native high-yield Butchercraft loot table must not be referenced",
        )

    for filename, expected in EXPECTED_CAMPFIRE_RECIPES.items():
        actual = _load(errors, recipe_root / filename, _json)
        _require(
            errors,
            actual == expected,
            f"{filename}: selected campfire recipe differs from the exact provider item pair",
        )

    tannery_recipe_refs: list[str] = []
    for path in recipe_root.glob("*.json"):
        try:
            source = path.read_text(encoding="utf-8")
        except OSError as exc:
            errors.append(f"{path.as_posix()}: read failed: {exc}")
            continue
        if "butchercrafttannery:" in source:
            tannery_recipe_refs.append(path.name)
    _require(
        errors,
        not tannery_recipe_refs,
        f"Tannery is deferred but pack-authored Tannery recipes remain: {sorted(tannery_recipe_refs)}",
    )


def _validate_yield_tables(errors: list[str], pack: Path) -> None:
    loot_root = pack / "kubejs/data/sbb/loot_table/butchery"
    actual_files = {path.name for path in loot_root.glob("*.json")}
    _require(
        errors,
        actual_files == set(EXPECTED_YIELD_TABLES),
        "first-hour butchery yield-table surface differs: "
        f"missing={sorted(set(EXPECTED_YIELD_TABLES) - actual_files)}, "
        f"extra={sorted(actual_files - set(EXPECTED_YIELD_TABLES))}",
    )
    for filename, expected in EXPECTED_YIELD_TABLES.items():
        actual = _load(errors, loot_root / filename, _json)
        _require(
            errors,
            actual == expected,
            f"{filename}: first-hour cut/byproduct yield differs from the exact bounded count",
        )


def _validate_no_deleted_sbb_ids(errors: list[str], kubejs_root: Path) -> None:
    offenders: list[str] = []
    for path in kubejs_root.rglob("*"):
        if not path.is_file() or path.suffix.lower() not in {".json", ".js", ".snbt", ".toml"}:
            continue
        try:
            if "sbb_core:" in path.read_text(encoding="utf-8"):
                offenders.append(path.relative_to(kubejs_root).as_posix())
        except (OSError, UnicodeDecodeError) as exc:
            errors.append(f"{path.as_posix()}: scan failed: {exc}")
    _require(
        errors,
        not offenders,
        f"deleted SBB item/block IDs remain in KubeJS data: {sorted(offenders)}",
    )


def validate_butchery_integration(repo: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    pack = repo / "pack"
    lock = _load(errors, pack / "runtime-mods.lock.json", _json)
    mods = _validate_pins(errors, pack, lock)

    knife_tag = _load(errors, pack / "kubejs/data/c/tags/item/tools/knife.json", _json)
    _require(
        errors,
        knife_tag == EXPECTED_KNIFE_TAG,
        "c:tools/knife must admit only the canonical Primitive Start flint knife",
    )
    scrape_tag = _load(
        errors,
        pack / "kubejs/data/butchercrafttannery/tags/item/scraping_tools.json",
        _json,
    )
    _require(
        errors,
        scrape_tag == {"replace": True, "values": ["#c:tools/knife"]},
        "deferred Tannery scraping tag must remain narrowly bound to c:tools/knife",
    )

    _validate_recipe_surface(errors, pack)
    _validate_yield_tables(errors, pack)
    _validate_no_deleted_sbb_ids(errors, pack / "kubejs")

    gate_path = pack / "kubejs/server_scripts/sbb_butchery_tannery_gates.js"
    try:
        gate = gate_path.read_text(encoding="utf-8")
    except OSError as exc:
        errors.append(f"{gate_path.as_posix()}: read failed: {exc}")
        gate = ""
    for namespace in ("butchercraft", "butchercrafttannery"):
        marker = f"event.remove({{ mod: '{namespace}' }});"
        _require(errors, gate.count(marker) == 1, f"upstream {namespace} recipes are not removed exactly once")
    _require(
        errors,
        "event.shaped" not in gate and "event.shapeless" not in gate and "event.custom" not in gate,
        "butchery removal script must not also author recipes",
    )
    _require(errors, "sbb_core:" not in gate, "butchery removal script references a deleted SBB ID")

    tannery = mods.get("butchercraft-tannery", {})
    _require(
        errors,
        tannery.get("dependencies") == ["MT2Xm0ih"],
        "Tannery dependency on the pinned Butchercraft project is not retained",
    )

    summary = {
        "admitted_mods": len(EXPECTED_PINS),
        "authored_recipes": len(EXPECTED_RECIPE_FILES),
        "carcass_recipes": len(EXPECTED_CARCASS_RECIPES),
        "campfire_recipes": len(EXPECTED_CAMPFIRE_RECIPES),
        "yield_tables": len(EXPECTED_YIELD_TABLES),
        "tannery_status": "dependency_retained_recipes_disabled_separate_admission_required",
        "runtime_status": "dedicated_startup_passed_live_acceptance_pending",
        "status": "PASS" if not errors else "FAIL",
    }
    return errors, summary


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--report", type=Path)
    args = parser.parse_args(argv)
    errors, summary = validate_butchery_integration(args.repo.resolve())
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(
            json.dumps({**summary, "errors": errors}, indent=2, sort_keys=True) + "\n",
            encoding="utf-8",
        )
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        "Validated v0.0.4 provider-owned Butchercraft seam: "
        f"{summary['carcass_recipes']} carcass routes, "
        f"{summary['campfire_recipes']} campfire recipes, "
        f"{summary['yield_tables']} bounded yield tables, "
        "Tannery=DEPENDENCY-RETAINED/RECIPES-DISABLED/SEPARATE-ADMISSION, "
        "dedicated-startup=PASS"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
