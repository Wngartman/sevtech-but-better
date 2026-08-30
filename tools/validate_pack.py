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


EXPECTED_TARGET = {"minecraft": "1.21.1", "loader": "neoforge", "loader_version": "21.1.249", "java": 21}
EXPECTED_PACK_VERSION = "0.0.3-prealpha"
EXPECTED_RUNTIME_SLUGS = {
    "emi", "default-options", "balm", "progressivestages", "architectury-api", "ftb-library", "ftb-teams", "ftb-quests",
    "ferrite-core", "rhino", "kubejs", "lootjs", "jade", "patchouli", "butchercraft",
    "butchercraft-tannery", "modernfix",
}
EXPECTED_PROGRESSION_CONTRACT = {
    "civilization_authority": "sbb_core",
    "access_token_store": "progressivestages",
    "quest_ui": "ftb_quests",
    "team_identity": "ftb_teams",
    "runtime_status": "static_integration_only_owner_client_and_multiplayer_acceptance_required",
}
EXPECTED_ADVANCEMENTS = {
    "stone_age/read_the_ground", "stone_age/first_edge", "stone_age/food_route_fish",
    "stone_age/cooked_not_raw", "stone_age/hungry_night", "stone_age/place_to_return",
    "stone_age/village_watches", "stone_age/vessel_that_lasts", "stone_age/black_fuel",
    "stone_age/real_bed", "stone_age/marks_beneath_soil",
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
    "minecraft:cooked_cod", "minecraft:cooked_cod_from_smoking", "minecraft:cooked_cod_from_campfire_cooking",
    "minecraft:cooked_salmon", "minecraft:cooked_salmon_from_smoking", "minecraft:cooked_salmon_from_campfire_cooking",
    "minecraft:cooked_beef", "minecraft:cooked_beef_from_smoking", "minecraft:cooked_beef_from_campfire_cooking",
    "minecraft:cooked_porkchop", "minecraft:cooked_porkchop_from_smoking", "minecraft:cooked_porkchop_from_campfire_cooking",
}
AUTHORED_RECIPE_IDS = {
    "sbb:settlement_oak_planks", "sbb:settlement_crafting_table", "sbb:settlement_proper_bed",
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


def _request_json(url: str) -> Any:
    request = urllib.request.Request(url, headers={"User-Agent": "sbb-pack-validator/0.0.3"})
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

    lock_mods = {mod["slug"]: mod for mod in lock.get("mods", [])}
    metadata_paths = sorted((pack / "mods").glob("*.pw.toml"))
    if set(lock_mods) != EXPECTED_RUNTIME_SLUGS:
        errors.append(
            f"runtime set mismatch: missing={sorted(EXPECTED_RUNTIME_SLUGS-set(lock_mods))}, "
            f"extra={sorted(set(lock_mods)-EXPECTED_RUNTIME_SLUGS)}"
        )
    if len(metadata_paths) != len(EXPECTED_RUNTIME_SLUGS):
        errors.append(
            f"expected {len(EXPECTED_RUNTIME_SLUGS)} pinned metadata entries, got {len(metadata_paths)}"
        )
    seen_slugs: set[str] = set()
    for path in metadata_paths:
        metadata = load_toml(path)
        update_root = metadata.get("update", {})
        matches = []
        for candidate in lock_mods.values():
            provider = candidate.get("provider", "modrinth")
            update = update_root.get(provider, {})
            if provider == "modrinth":
                identity = (str(update.get("mod-id", "")), str(update.get("version", "")))
            elif provider == "curseforge":
                identity = (str(update.get("project-id", "")), str(update.get("file-id", "")))
            else:
                errors.append(f"{candidate['slug']}: unsupported provider {provider!r}")
                continue
            if identity == (candidate["project_id"], candidate["version_id"]):
                matches.append(candidate)
        if len(matches) != 1:
            errors.append(f"{path.name}: provider project/file identity does not resolve uniquely in runtime lock")
            continue
        mod = matches[0]
        provider = mod.get("provider", "modrinth")
        update = update_root.get(provider, {})
        seen_slugs.add(mod["slug"])
        comparisons = {
            "filename": mod["filename"],
            "side": expected_side(mod["pack_environment"]),
        }
        for field, expected in comparisons.items():
            if metadata.get(field) != expected:
                errors.append(f"{path.name}: {field} mismatch ({metadata.get(field)!r} != {expected!r})")
        download = metadata.get("download", {})
        if download.get("url") != mod["url"] or download.get("hash-format") != "sha512" or download.get("hash") != mod["sha512"]:
            errors.append(f"{path.name}: provider URL/hash differs from runtime lock")
        if provider == "modrinth" and (
            update.get("mod-id") != mod["project_id"] or update.get("version") != mod["version_id"]
        ):
            errors.append(f"{path.name}: Modrinth project/version differs from runtime lock")
        if provider == "curseforge" and (
            str(update.get("project-id")) != mod["project_id"] or str(update.get("file-id")) != mod["version_id"]
        ):
            errors.append(f"{path.name}: CurseForge project/file differs from runtime lock")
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
    }
    for slug, status in expected_exclusions.items():
        if excluded.get(slug) != status:
            errors.append(f"{slug}: expected excluded-runtime status {status!r}")
        if slug in lock_mods:
            errors.append(f"{slug}: excluded component must not be in the runtime lock")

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

    indexed = {entry["file"]: entry["hash"] for entry in index.get("files", [])}
    for relative, expected_hash in indexed.items():
        path = pack / Path(relative)
        if not path.is_file():
            errors.append(f"index references missing file: {relative}")
        elif sha256(path) != expected_hash:
            errors.append(f"stale Packwiz index hash: {relative}")
        if relative.startswith("overrides/"):
            errors.append(f"Packwiz source contains a double-overrides path: {relative}")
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
        errors.append(f"opening adapter misses authored settlement recipe IDs: {missing_authored}")
    if "event.remove({ output" in opening_script or "event.remove({ mod" in opening_script:
        errors.append("opening adapter uses a broad output/mod removal")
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
    for output in ("sbb_core:loose_stone", "sbb_core:wood_billet", "sbb_core:plant_fiber", "sbb_core:wild_roots"):
        if output not in structure_script:
            errors.append(f"structure loot adapter lacks replacement output {output}")
    for ready_food in ("minecraft:bread", "minecraft:baked_potato", "minecraft:cooked_chicken", "minecraft:cooked_cod"):
        if ready_food not in structure_script:
            errors.append(f"village/structure adapter misses ready-food shortcut {ready_food}")

    hearth = load_json(core / "src/main/resources/data/sbb_core/recipe/protected_campfire.json")
    ingredients = sorted(
        item["item"] if "item" in item else f"#{item['tag']}"
        for item in hearth.get("ingredients", [])
    )
    expected_hearth = sorted([
        "#sbb_core:fallen_branches",
        "#sbb_core:fallen_branches",
        "#sbb_core:plant_fibers",
        "sbb_core:loose_stone",
    ])
    if hearth.get("type") != "minecraft:crafting_shapeless" or ingredients != expected_hearth:
        errors.append(f"canonical protected campfire is not the exact four-input 2x2 route: {ingredients}")
    if hearth.get("result") != {"id": "minecraft:campfire", "count": 1}:
        errors.append("canonical protected campfire result mismatch")

    entries_root = pack / "kubejs/assets/sbb/patchouli_books/field_journal/en_us/entries"
    found_advancements: set[str] = set()
    for entry_path in sorted(entries_root.glob("*.json")):
        entry = load_json(entry_path)
        advancement = entry.get("advancement", "")
        if not entry.get("secret") or not advancement.startswith("sbb_core:"):
            errors.append(f"{entry_path.name}: journal entry must be secret and advancement-locked")
            continue
        advancement_name = advancement.split(":", 1)[1]
        found_advancements.add(advancement_name)
        advancement_path = core / "src/main/resources/data/sbb_core/advancement" / f"{advancement_name}.json"
        if not advancement_path.is_file():
            errors.append(f"{entry_path.name}: missing core advancement {advancement}")
    if found_advancements != EXPECTED_ADVANCEMENTS:
        errors.append(f"field journal advancement coverage mismatch: {sorted(found_advancements ^ EXPECTED_ADVANCEMENTS)}")
    patchouli_config = (pack / "config/patchouli-client.toml").read_text(encoding="utf-8")
    if "disableAdvancementLocking = false" not in patchouli_config:
        errors.append("Patchouli advancement locking is not enabled by default")
    book_definition = load_json(pack / "kubejs/data/sbb/patchouli_books/field_journal/book.json")
    if book_definition.get("use_resource_pack") is not True:
        errors.append("field journal must load its entries from pack-owned resource data")
    if book_definition.get("dont_generate_book") is not True:
        errors.append("Patchouli must not generate a second field-journal item")
    if book_definition.get("custom_book_item") != "sbb_core:field_journal":
        errors.append("Patchouli field journal is not bound to the exact first-party custom item")
    if book_definition.get("show_toasts") is not False:
        errors.append("Patchouli must not recreate a parallel advancement toast stream")
    if "advancements_tab" in book_definition:
        errors.append("Patchouli must not expose a parallel advancement tab")
    legacy_advancements = core / "src/main/resources/data/sbb_core/advancement"
    for advancement_path in sorted(legacy_advancements.glob("*.json")):
        if "display" in load_json(advancement_path):
            errors.append(f"{advancement_path.name}: legacy milestone advancement must remain display-less")
    first_meal = load_json(entries_root / "first_meal.json")
    if first_meal.get("icon") not in {"sbb_core:prepared_fish", "sbb_core:cooked_meat"}:
        errors.append("first-meal journal icon implies a removed vanilla cooked-food shortcut")

    butchery_errors, butchery_summary = validate_butchery_integration(repo)
    errors.extend(f"Butchercraft/Tannery: {error}" for error in butchery_errors)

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
