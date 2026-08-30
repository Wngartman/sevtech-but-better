#!/usr/bin/env python3
"""Validate the fail-closed Butchercraft/Tannery Stone Age adapter.

This is a static admission check. It validates immutable provider metadata,
pack-owned configuration, exact recipe/loot codec shapes, and access locks; it
does not claim that either third-party mod has loaded successfully in Minecraft.
"""

from __future__ import annotations

import argparse
import json
import sys
import tomllib
from pathlib import Path
from typing import Any


STATIC_STATUS = (
    "static_metadata_and_codec_shape_validation_only_"
    "owner_client_server_and_multiplayer_acceptance_required"
)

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

EXPECTED_RECIPES: dict[str, dict[str, Any]] = {
    "primitive_meat_hook.json": {
        "type": "minecraft:crafting_shaped",
        "category": "equipment",
        "pattern": ["C C", " B ", " F "],
        "key": {
            "B": {"item": "sbb_core:wood_billet"},
            "C": {"item": "sbb_core:cordage"},
            "F": {"item": "sbb_core:sharp_flake"},
        },
        "result": {"id": "butchercraft:meat_hook_item", "count": 1},
    },
    "primitive_carcass_on_hook.json": {
        "type": "butchercraft:meat_hook",
        "carcass": {"item": "sbb_core:carcass"},
        "jei": [
            {"item": "sbb_core:raw_cut_meat"},
            {"item": "butchercrafttannery:raw_hide"},
        ],
        "tools": [
            {
                "uses": 4,
                "tool": {"tag": "c:tools/knife"},
                "count": 1,
                "damage": True,
                "loot_table": "sbb:butchery/primitive_carcass",
                "effects": [],
                "models": [],
            }
        ],
    },
    "primitive_tanning_rack.json": {
        "type": "minecraft:crafting_shaped",
        "category": "misc",
        "pattern": ["B B", "CCC", "B B"],
        "key": {
            "B": {"item": "sbb_core:wood_billet"},
            "C": {"item": "sbb_core:cordage"},
        },
        "result": {"id": "butchercrafttannery:tanning_rack", "count": 1},
    },
    "scrape_raw_hide.json": {
        "type": "butchercrafttannery:scraping",
        "input": {"item": "butchercrafttannery:raw_hide"},
        "tool": {"tag": "c:tools/knife"},
        "result": {"id": "butchercrafttannery:scraped_hide", "count": 1},
        "tool_damage": 1,
    },
    "tan_scraped_hide.json": {
        "type": "butchercrafttannery:tanning",
        "input": {"item": "butchercrafttannery:scraped_hide"},
        "result": {"id": "minecraft:leather", "count": 1},
        "time": 1200,
    },
    "finish_treated_hide.json": {
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": [
            {"item": "minecraft:leather"},
            {"item": "sbb_core:cordage"},
        ],
        "result": {"id": "sbb_core:treated_hide", "count": 1},
    },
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


def validate_butchery_integration(repo: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    pack = repo / "pack"
    lock = _load(errors, pack / "runtime-mods.lock.json", _json)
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
        _require(errors, evidence.get("runtime_status") == STATIC_STATUS, f"{slug}: static-only runtime boundary missing")
        _require(errors, evidence.get("nested_jars") == [], f"{slug}: unexpected nested JAR evidence")
        _require(errors, "all upstream recipes" in mod.get("integration_scope", ""), f"{slug}: narrow admission scope missing")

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

    tannery_evidence = mods.get("butchercraft-tannery", {}).get("jar_metadata_evidence", {})
    _require(errors, tannery_evidence.get("provider_version") == "1.0.3", "Tannery provider version mismatch is not recorded")
    _require(errors, tannery_evidence.get("embedded_mod_version") == "1.0.2", "Tannery embedded version mismatch is not recorded")
    _require(
        errors,
        "runtime_acceptance" in tannery_evidence.get("version_mismatch_policy", ""),
        "Tannery version mismatch lacks a machine-readable acceptance gate",
    )
    _require(
        errors,
        mods.get("butchercraft-tannery", {}).get("treated_hide_proof_policy")
        == (
            "raw_hide_to_scraped_hide_to_tanning_rack_to_minecraft_leather_then_cordage_finishing_recipe; "
            "minecraft_leather_has_no_origin_component_so_runtime_bypass_acceptance_is_required"
        ),
        "treated-hide leather provenance limitation is not machine-readable",
    )
    excluded = {entry.get("slug") for entry in lock.get("excluded_runtime", [])}
    _require(errors, not (excluded & set(EXPECTED_PINS)), "admitted butchery mods remain in excluded_runtime")

    config = _load(errors, pack / "config/butchercraft-common.toml", _toml)
    _require(
        errors,
        config == {
            "mobs": {"hoodChanceMultiplier": 0.0, "armyHoodChanceMultiplier": 0.0},
            "animals": {
                "breeding_mulitplier": 0.1,
                "age_multiplier": 4.0,
                "nutrition_multiplier": 0.3,
            },
            "gear": {"armyHoodChanceMultiplier": 1000},
        },
        "Butchercraft config must pin the exact 2.6.5 schema while changing only the two hostile hood/army chances to zero",
    )

    knife_tag = _load(errors, pack / "kubejs/data/c/tags/item/tools/knife.json", _json)
    _require(errors, knife_tag == {"replace": False, "values": ["sbb_core:hafted_knife"]}, "c:tools/knife admission is not exact")
    scrape_tag = _load(errors, pack / "kubejs/data/butchercrafttannery/tags/item/scraping_tools.json", _json)
    _require(errors, scrape_tag == {"replace": True, "values": ["#c:tools/knife"]}, "Tannery scraping tools are not narrowed to c:tools/knife")

    recipe_root = pack / "kubejs/data/sbb/recipe"
    for name, expected in EXPECTED_RECIPES.items():
        actual = _load(errors, recipe_root / name, _json)
        _require(errors, actual == expected, f"{name}: recipe differs from the source-verified codec shape")

    referenced_recipe_files = {
        path.name
        for path in (pack / "kubejs/data").rglob("*.json")
        if "recipe" in path.parts
        and any(
            marker in path.read_text(encoding="utf-8")
            for marker in ("butchercraft:", "butchercrafttannery:", '"sbb_core:treated_hide"')
        )
    }
    _require(
        errors,
        referenced_recipe_files == set(EXPECTED_RECIPES),
        f"pack-owned butchery recipe surface is not exact: {sorted(referenced_recipe_files)}",
    )
    treated_recipe = _load(errors, recipe_root / "finish_treated_hide.json", _json)
    treated_text = json.dumps(treated_recipe, sort_keys=True)
    _require(
        errors,
        "butchercrafttannery:raw_hide" not in treated_text
        and "butchercrafttannery:scraped_hide" not in treated_text,
        "treated hide must not have a raw-hide or scraped-hide shortcut",
    )

    loot = _load(errors, pack / "kubejs/data/sbb/loot_table/butchery/primitive_carcass.json", _json)
    expected_loot_outputs = [("sbb_core:raw_cut_meat", 3.0), ("butchercrafttannery:raw_hide", 1.0)]
    actual_loot_outputs: list[tuple[str, float]] = []
    for pool in loot.get("pools", []):
        entries = pool.get("entries", [])
        functions = pool.get("functions", [])
        if len(entries) == 1 and len(functions) == 1:
            actual_loot_outputs.append((entries[0].get("name"), functions[0].get("count")))
        _require(errors, pool.get("rolls") == 1.0 and pool.get("bonus_rolls") == 0.0, "primitive carcass loot must be deterministic")
    _require(errors, actual_loot_outputs == expected_loot_outputs, "primitive carcass loot output/count contract differs")
    _require(errors, loot.get("random_sequence") == "sbb:butchery/primitive_carcass", "primitive carcass loot random_sequence mismatch")

    gate_path = pack / "kubejs/server_scripts/sbb_butchery_tannery_gates.js"
    gate = gate_path.read_text(encoding="utf-8") if gate_path.is_file() else ""
    for namespace in ("butchercraft", "butchercrafttannery"):
        marker = f"event.remove({{ mod: '{namespace}' }});"
        _require(errors, gate.count(marker) == 1, f"upstream {namespace} recipes are not removed exactly once")
    _require(errors, "sbb_core:carcass" not in gate, "recipe removal script attempts to own or remove the SBB carcass")
    _require(errors, "event.shaped" not in gate and "event.custom" not in gate, "butchery removal script also authors recipes")

    opening_recipe_gate = (pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
    exact_proper_bed = """event.shaped('minecraft:white_bed', [
    'HHH',
    'CVC',
    'PPP'
  ], {
    H: 'sbb_core:treated_hide',
    C: 'sbb_core:cordage',
    V: 'sbb_core:fired_vessel',
    P: 'minecraft:oak_planks'
  }).id('sbb:settlement_proper_bed');"""
    _require(
        errors,
        opening_recipe_gate.count(exact_proper_bed) == 1,
        "settlement proper-bed recipe is not the exact authored 9-slot matrix",
    )
    _require(errors, "sbb_core:bedroll" not in opening_recipe_gate, "legacy bedroll proper-bed shortcut remains")

    controlled = _load(errors, pack / "config/progressivestages/stages/controlled_heat_future.toml", _toml)
    knife = _load(errors, pack / "config/progressivestages/stages/knife_knowledge.toml", _toml)
    pottery = _load(errors, pack / "config/progressivestages/stages/pottery_knowledge.toml", _toml)
    _require(errors, {"mod:butchercraft", "mod:butchercrafttannery"} <= set(controlled.get("items", {}).get("locked", [])), "broad butchery items lack future namespace locks")
    _require(errors, {"mod:butchercraft", "mod:butchercrafttannery"} <= set(controlled.get("blocks", {}).get("locked", [])), "broad butchery blocks lack future namespace locks")
    _require(errors, "id:butchercraft:meat_hook_item" in knife.get("items", {}).get("locked", []), "primitive meat hook is not knife-stage gated")
    _require(errors, "id:butchercraft:meat_hook" in knife.get("blocks", {}).get("locked", []), "primitive meat-hook block is not knife-stage gated")
    _require(errors, "id:butchercrafttannery:tanning_rack" in pottery.get("blocks", {}).get("locked", []), "tanning rack is not pottery-stage gated")
    _require(errors, "id:minecraft:leather" in pottery.get("items", {}).get("locked", []), "fully tanned leather is not pottery-stage gated")
    _require(errors, "id:sbb_core:treated_hide" in pottery.get("items", {}).get("locked", []), "treated-hide proof is not pottery-stage gated")
    _require(errors, "id:sbb_core:treated_hide" in pottery.get("recipes", {}).get("locked_items", []), "treated-hide finishing recipe is not pottery-stage gated")

    summary = {
        "admitted_mods": len(EXPECTED_PINS),
        "authored_recipes": len(EXPECTED_RECIPES),
        "primitive_loot_outputs": len(actual_loot_outputs),
        "runtime_status": "static_only",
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
        args.report.write_text(json.dumps({**summary, "errors": errors}, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        f"Validated narrow Butchercraft/Tannery adapter: {summary['admitted_mods']} exact pins, "
        f"{summary['authored_recipes']} source-verified recipes, runtime=STATIC-ONLY PASS"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
