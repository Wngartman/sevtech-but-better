#!/usr/bin/env python3
"""Static and optionally online validation for the pinned SBB Packwiz project."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import tomllib
import urllib.request
from pathlib import Path
from typing import Any

from validate_butchery_integration import validate_butchery_integration
from validate_kubejs_scripts import GRAMMAR_NAME, validate_paths as validate_kubejs_paths
from validate_stone_age import validate as validate_stone_age
from validate_this_rocks_worldgen import validate_this_rocks_worldgen


EXPECTED_TARGET = {"minecraft": "1.21.1", "loader": "neoforge", "loader_version": "21.1.249", "java": 21}
EXPECTED_PACK_VERSION = "0.0.4-prealpha"
EXPECTED_RUNTIME_PINS = {
    "emi": ("modrinth", "fRiHVvU7", "5sIPA1To"),
    "default-options": ("modrinth", "WEg59z5b", "1zt17WsC"),
    "balm": ("modrinth", "MBAkmtvl", "KgypwTqX"),
    "progressivestages": ("modrinth", "rY4mdP4Q", "KxB8xxEe"),
    "architectury-api": ("modrinth", "lhGA9TYQ", "1IiqEQGl"),
    "ftb-library": ("curseforge", "404465", "8569579"),
    "ftb-teams": ("curseforge", "404468", "8724782"),
    "ftb-quests": ("curseforge", "289412", "8730556"),
    "ferrite-core": ("modrinth", "uXXizFIs", "x7kQWVju"),
    "rhino": ("modrinth", "sk9knFPE", "cQ4POTah"),
    "kubejs": ("modrinth", "umyGl7zF", "F2nzeC19"),
    "lootjs": ("modrinth", "fJFETWDN", "5AZDyUSn"),
    "jade": ("modrinth", "nvQzSEkH", "eYz2YBGT"),
    "patchouli": ("modrinth", "nU0bVIaL", "BIogJv2D"),
    "primitivestart": ("modrinth", "QjLiFqvQ", "o84WrqT4"),
    "simple-knapping": ("modrinth", "1BQI094J", "LYGihTdT"),
    "this-rocks-forge": ("modrinth", "nsHXyrFh", "9WI0UM3H"),
    "treechop": ("modrinth", "gHoB7SHO", "iLXWmfax"),
    "build-your-campfire": ("curseforge", "996598", "8212790"),
    "friendly-or-not": ("curseforge", "1522011", "8482590"),
    "thief": ("modrinth", "dGtSkt4t", "Zhr0tVOO"),
    "butchercraft": ("modrinth", "MT2Xm0ih", "zv719GLo"),
    "butchercraft-tannery": ("modrinth", "pJIcKIfo", "gvBK4DPJ"),
    "modernfix": ("modrinth", "nmDcB62a", "VsJnrw8k"),
}
EXPECTED_RUNTIME_SLUGS = set(EXPECTED_RUNTIME_PINS)
EXPECTED_CURSEFORGE_METADATA_FILES = {
    "build-your-campfire": (
        "2.2.0+1.21.1-neoforge",
        "better_campfires-2.2.0+1.21.1-neoforge.jar",
        35118,
        "0f9cf8c24345586d9ee16ccd676749ad23db183b",
        "eafca2753ead2854115ff746f76ab69b098b6cab85ae36c4b22194657bbb1843fff2966d4a4be6191aeb4f708e2ed0f52249d1441a2693c3bbbfb34a4287005f",
    ),
    "friendly-or-not": (
        "1.0.4",
        "friendlyornot_1.0.4_mc1.21.1_neoforge.jar",
        10922,
        "62415fd097c84e74411aee9efa8e5d33ed793cc8",
        "f092ab5ea275e320c1c96d473b4b0b53ae6ea180c9b9f47bace75f736976efa3b140c2589eb63d2c1aa09c5ef422b2c64f41331be78403f5274ac0ef0ecda265",
    ),
}
EXPECTED_CURSEFORGE_ARTIFACT_URLS = {
    "build-your-campfire": "https://mediafilez.forgecdn.net/files/8212/790/better_campfires-2.2.0%2B1.21.1-neoforge.jar",
    "friendly-or-not": "https://mediafilez.forgecdn.net/files/8482/590/friendlyornot_1.0.4_mc1.21.1_neoforge.jar",
}
EXPECTED_PROGRESSION_CONTRACT = {
    "civilization_authority": "sbb_core",
    "access_token_store": "progressivestages",
    "quest_ui": "ftb_quests",
    "team_identity": "ftb_teams",
    "runtime_status": "static_integration_only_owner_client_and_multiplayer_acceptance_required",
}
NAMED_STRUCTURE_MARKERS = {
    "minecraft:chests/shipwreck_map", "minecraft:chests/shipwreck_supply",
    "minecraft:chests/shipwreck_treasure", "minecraft:chests/ruined_portal",
    "minecraft:chests/buried_treasure", "minecraft:chests/simple_dungeon",
    "minecraft:chests/abandoned_mineshaft", "trial_chambers",
    "LootType.ARCHAEOLOGY", "LootType.FISHING",
    "minecraft:chests/village/village_armorer", "minecraft:chests/village/village_butcher",
    "minecraft:chests/village/village_cartographer", "minecraft:chests/village/village_desert_house",
    "minecraft:chests/village/village_fisher", "minecraft:chests/village/village_fletcher",
    "minecraft:chests/village/village_mason", "minecraft:chests/village/village_plains_house",
    "minecraft:chests/village/village_savanna_house", "minecraft:chests/village/village_shepherd",
    "minecraft:chests/village/village_snowy_house", "minecraft:chests/village/village_tannery",
    "minecraft:chests/village/village_taiga_house", "minecraft:chests/village/village_temple",
    "minecraft:chests/village/village_toolsmith", "minecraft:chests/village/village_weaponsmith",
}
BLOCKED_RECIPE_IDS = {
    "minecraft:oak_planks", "minecraft:crafting_table", "minecraft:campfire",
    "minecraft:furnace", "minecraft:charcoal", "minecraft:white_bed",
    "minecraft:shield", "minecraft:bucket", "minecraft:iron_ingot_from_smelting_raw_iron",
    "minecraft:cooked_cod", "minecraft:cooked_cod_from_smoking",
    "minecraft:cooked_salmon", "minecraft:cooked_salmon_from_smoking",
    "minecraft:cooked_beef", "minecraft:cooked_beef_from_smoking",
    "minecraft:cooked_porkchop", "minecraft:cooked_porkchop_from_smoking",
}
AUTHORED_RECIPE_IDS = {
    "sbb:primitive_flint_knife", "sbb:primitive_flint_hatchet",
}
ALLOWED_EXACT_OUTPUT_REMOVALS = {
    "event.remove({ output: 'primitivestart:flint_knife' });",
    "event.remove({ output: 'primitivestart:flint_hatchet' });",
}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def load_json(path: Path) -> Any:
    return json.loads(path.read_text(encoding="utf-8"))


def load_toml(path: Path) -> Any:
    with path.open("rb") as stream:
        return tomllib.load(stream)


def flatten_toml_scalars(value: dict[str, Any], prefix: str = "") -> dict[str, Any]:
    flattened: dict[str, Any] = {}
    for key, child in value.items():
        path = f"{prefix}.{key}" if prefix else key
        if isinstance(child, dict):
            flattened.update(flatten_toml_scalars(child, path))
        else:
            flattened[path] = child
    return flattened


def expected_side(environment: dict[str, str]) -> str:
    client = environment["client"] != "unsupported"
    server = environment["server"] != "unsupported"
    if client and server:
        return "both"
    if client:
        return "client"
    if server:
        return "server"
    raise ValueError("a runtime file cannot be unsupported on both client and server")


def expected_download_metadata(mod: dict[str, Any]) -> dict[str, str]:
    """Return the exact Packwiz download table required by one lock entry."""
    provider = mod.get("provider", "modrinth")
    download_mode = mod.get("download_mode")
    if download_mode is not None:
        if provider != "curseforge" or download_mode != "metadata:curseforge":
            raise ValueError(f"unsupported provider download mode {provider!r}/{download_mode!r}")
        if mod.get("download_hash_format") != "sha1" or not mod.get("sha1"):
            raise ValueError("CurseForge metadata mode requires the exact SHA-1 lock hash")
        expected_artifact_url = EXPECTED_CURSEFORGE_ARTIFACT_URLS.get(str(mod.get("slug", "")))
        if mod.get("url") != expected_artifact_url:
            raise ValueError("CurseForge metadata mode requires the exact canonical artifact URL in the runtime lock")
        return {
            "hash-format": "sha1",
            "hash": mod["sha1"],
            "mode": "metadata:curseforge",
        }
    if not mod.get("url") or not mod.get("sha512"):
        raise ValueError("direct provider download requires an exact URL and SHA-512 hash")
    return {
        "url": mod["url"],
        "hash-format": "sha512",
        "hash": mod["sha512"],
    }


def _request_json(url: str) -> Any:
    request = urllib.request.Request(url, headers={"User-Agent": "sbb-pack-validator/0.0.4"})
    with urllib.request.urlopen(request, timeout=12) as response:
        return json.load(response)


def validate_pack(repo: Path, *, online: bool = False) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    pack = repo / "pack"
    core = repo / "core" / "sbb_core"
    lock = load_json(pack / "runtime-mods.lock.json")
    pack_toml = load_toml(pack / "pack.toml")
    index = load_toml(pack / "index.toml")

    target = lock.get("target", {})
    if target != EXPECTED_TARGET:
        errors.append(f"runtime target mismatch: {target!r}")
    if pack_toml.get("versions") != {"minecraft": "1.21.1", "neoforge": "21.1.249"}:
        errors.append(f"pack.toml target mismatch: {pack_toml.get('versions')!r}")
    if pack_toml.get("version") != EXPECTED_PACK_VERSION:
        errors.append(f"pack.toml version must be {EXPECTED_PACK_VERSION}")
    if lock.get("schema_version") != 2:
        errors.append("runtime lock schema_version must be 2")
    if lock.get("progression_contract") != EXPECTED_PROGRESSION_CONTRACT:
        errors.append(f"progression authority contract mismatch: {lock.get('progression_contract')!r}")

    lock_entries = lock.get("mods", [])
    lock_slugs = [str(mod.get("slug", "")) for mod in lock_entries]
    duplicate_slugs = sorted({slug for slug in lock_slugs if lock_slugs.count(slug) > 1})
    if duplicate_slugs:
        errors.append(f"runtime lock contains duplicate slugs: {duplicate_slugs}")
    lock_mods = {mod["slug"]: mod for mod in lock_entries if mod.get("slug")}
    metadata_paths = sorted((pack / "mods").glob("*.pw.toml"))
    if set(lock_mods) != EXPECTED_RUNTIME_SLUGS:
        errors.append(
            f"runtime set mismatch: missing={sorted(EXPECTED_RUNTIME_SLUGS-set(lock_mods))}, "
            f"extra={sorted(set(lock_mods)-EXPECTED_RUNTIME_SLUGS)}"
        )
    for slug, expected_pin in EXPECTED_RUNTIME_PINS.items():
        mod = lock_mods.get(slug)
        if mod is None:
            continue
        actual_pin = (
            mod.get("provider", "modrinth"),
            str(mod.get("project_id", "")),
            str(mod.get("version_id", "")),
        )
        if actual_pin != expected_pin:
            errors.append(f"{slug}: exact provider pin mismatch ({actual_pin!r} != {expected_pin!r})")
    for slug, expected_file in EXPECTED_CURSEFORGE_METADATA_FILES.items():
        mod = lock_mods.get(slug)
        if mod is None:
            continue
        actual_file = (
            str(mod.get("version", "")),
            str(mod.get("filename", "")),
            mod.get("size"),
            str(mod.get("sha1", "")),
            str(mod.get("sha512", "")),
        )
        if actual_file != expected_file:
            errors.append(f"{slug}: exact CurseForge file metadata mismatch")
        if mod.get("url") != EXPECTED_CURSEFORGE_ARTIFACT_URLS[slug]:
            errors.append(f"{slug}: exact canonical CurseForge artifact URL mismatch")
    if len(metadata_paths) != len(EXPECTED_RUNTIME_SLUGS):
        errors.append(
            f"expected {len(EXPECTED_RUNTIME_SLUGS)} pinned metadata entries, got {len(metadata_paths)}"
        )

    identity_to_mod: dict[tuple[str, str, str], dict[str, Any]] = {}
    for mod in lock_mods.values():
        provider = mod.get("provider", "modrinth")
        if provider not in {"modrinth", "curseforge"}:
            errors.append(f"{mod['slug']}: unsupported provider {provider!r}")
            continue
        identity = (provider, str(mod.get("project_id", "")), str(mod.get("version_id", "")))
        if identity in identity_to_mod:
            errors.append(f"runtime lock contains duplicate provider identity: {identity!r}")
            continue
        identity_to_mod[identity] = mod

    seen_slugs: set[str] = set()
    for path in metadata_paths:
        metadata = load_toml(path)
        update_root = metadata.get("update", {})
        update_providers = set(update_root)
        if update_providers == {"modrinth"}:
            provider = "modrinth"
            update = update_root[provider]
            identity = (provider, str(update.get("mod-id", "")), str(update.get("version", "")))
        elif update_providers == {"curseforge"}:
            provider = "curseforge"
            update = update_root[provider]
            identity = (provider, str(update.get("project-id", "")), str(update.get("file-id", "")))
        else:
            errors.append(f"{path.name}: expected exactly one supported update provider, got {sorted(update_providers)}")
            continue
        mod = identity_to_mod.get(identity)
        if mod is None:
            errors.append(f"{path.name}: provider identity {identity!r} is absent from the runtime lock")
            continue
        if mod["slug"] in seen_slugs:
            errors.append(f"{path.name}: duplicate Packwiz metadata for runtime slug {mod['slug']!r}")
            continue
        seen_slugs.add(mod["slug"])
        if path.name != f"{mod['slug']}.pw.toml":
            errors.append(f"{path.name}: expected metadata filename {mod['slug']}.pw.toml")
        comparisons = {
            "filename": mod["filename"],
            "side": expected_side(mod["pack_environment"]),
        }
        for field, expected in comparisons.items():
            if metadata.get(field) != expected:
                errors.append(f"{path.name}: {field} mismatch ({metadata.get(field)!r} != {expected!r})")
        download = metadata.get("download", {})
        try:
            expected_download = expected_download_metadata(mod)
        except ValueError as exc:
            errors.append(f"{path.name}: invalid runtime-lock download contract: {exc}")
        else:
            if download != expected_download:
                errors.append(f"{path.name}: Packwiz download table differs from the exact runtime lock")
    if seen_slugs != set(lock_mods):
        errors.append(f"Packwiz metadata coverage mismatch: missing={sorted(set(lock_mods)-seen_slugs)}")

    available_projects = {mod["project_id"] for mod in lock_mods.values()}
    for mod in lock_mods.values():
        missing = set(mod.get("dependencies", [])) - available_projects
        if missing:
            errors.append(f"{mod['slug']}: unresolved required projects {sorted(missing)}")
        redistribution = mod.get("redistribution", "")
        if "not bundled" not in redistribution and not ("not committed" in redistribution and "bundled" in redistribution):
            errors.append(f"{mod['slug']}: redistribution boundary is not explicit")
    if "create" in lock_mods or any("create" in path.name.lower() for path in metadata_paths):
        errors.append("Create must remain absent until concealment is proven")
    lootjs = lock_mods.get("lootjs", {})
    if lootjs.get("provider_environment") != {"client": "unsupported", "server": "required"}:
        errors.append("LootJS provider environment evidence changed unexpectedly")
    if lootjs.get("pack_environment") != {"client": "required", "server": "required"}:
        errors.append("LootJS must be installed on both sides for integrated-server loot gates")
    default_options = lock_mods.get("default-options", {})
    balm = lock_mods.get("balm", {})
    if default_options.get("dependencies") != ["MBAkmtvl"] or balm.get("project_id") != "MBAkmtvl":
        errors.append("Default Options must retain its exact Balm dependency")
    if default_options.get("pack_environment") != {"client": "required", "server": "unsupported"}:
        errors.append("Default Options must remain client-only")
    key_defaults_path = pack / "config/defaultoptions/keybindings.txt"
    try:
        key_defaults = {
            line.strip()
            for line in key_defaults_path.read_text(encoding="utf-8").splitlines()
            if line.strip()
        }
    except OSError as exc:
        errors.append(f"Default Options keybindings could not be read: {exc}")
        key_defaults = set()
    expected_key_defaults = {
        "key_key.jump:key.keyboard.space:",
        "key_key.ftbquests.gui.recenter:key.keyboard.unknown:",
        "key_key.ftbquests.quests:key.keyboard.right.bracket:",
        "key_key.jade.show_details:key.keyboard.keypad.3:",
        "key_key.ftbquests.gui.next_chapter:key.keyboard.unknown:",
        "key_key.ftbquests.gui.prev_chapter:key.keyboard.unknown:",
        "key_key.ftbquests.gui.search:key.keyboard.unknown:",
        "key_key.ftbquests.gui.player_prefs:key.keyboard.unknown:",
        "key_key.ftbquests.gui_editor.select_all:key.keyboard.unknown:",
        "key_key.ftbquests.gui_editor.select_none:key.keyboard.unknown:",
        "key_key.ftbquests.gui_editor.copy:key.keyboard.unknown:",
        "key_key.ftbquests.gui_editor.reload_theme:key.keyboard.unknown:",
        "key_key.ftbquests.gui_editor.reward_tables:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.edit_title:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.edit_subtitle:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.edit_desc:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.add_page_break:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.add_line:key.keyboard.unknown:",
        "key_key.ftbquests.gui_quest_panel.edit_quest_props:key.keyboard.unknown:",
    }
    if key_defaults != expected_key_defaults:
        errors.append(
            "clean-instance key defaults must preserve core actions while moving Jade details and unbinding conflicting FTB GUI/editor shortcuts"
        )
    evidence = lootjs.get("jar_metadata_evidence", {})
    if evidence.get("sha512_verified") != lootjs.get("sha512") or set(evidence.get("declared_dependency_sides", {}).values()) != {"BOTH"}:
        errors.append("LootJS both-side override lacks matching JAR metadata evidence")
    if evidence.get("runtime_status") != "static_metadata_only_owner_client_test_required":
        errors.append("LootJS override must remain an explicit owner client acceptance gate")
    excluded = {entry["slug"]: entry["status"] for entry in lock.get("excluded_runtime", [])}
    if excluded.get("create") != "watchlisted":
        errors.append("Create must be explicitly watchlisted")
    expected_exclusions = {
        "better-advancements": "removed",
        "ftb-xmod-compat": "omitted_optional",
        "treeliable": "rejected",
        "no-tree-punching-remastered": "rejected",
    }
    for slug, status in expected_exclusions.items():
        if excluded.get(slug) != status:
            errors.append(f"{slug}: expected excluded-runtime status {status!r}")
        if slug in lock_mods:
            errors.append(f"{slug}: excluded component must not be in the runtime lock")
    if "treechop" in excluded:
        errors.append("treechop: admitted felling provider must not remain in excluded_runtime")

    for slug in ("ftb-library", "ftb-teams", "ftb-quests"):
        mod = lock_mods.get(slug, {})
        jar_evidence = mod.get("jar_metadata_evidence", {})
        if mod.get("provider") != "curseforge":
            errors.append(f"{slug}: provider must be curseforge")
        if not str(mod.get("url", "")).startswith("https://maven.ftb.dev/releases/"):
            errors.append(f"{slug}: download must use the official FTB Maven")
        if jar_evidence.get("sha512_verified") != mod.get("sha512"):
            errors.append(f"{slug}: independently inspected JAR hash does not match the lock")
        if jar_evidence.get("nested_jars") != []:
            errors.append(f"{slug}: unexpected nested JAR evidence")
        if jar_evidence.get("runtime_status") != "static_metadata_only_owner_client_and_server_test_required":
            errors.append(f"{slug}: runtime evidence boundary is not explicit")

    ps_config = load_toml(pack / "config/progressivestages/progressivestages.toml")
    ps_scalars = flatten_toml_scalars(ps_config)
    if len(ps_scalars) != 150:
        errors.append(f"ProgressiveStages 3.0.3 config must pin all 150 settings, got {len(ps_scalars)}")
    if set(ps_config) != {"general", "client", "enforcement", "emi", "team", "performance", "messages", "integration"}:
        errors.append("ProgressiveStages 3.0.3 config section coverage differs from the exact-version template")
    if ps_config.get("general", {}).get("team_mode") != "ftb_teams":
        errors.append("ProgressiveStages must use FTB Teams for shared access-token identity")
    if ps_config.get("integration", {}).get("ftbteams", {}).get("enabled") is not True:
        errors.append("ProgressiveStages FTB Teams integration must be enabled")
    quests_config = ps_config.get("integration", {}).get("ftbquests", {})
    if quests_config.get("enabled") is not True or quests_config.get("team_mode") is not False:
        errors.append("FTB Quests must read ProgressiveStages access tokens without becoming a second team-stage store")
    emi_config = ps_config.get("emi", {})
    if emi_config.get("enabled") is not True or emi_config.get("show_locked_recipes") is not False:
        errors.append("ProgressiveStages EMI integration must fully hide locked recipe entries")
    if any(emi_config.get(key) is not False for key in ("show_lock_icon", "show_highlight", "show_tooltip", "show_stage_description_on_tooltip")):
        errors.append("ProgressiveStages EMI must not leak lock overlays, tooltips, or stage descriptions")
    if ps_config.get("client", {}).get("show_inventory_button") is not False:
        errors.append("ProgressiveStages inventory button must be hidden in favor of FTB Quests")
    enforcement_config = ps_config.get("enforcement", {})
    if enforcement_config.get("allow_creative_bypass") is not True:
        errors.append("explicit creative bypass is required for isolated development worlds")
    if enforcement_config.get("show_creative_bypass_popup") is not False:
        errors.append("the internal ProgressiveStages creative-bypass popup must remain suppressed")
    if ps_config.get("performance", {}).get("enable_lock_cache") is not True or ps_config.get("performance", {}).get("lock_cache_size") != 1024:
        errors.append("ProgressiveStages exact-version lock-cache defaults changed")
    messages = ps_config.get("messages", {})
    for key in ("item_locked", "type_locked", "tooltip_stage_required"):
        if "{stage}" in str(messages.get(key, "")):
            errors.append(f"ProgressiveStages player-facing message leaks an internal stage name: {key}")

    expected_pack_index = {
        "file": "index.toml",
        "hash-format": "sha256",
        "hash": sha256(pack / "index.toml"),
    }
    if pack_toml.get("index") != expected_pack_index:
        errors.append(f"pack.toml index metadata is stale or malformed: {pack_toml.get('index')!r}")
    if index.get("hash-format") != "sha256":
        errors.append("Packwiz index must use SHA-256")

    index_entries = index.get("files", [])
    index_paths = [str(entry.get("file", "")) for entry in index_entries]
    duplicate_index_paths = sorted({path for path in index_paths if index_paths.count(path) > 1})
    if duplicate_index_paths:
        errors.append(f"Packwiz index contains duplicate paths: {duplicate_index_paths}")
    indexed_entries = {entry["file"]: entry for entry in index_entries if entry.get("file")}
    indexed = {relative: entry.get("hash", "") for relative, entry in indexed_entries.items()}
    for relative, expected_hash in indexed.items():
        path = pack / Path(relative)
        if not path.is_file():
            errors.append(f"index references missing file: {relative}")
        elif sha256(path) != expected_hash:
            errors.append(f"stale Packwiz index hash: {relative}")
        if relative.startswith("overrides/"):
            errors.append(f"Packwiz source contains a double-overrides path: {relative}")
        is_metafile = relative.startswith("mods/") and relative.endswith(".pw.toml")
        if is_metafile and indexed_entries[relative].get("metafile") is not True:
            errors.append(f"Packwiz dependency metadata is not marked as a metafile: {relative}")
        if not is_metafile and indexed_entries[relative].get("metafile") is True:
            errors.append(f"Packwiz non-dependency source is incorrectly marked as a metafile: {relative}")
    expected_index_files = {
        path.relative_to(pack).as_posix()
        for source_root in (pack / "mods", pack / "config", pack / "kubejs")
        for path in source_root.rglob("*")
        if path.is_file()
    }
    if set(indexed) != expected_index_files:
        errors.append(
            f"Packwiz index coverage mismatch: missing={sorted(expected_index_files-set(indexed))}, "
            f"extra={sorted(set(indexed)-expected_index_files)}"
        )
    forbidden_binaries = [path for path in pack.rglob("*") if path.is_file() and path.suffix.lower() in {".jar", ".exe", ".zip"}]
    if forbidden_binaries:
        errors.append(f"pack source contains bundled binaries: {[p.relative_to(repo).as_posix() for p in forbidden_binaries]}")

    kubejs_diagnostics, kubejs_script_count = validate_kubejs_paths([pack / "kubejs"], display_root=repo)
    if kubejs_script_count == 0:
        errors.append("pack contains no KubeJS/LootJS scripts to validate")
    errors.extend(f"KubeJS {GRAMMAR_NAME}: {diagnostic.render()}" for diagnostic in kubejs_diagnostics)

    opening_script = (pack / "kubejs/server_scripts/sbb_opening_recipe_gates.js").read_text(encoding="utf-8")
    missing_blocked = sorted(recipe for recipe in BLOCKED_RECIPE_IDS if recipe not in opening_script)
    missing_authored = sorted(recipe for recipe in AUTHORED_RECIPE_IDS if recipe not in opening_script)
    if missing_blocked:
        errors.append(f"opening adapter misses blocked recipe IDs: {missing_blocked}")
    if missing_authored:
        errors.append(f"opening adapter misses authored provider-assembly recipe IDs: {missing_authored}")
    output_removals = {
        line.strip()
        for line in opening_script.splitlines()
        if "event.remove({ output" in line
    }
    if output_removals != ALLOWED_EXACT_OUTPUT_REMOVALS or "event.remove({ mod" in opening_script:
        errors.append(f"opening adapter output removals are not the exact provider recipe bypass set: {sorted(output_removals)}")
    if "sbb_core:protected_campfire" in opening_script:
        errors.append("pack must not remove or duplicate the canonical protected-campfire recipe")

    viewer_script = (pack / "kubejs/server_scripts/sbb_recipe_viewer_gates.js").read_text(encoding="utf-8")
    for recipe in AUTHORED_RECIPE_IDS:
        if recipe in viewer_script:
            errors.append(f"recipe viewer adapter permanently hides stage-varying recipe {recipe}")

    structure_script = (pack / "kubejs/server_scripts/sbb_structure_loot_gates.js").read_text(encoding="utf-8")
    for marker in NAMED_STRUCTURE_MARKERS:
        if marker not in structure_script:
            errors.append(f"structure loot adapter missing {marker}")
    if ".clear(" in structure_script or "Ingredient.all" in structure_script or "removeLoot(Ingredient.all" in structure_script:
        errors.append("structure loot adapter clears an entire loot pool")
    for removed_output in (
        "sbb_core:loose_stone",
        "sbb_core:wood_billet",
        "sbb_core:plant_fiber",
        "sbb_core:wild_roots",
    ):
        if removed_output in structure_script:
            errors.append(f"structure loot adapter still references deleted provider-replaced output {removed_output}")
    for ready_food in ("minecraft:bread", "minecraft:baked_potato", "minecraft:cooked_chicken", "minecraft:cooked_cod"):
        if ready_food not in structure_script:
            errors.append(f"village/structure adapter misses ready-food shortcut {ready_food}")

    legacy_hearth = core / "src/main/resources/data/sbb_core/recipe/protected_campfire.json"
    if legacy_hearth.exists():
        errors.append("deleted SBB protected-campfire recipe remains after Build Your Campfire admission")

    entries_root = pack / "kubejs/assets/sbb/patchouli_books/field_journal/en_us/entries"
    if any(entries_root.glob("*.json")):
        errors.append("legacy SBB field-journal entries remain after the first-hour provider migration")
    book_path = pack / "kubejs/data/sbb/patchouli_books/field_journal/book.json"
    if book_path.exists():
        book_definition = load_json(book_path)
        if str(book_definition.get("custom_book_item", "")).startswith("sbb_core:"):
            errors.append("legacy Patchouli book still targets a deleted SBB item")
    legacy_advancements = core / "src/main/resources/data/sbb_core/advancement"
    for advancement_path in sorted(legacy_advancements.glob("*.json")):
        errors.append(f"{advancement_path.name}: legacy root milestone advancement remains beside the generated Stone Age evidence tree")

    progression_manifest = load_json(core / "src/main/resources/data/sbb_core/progression/vertical_slice.json")
    retired_manifest_ids = {"sbb_core:pit_kiln", "sbb_core:fish_trap"}
    classified_ids = {str(resource.get("id", "")) for resource in progression_manifest.get("resources", [])}
    for retired_id in sorted(retired_manifest_ids & classified_ids):
        errors.append(f"progression manifest still classifies deleted primitive resource {retired_id}")

    butchery_errors, butchery_summary = validate_butchery_integration(repo)
    errors.extend(f"Butchercraft/Tannery: {error}" for error in butchery_errors)

    this_rocks_errors, this_rocks_summary = validate_this_rocks_worldgen(repo)
    errors.extend(f"This Rocks worldgen: {error}" for error in this_rocks_errors)

    if online:
        for mod in lock_mods.values():
            try:
                version = _request_json(mod["version_api"])
            except Exception as exc:  # network failures are validation failures in online mode
                errors.append(f"{mod['slug']}: provider lookup failed: {exc}")
                continue
            provider = mod.get("provider", "modrinth")
            if provider == "modrinth":
                if version.get("id") != mod["version_id"] or version.get("version_number") != mod["version"]:
                    errors.append(f"{mod['slug']}: provider identity/version drift")
                if "1.21.1" not in version.get("game_versions", []) or "neoforge" not in version.get("loaders", []):
                    errors.append(f"{mod['slug']}: provider no longer declares 1.21.1 NeoForge")
                file_matches = [entry for entry in version.get("files", []) if entry.get("filename") == mod["filename"]]
                if len(file_matches) != 1:
                    errors.append(f"{mod['slug']}: pinned filename missing from provider response")
                    continue
                provider_file = file_matches[0]
                if provider_file.get("hashes", {}).get("sha512") != mod["sha512"] or provider_file.get("size") != mod["size"]:
                    errors.append(f"{mod['slug']}: provider hash/size drift")
            elif provider == "curseforge":
                provider_file = version.get("data", version)
                provider_project_id = provider_file.get("projectId", provider_file.get("modId"))
                if str(provider_file.get("id")) != mod["version_id"] or str(provider_project_id) != mod["project_id"]:
                    errors.append(f"{mod['slug']}: CurseForge project/file identity drift")
                if provider_file.get("fileName") != mod["filename"] or provider_file.get("fileLength") != mod["size"]:
                    errors.append(f"{mod['slug']}: CurseForge filename/size drift")
                game_versions = provider_file.get("gameVersions", [])
                if "1.21.1" not in game_versions or "NeoForge" not in game_versions:
                    errors.append(f"{mod['slug']}: CurseForge no longer declares 1.21.1 NeoForge")
        try:
            metadata = urllib.request.urlopen(lock["loader_installer"]["metadata"], timeout=12).read().decode("utf-8")
            if "<version>21.1.249</version>" not in metadata:
                errors.append("NeoForge Maven metadata no longer contains 21.1.249")
        except Exception as exc:
            errors.append(f"NeoForge metadata lookup failed: {exc}")

    stone_errors, stone_summary = validate_stone_age(repo)
    errors.extend(f"Stone Age: {error}" for error in stone_errors)

    summary = {
        "minecraft": "1.21.1",
        "neoforge": "21.1.249",
        "pack_version": EXPECTED_PACK_VERSION,
        "pinned_mod_files": len(lock_mods),
        "packwiz_index_files": len(indexed),
        "kubejs_grammar": GRAMMAR_NAME,
        "kubejs_script_files": kubejs_script_count,
        "butchery_authored_recipes": butchery_summary["authored_recipes"],
        "butchery_runtime_status": butchery_summary["runtime_status"],
        "this_rocks_configured_features": this_rocks_summary["configured_feature_overrides"],
        "this_rocks_runtime_status": this_rocks_summary["runtime_boundary"],
        "stone_age_required_route": stone_summary.get("ftb_required_route", 0),
        "stone_age_access_stages": stone_summary.get("access_stages", 0),
        "stone_age_runtime_status": stone_summary.get("runtime_boundary", "unknown"),
        "online": online,
        "status": "PASS" if not errors else "FAIL",
    }
    return errors, summary


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--online", action="store_true")
    parser.add_argument("--report", type=Path)
    args = parser.parse_args(argv)
    errors, summary = validate_pack(args.repo.resolve(), online=args.online)
    report = {**summary, "errors": errors}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        f"Validated Packwiz project: {summary['pinned_mod_files']} pinned provider files, "
        f"{summary['packwiz_index_files']} indexed source files, online={summary['online']} PASS"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
