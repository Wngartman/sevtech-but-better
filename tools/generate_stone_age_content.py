#!/usr/bin/env python3
"""Generate the deterministic v0.0.4 first-hour progression adapters.

The human-authored source of truth remains
``progression-spec/stone-age-v0.0.2.json`` so surviving quest slugs retain the
same SHA-256-derived FTB IDs.  Generated files are deliberately dependency-free
and byte-identical on Windows and Linux.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
from pathlib import Path
from typing import Any, Iterable


MANIFEST_REL = Path("progression-spec/stone-age-v0.0.2.json")
QUEST_ROOT_REL = Path("pack/config/ftbquests/quests")
ADVANCEMENT_ROOT_REL = Path(
    "core/sbb_core/src/main/resources/data/sbb_core/advancement/stone_age"
)
STAGE_ROOT_REL = Path("pack/config/progressivestages/stages")
EMI_HIDDEN_FLUID_TAG_REL = Path(
    "pack/kubejs/data/c/tags/fluid/hidden_from_recipe_viewers.json"
)
EMI_HIDDEN_ITEM_TAG_REL = Path(
    "pack/kubejs/data/c/tags/item/hidden_from_recipe_viewers.json"
)
FTB_FILE_VERSION = 13
ID_SEED_PREFIX = "sbb:v0.0.2"
FUTURE_STAGE_ID = "sbb:controlled_heat_future"

EMI_PERMANENTLY_HIDDEN_FLUID_IDS = frozenset(
    {
        "butchercraft:blood_fluid",
        "minecraft:lava",
        "minecraft:milk",
        "minecraft:water",
    }
)

SPAWN_EMI_ITEM_ALLOWLIST = frozenset(
    {
        "ftbquests:book",
        "minecraft:flint",
        "minecraft:stick",
        "rocks:cobblestone_splitter",
    }
)

GROUND_STICK_BLOCK_IDS = frozenset(
    {
        "rocks:acacia_stick",
        "rocks:bamboo_stick",
        "rocks:birch_stick",
        "rocks:cherry_stick",
        "rocks:crimson_stick",
        "rocks:dark_oak_stick",
        "rocks:jungle_stick",
        "rocks:mangrove_stick",
        "rocks:oak_stick",
        "rocks:spruce_stick",
        "rocks:warped_stick",
    }
)
GROUND_ROCK_BLOCK_IDS = frozenset({"rocks:gravel_rock", "rocks:rock"})

OVERWORLD_LOG_ITEM_IDS = frozenset(
    f"minecraft:{wood}_log"
    for wood in (
        "acacia",
        "birch",
        "cherry",
        "dark_oak",
        "jungle",
        "mangrove",
        "oak",
        "spruce",
    )
)

VANILLA_RAW_FOOD_IDS = frozenset(
    {
        "minecraft:apple",
        "minecraft:beetroot",
        "minecraft:carrot",
        "minecraft:cod",
        "minecraft:glow_berries",
        "minecraft:kelp",
        "minecraft:melon_slice",
        "minecraft:potato",
        "minecraft:pufferfish",
        "minecraft:salmon",
        "minecraft:sweet_berries",
        "minecraft:tropical_fish",
    }
)
VANILLA_COOKED_FOOD_IDS = frozenset(
    {
        "minecraft:baked_potato",
        "minecraft:cooked_cod",
        "minecraft:cooked_salmon",
        "minecraft:dried_kelp",
    }
)
BUTCHERCRAFT_CARCASS_IDS = frozenset(
    {
        "butchercraft:black_rabbit_carcass",
        "butchercraft:brown_rabbit_carcass",
        "butchercraft:chicken_carcass",
        "butchercraft:cow_carcass",
        "butchercraft:gold_rabbit_carcass",
        "butchercraft:goat_carcass",
        "butchercraft:pig_carcass",
        "butchercraft:salt_rabbit_carcass",
        "butchercraft:sheep_carcass",
        "butchercraft:splotched_rabbit_carcass",
        "butchercraft:white_rabbit_carcass",
    }
)
BUTCHERCRAFT_RAW_FOOD_IDS = frozenset(
    {
        "butchercraft:beef_ribs",
        "butchercraft:chicken_breast",
        "butchercraft:goat_chop",
        "butchercraft:lamb_roast",
        "butchercraft:pork_roast",
        "butchercraft:rabbit_leg",
    }
)
BUTCHERCRAFT_COOKED_FOOD_IDS = frozenset(
    {
        "butchercraft:cooked_beef_ribs",
        "butchercraft:cooked_chicken_breast",
        "butchercraft:cooked_goat_chop",
        "butchercraft:cooked_lamb_roast",
        "butchercraft:cooked_pork_roast",
        "butchercraft:cooked_rabbit_leg",
    }
)

# These route-valid variants remain collectable and usable, but add no distinct
# first-hour knowledge.  The common viewer tag keeps EMI focused on one example
# per interaction while ProgressiveStages still protects the physical items.
EMI_PERMANENTLY_HIDDEN_ITEM_IDS = frozenset(
    {
        "butchercraft:black_rabbit_carcass",
        "butchercraft:gold_rabbit_carcass",
        "butchercraft:salt_rabbit_carcass",
        "butchercraft:splotched_rabbit_carcass",
        "butchercraft:white_rabbit_carcass",
        "butchercraft:chicken_breast",
        "butchercraft:goat_chop",
        "butchercraft:lamb_roast",
        "butchercraft:pork_roast",
        "butchercraft:rabbit_leg",
        "butchercraft:cooked_chicken_breast",
        "butchercraft:cooked_goat_chop",
        "butchercraft:cooked_lamb_roast",
        "butchercraft:cooked_pork_roast",
        "butchercraft:cooked_rabbit_leg",
        "minecraft:acacia_log",
        "minecraft:birch_log",
        "minecraft:cherry_log",
        "minecraft:dark_oak_log",
        "minecraft:jungle_log",
        "minecraft:mangrove_log",
        "minecraft:spruce_log",
        "minecraft:pufferfish",
        "minecraft:tropical_fish",
    }
)

FUTURE_HEAT_ITEM_IDS = frozenset(
    {
        "minecraft:anvil",
        "minecraft:blast_furnace",
        "minecraft:bucket",
        "minecraft:cauldron",
        "minecraft:chipped_anvil",
        "minecraft:damaged_anvil",
        "minecraft:deepslate_iron_ore",
        "minecraft:flint_and_steel",
        "minecraft:furnace",
        "minecraft:hopper",
        "minecraft:iron_axe",
        "minecraft:iron_block",
        "minecraft:iron_boots",
        "minecraft:iron_chestplate",
        "minecraft:iron_door",
        "minecraft:iron_helmet",
        "minecraft:iron_hoe",
        "minecraft:iron_ingot",
        "minecraft:iron_leggings",
        "minecraft:iron_nugget",
        "minecraft:iron_ore",
        "minecraft:iron_pickaxe",
        "minecraft:iron_shovel",
        "minecraft:iron_sword",
        "minecraft:iron_trapdoor",
        "minecraft:raw_iron",
        "minecraft:raw_iron_block",
        "minecraft:shears",
        "minecraft:shield",
        "minecraft:smoker",
    }
)
FUTURE_HEAT_BLOCK_IDS = frozenset(
    {
        "minecraft:anvil",
        "minecraft:blast_furnace",
        "minecraft:cauldron",
        "minecraft:chipped_anvil",
        "minecraft:damaged_anvil",
        "minecraft:deepslate_iron_ore",
        "minecraft:furnace",
        "minecraft:hopper",
        "minecraft:iron_block",
        "minecraft:iron_door",
        "minecraft:iron_ore",
        "minecraft:iron_trapdoor",
        "minecraft:raw_iron_block",
        "minecraft:smoker",
    }
)

EARNED_STAGE_ORDER = (
    "sbb:awakened",
    "sbb:stone_knowledge",
    "sbb:edge_knowledge",
    "sbb:knife_knowledge",
    "sbb:fiber_knowledge",
    "sbb:twine_knowledge",
    "sbb:food_knowledge",
    "sbb:firecraft_knowledge",
    "sbb:cooking_knowledge",
    "sbb:night_knowledge",
    "sbb:hatchet_knowledge",
    "sbb:woodcraft_knowledge",
)

# A content entry is locked by the stage that makes it available.  The proof
# for each stage is therefore available under its direct predecessor.
STAGE_RULES: dict[str, dict[str, list[str]]] = {
    "sbb:awakened": {},
    "sbb:stone_knowledge": {
        "items": ["simpleknapping:flint_knife_blade"],
        "recipe_items": ["simpleknapping:flint_knife_blade"],
    },
    "sbb:edge_knowledge": {
        "items": ["primitivestart:flint_knife"],
        "recipe_items": ["primitivestart:flint_knife"],
    },
    "sbb:knife_knowledge": {
        "items": ["primitivestart:plant_fiber"],
        "loot": ["primitivestart:plant_fiber"],
    },
    "sbb:fiber_knowledge": {
        "items": ["primitivestart:twine"],
        "recipe_items": ["primitivestart:twine"],
    },
    "sbb:twine_knowledge": {
        "items": [
            *sorted(VANILLA_RAW_FOOD_IDS),
            *sorted(BUTCHERCRAFT_CARCASS_IDS),
            *sorted(BUTCHERCRAFT_RAW_FOOD_IDS),
            "butchercraft:meat_hook_item",
            "minecraft:fishing_rod",
        ],
        "blocks": ["butchercraft:meat_hook"],
        "recipe_items": ["butchercraft:meat_hook_item", "minecraft:fishing_rod"],
        "loot": [*sorted(BUTCHERCRAFT_CARCASS_IDS)],
    },
    "sbb:food_knowledge": {
        "items": ["better_campfires:firewood", "minecraft:campfire"],
        "blocks": ["minecraft:campfire"],
        "recipe_items": ["better_campfires:firewood", "minecraft:campfire"],
    },
    "sbb:firecraft_knowledge": {
        "items": [
            *sorted(VANILLA_COOKED_FOOD_IDS),
            *sorted(BUTCHERCRAFT_COOKED_FOOD_IDS),
        ],
        "recipe_items": [
            *sorted(VANILLA_COOKED_FOOD_IDS),
            *sorted(BUTCHERCRAFT_COOKED_FOOD_IDS),
        ],
    },
    "sbb:cooking_knowledge": {},
    "sbb:night_knowledge": {
        "items": [
            "primitivestart:flint_hatchet",
            "simpleknapping:flint_axe_head",
        ],
        "recipe_items": ["primitivestart:flint_hatchet"],
    },
    "sbb:hatchet_knowledge": {
        "items": [*sorted(OVERWORLD_LOG_ITEM_IDS)],
        "blocks": ["tag:minecraft:logs"],
    },
    "sbb:woodcraft_knowledge": {},
    FUTURE_STAGE_ID: {
        "items": ["all:*", *sorted(FUTURE_HEAT_ITEM_IDS)],
        "blocks": [*sorted(FUTURE_HEAT_BLOCK_IDS)],
        "recipe_items": ["all:*", *sorted(FUTURE_HEAT_ITEM_IDS)],
        "loot": [
            "minecraft:iron_ingot",
            "minecraft:iron_nugget",
            "minecraft:raw_iron",
            "mod:sbb_core",
        ],
    },
}

STAGE_LOCK_SURFACES = {"items", "blocks", "recipe_ids", "recipe_items", "loot"}
EMI_VISIBILITY_LOCK_SURFACES = ("items", "recipe_items")


def stable_id(kind: str, slug: str) -> str:
    """Return an FTB-safe positive signed-long ID as exactly 16 hex digits."""
    digest = hashlib.sha256(f"{ID_SEED_PREFIX}:{kind}:{slug}".encode("utf-8")).digest()
    value = int.from_bytes(digest[:8], "big") & 0x7FFF_FFFF_FFFF_FFFF
    return f"{value or 1:016X}"


def _string(value: str) -> str:
    return json.dumps(value, ensure_ascii=False)


def _selector(value: str) -> str:
    return value if value.startswith(("all:", "id:", "mod:", "tag:", "name:")) else f"id:{value}"


def _exact_selector_id(selector: str) -> str | None:
    if selector.startswith("id:"):
        selector = selector[3:]
    elif selector.startswith(("all:", "mod:", "tag:", "name:", "#")):
        return None
    namespace, separator, path = selector.partition(":")
    return selector if separator and namespace and path else None


def _quest_tasks(quest: dict[str, Any]) -> list[dict[str, str]]:
    tasks = quest.get("tasks")
    if tasks:
        return [dict(task) for task in tasks]
    return [
        {
            "slug": quest["slug"],
            "criterion": "earned",
            "milestone": quest["milestone"],
            "icon": quest["icon"],
        }
    ]


def _current_manifest_icons(manifest: dict[str, Any]) -> set[str]:
    icons = {chapter["icon"] for chapter in manifest["quest_chapters"]}
    for quest in manifest["quests"]:
        icons.add(quest["icon"])
        icons.update(task["icon"] for task in _quest_tasks(quest))
    for stage in manifest["access_stages"]:
        if stage["id"] != FUTURE_STAGE_ID:
            icons.add(stage["icon"])
    return icons


def _current_slice_items(
    manifest: dict[str, Any], rules: dict[str, dict[str, list[str]]]
) -> list[str]:
    items = set(SPAWN_EMI_ITEM_ALLOWLIST) | _current_manifest_icons(manifest)
    for stage_id, stage_rules in rules.items():
        if stage_id == FUTURE_STAGE_ID:
            continue
        for surface in ("items", "recipe_items", "loot"):
            for selector in stage_rules.get(surface, []):
                if selector == "tag:minecraft:logs_that_burn":
                    items.update(OVERWORLD_LOG_ITEM_IDS)
                    continue
                item_id = _exact_selector_id(selector)
                if item_id is not None:
                    items.add(item_id)
    # No SBB item belongs to this provider-owned first-hour route.
    return sorted(item for item in items if not item.startswith("sbb_core:"))


def build_stage_rules(manifest: dict[str, Any]) -> dict[str, dict[str, list[str]]]:
    rules = {
        stage_id: {surface: list(values) for surface, values in stage_rules.items()}
        for stage_id, stage_rules in STAGE_RULES.items()
    }
    rules[FUTURE_STAGE_ID]["unlocks_items"] = _current_slice_items(manifest, rules)
    return rules


def _selector_targets(selector: str, universe: set[str]) -> set[str]:
    item_id = _exact_selector_id(selector)
    if item_id is not None:
        return {item_id} if item_id in universe else set()
    if selector == "all:*":
        return set(universe)
    if selector == "tag:minecraft:logs_that_burn":
        return set(OVERWORLD_LOG_ITEM_IDS) & universe
    if selector.startswith("mod:"):
        namespace = selector[4:]
        return {item for item in universe if item.partition(":")[0] == namespace}
    return set()


def build_emi_item_snapshots(
    manifest: dict[str, Any],
    stage_rules: dict[str, dict[str, list[str]]] | None = None,
) -> dict[str, dict[str, Any]]:
    """Model the exact bounded item visibility after each monotonic route step."""
    rules = stage_rules or build_stage_rules(manifest)
    universe = set(SPAWN_EMI_ITEM_ALLOWLIST) | set(OVERWORLD_LOG_ITEM_IDS)
    universe.update(_current_manifest_icons(manifest))
    for stage_rules_for_id in rules.values():
        for surface in ("items", "recipe_items", "loot", "unlocks_items"):
            for selector in stage_rules_for_id.get(surface, []):
                item_id = _exact_selector_id(selector)
                if item_id is not None:
                    universe.add(item_id)

    gating: dict[str, set[str]] = {item: set() for item in universe}
    for stage_id, stage_rules_for_id in rules.items():
        for surface in EMI_VISIBILITY_LOCK_SURFACES:
            for selector in stage_rules_for_id.get(surface, []):
                for item_id in _selector_targets(selector, universe):
                    gating[item_id].add(stage_id)
        for selector in stage_rules_for_id.get("unlocks_items", []):
            for item_id in _selector_targets(selector, universe):
                gating[item_id].discard(stage_id)

    stage_by_id = {stage["id"]: stage for stage in manifest["access_stages"]}

    def dependency_closure(stage_id: str) -> set[str]:
        owned: set[str] = set()
        pending = [stage_id]
        while pending:
            current = pending.pop()
            if current in owned:
                continue
            owned.add(current)
            pending.extend(stage_by_id[current].get("depends", []))
        return owned

    def snapshot(owned: set[str]) -> dict[str, Any]:
        visible = sorted(
            item
            for item, required in gating.items()
            if required <= owned and item not in EMI_PERMANENTLY_HIDDEN_ITEM_IDS
        )
        return {
            "owned_stages": sorted(owned),
            "visible_item_count": len(visible),
            "visible_items": visible,
            "visible_non_item_entries": [],
            "visible_entry_count": len(visible),
        }

    snapshots = {"spawn": snapshot(set())}
    for stage in manifest["access_stages"]:
        snapshots[stage["id"]] = snapshot(dependency_closure(stage["id"]))
    return snapshots


def _quest_tags(quest: dict[str, Any], milestone_stages: dict[str, str]) -> list[str]:
    tags = ["sbb_required", f"sbb_milestone/{quest['milestone']}"]
    stage_id = milestone_stages.get(quest["milestone"])
    if stage_id:
        tags.append("sbb_access_stage/" + stage_id.replace(":", "/"))
    return tags


def render_data_snbt() -> str:
    return """{
  default_autoclaim_rewards: \"disabled\"
  default_consume_items: false
  default_quest_disable_jei: false
  default_quest_shape: \"rsquare\"
  default_reward_team: false
  detection_delay: 20
  disable_gui: false
  drop_book_on_death: false
  drop_loot_crates: false
  emergency_items: [{id: \"ftbquests:book\"}]
  emergency_items_cooldown: 300
  fallback_locale: \"en_us\"
  grid_scale: 0.5d
  hide_excluded_quests: true
  lock_message: \"The way forward is still hidden.\"
  pause_game: false
  progression_mode: \"linear\"
  show_lock_icons: false
  suppress_all_autoclaiming: true
  verify_on_load: true
  version: 13
}
"""


def render_chapter_snbt(manifest: dict[str, Any], chapter: dict[str, Any], order_index: int) -> str:
    chapter_id = stable_id("chapter", chapter["slug"])
    quest_ids = {quest["slug"]: stable_id("quest", quest["slug"]) for quest in manifest["quests"]}
    quests_by_slug = {quest["slug"]: quest for quest in manifest["quests"]}
    milestone_stages = {
        stage["milestone"]: stage["id"]
        for stage in manifest["access_stages"]
        if stage.get("milestone")
    }
    lines = [
        "{",
        "  always_invisible: false",
        "  default_quest_shape: \"rsquare\"",
        "  default_hide_dependency_lines: false",
        f"  filename: {_string(chapter['slug'])}",
        "  group: \"\"",
        f"  icon: {{id: {_string(chapter['icon'])}}}",
        f"  id: {_string(chapter_id)}",
        f"  order_index: {order_index}",
        "  progression_mode: \"linear\"",
        "  hide_quest_details_until_startable: true",
        "  hide_quest_until_deps_complete: true",
        "  quests: [",
    ]
    for index, placement in enumerate(chapter["quests"]):
        quest = quests_by_slug[placement["slug"]]
        lines.extend(
            [
                "    {",
                f"      id: {_string(quest_ids[quest['slug']])}",
                f"      x: {placement['x']}",
                f"      y: {placement['y']}",
                "      shape: \"rsquare\"",
                f"      icon: {{id: {_string(quest['icon'])}}}",
                "      hide_lock_icon: true",
                "      tags: ["
                + ", ".join(_string(tag) for tag in _quest_tags(quest, milestone_stages))
                + "]",
            ]
        )
        if quest["deps"]:
            lines.append(
                "      dependencies: ["
                + ", ".join(_string(quest_ids[dep]) for dep in quest["deps"])
                + "]"
            )
        if quest.get("one_completed"):
            lines.append("      one_completed: true")
        tasks = _quest_tasks(quest)
        lines.append("      tasks: [")
        for task_index, task in enumerate(tasks):
            lines.extend(
                [
                    "        {",
                    f"          id: {_string(stable_id('task', task['slug']))}",
                    "          type: \"advancement\"",
                    f"          icon: {{id: {_string(task['icon'])}}}",
                    f"          advancement: {_string('sbb_core:stone_age/' + task['slug'])}",
                    f"          criterion: {_string(task['criterion'])}",
                    "        }" + ("," if task_index < len(tasks) - 1 else ""),
                ]
            )
        lines.extend(
            [
                "      ]",
                "    }" + ("," if index < len(chapter["quests"]) - 1 else ""),
            ]
        )
    lines.extend(["  ]", "  quest_links: []", "  images: []", "}", ""])
    return "\n".join(lines)


def render_lang_snbt(manifest: dict[str, Any]) -> str:
    entries: dict[str, str | list[str]] = {"file.0000000000000001.title": "SevTech But Better"}
    for chapter in manifest["quest_chapters"]:
        chapter_id = stable_id("chapter", chapter["slug"])
        entries[f"chapter.{chapter_id}.title"] = chapter["title"]
        entries[f"chapter.{chapter_id}.chapter_subtitle"] = chapter["subtitle"]
    for quest in manifest["quests"]:
        quest_id = stable_id("quest", quest["slug"])
        entries[f"quest.{quest_id}.title"] = quest["title"]
        entries[f"quest.{quest_id}.quest_desc"] = [quest["description"]]
    lines = ["{"]
    ordered = sorted(entries.items())
    for index, (key, value) in enumerate(ordered):
        rendered = (
            "[" + ", ".join(_string(item) for item in value) + "]"
            if isinstance(value, list)
            else _string(value)
        )
        lines.append(f"  {_string(key)}: {rendered}" + ("," if index < len(ordered) - 1 else ""))
    lines.extend(["}", ""])
    return "\n".join(lines)


def render_advancement(task: dict[str, str]) -> str:
    value = {
        "criteria": {
            task["criterion"]: {
                "trigger": "sbb_core:milestone",
                "conditions": {"milestone": task["milestone"]},
            }
        },
        "requirements": [[task["criterion"]]],
    }
    return json.dumps(value, indent=2, ensure_ascii=False) + "\n"


def render_stage_toml(stage: dict[str, Any], stage_rules: dict[str, dict[str, list[str]]]) -> str:
    rules = stage_rules[stage["id"]]
    lines = [
        "# Generated from progression-spec/stone-age-v0.0.2.json. Do not edit by hand.",
        "[stage]",
        f"id = {_string(stage['id'])}",
        f"display_name = {_string(stage['name'])}",
        'description = "Internal first-hour access state"',
        f"icon = {_string(stage['icon'])}",
        'category = "The First Hour"',
        'tags = ["sbb", "stone_age_v4", "access_token"]',
    ]
    if stage.get("depends"):
        lines.append("dependency = [" + ", ".join(_string(dep) for dep in stage["depends"]) + "]")
    if stage.get("hidden"):
        lines.append("hidden = true")
    lines.extend(
        [
            "",
            "[display]",
            "display_as_unknown_item = false",
            "obscure_icon = false",
            "show_tooltip = false",
            "show_description_on_tooltip = false",
        ]
    )
    for section, fields in (
        ("items", (("locked", "items"),)),
        ("blocks", (("locked", "blocks"),)),
        ("recipes", (("locked_ids", "recipe_ids"), ("locked_items", "recipe_items"))),
        ("loot", (("locked", "loot"),)),
        ("unlocks", (("items", "unlocks_items"),)),
    ):
        rendered: list[tuple[str, list[str]]] = []
        for toml_key, rule_key in fields:
            values = sorted({_selector(value) for value in rules.get(rule_key, [])})
            if values:
                rendered.append((toml_key, values))
        if not rendered:
            continue
        lines.extend(["", f"[{section}]"])
        for toml_key, values in rendered:
            lines.append(f"{toml_key} = [")
            lines.extend(f"  {_string(value)}," for value in values)
            lines.append("]")
    lines.append("")
    return "\n".join(lines)


def load_manifest(path: Path) -> dict[str, Any]:
    return json.loads(path.read_text(encoding="utf-8"))


def build_outputs(repo: Path, manifest_path: Path | None = None) -> dict[Path, bytes]:
    manifest_path = manifest_path or repo / MANIFEST_REL
    manifest = load_manifest(manifest_path)
    stage_rules = build_stage_rules(manifest)
    outputs: dict[Path, bytes] = {
        repo / QUEST_ROOT_REL / "data.snbt": render_data_snbt().encode("utf-8"),
        repo / QUEST_ROOT_REL / "lang" / "en_us.snbt": render_lang_snbt(manifest).encode("utf-8"),
    }
    for order_index, chapter in enumerate(manifest["quest_chapters"]):
        outputs[repo / QUEST_ROOT_REL / "chapters" / f"{chapter['slug']}.snbt"] = render_chapter_snbt(
            manifest, chapter, order_index
        ).encode("utf-8")
    advancement_tasks: dict[str, dict[str, str]] = {}
    for quest in manifest["quests"]:
        for task in _quest_tasks(quest):
            advancement_tasks[task["slug"]] = task
    for slug, task in sorted(advancement_tasks.items()):
        outputs[repo / ADVANCEMENT_ROOT_REL / f"{slug}.json"] = render_advancement(task).encode("utf-8")
    for stage in manifest["access_stages"]:
        slug = stage["id"].split(":", 1)[1]
        outputs[repo / STAGE_ROOT_REL / f"{slug}.toml"] = render_stage_toml(stage, stage_rules).encode("utf-8")
    return outputs


def _owned_paths(repo: Path) -> set[Path]:
    paths: set[Path] = set()
    quest_root = repo / QUEST_ROOT_REL
    for relative in (Path("data.snbt"), Path("lang/en_us.snbt")):
        path = quest_root / relative
        if path.is_file():
            paths.add(path)
    for root, pattern in (
        (quest_root / "chapters", "*.snbt"),
        (repo / ADVANCEMENT_ROOT_REL, "*.json"),
        (repo / STAGE_ROOT_REL, "*.toml"),
    ):
        if root.is_dir():
            paths.update(path for path in root.glob(pattern) if path.is_file())
    return paths


def compare_outputs(repo: Path, outputs: dict[Path, bytes]) -> list[str]:
    errors: list[str] = []
    expected_paths = set(outputs)
    actual_paths = _owned_paths(repo)
    for path in sorted(expected_paths - actual_paths):
        errors.append(f"missing generated file: {path.relative_to(repo).as_posix()}")
    for path in sorted(actual_paths - expected_paths):
        errors.append(f"stale generated file: {path.relative_to(repo).as_posix()}")
    for path in sorted(expected_paths & actual_paths):
        if path.read_bytes() != outputs[path]:
            errors.append(f"generated file differs: {path.relative_to(repo).as_posix()}")
    return errors


def write_outputs(repo: Path, outputs: dict[Path, bytes]) -> None:
    expected_paths = set(outputs)
    for stale in sorted(_owned_paths(repo) - expected_paths):
        stale.unlink()
    for path, content in sorted(outputs.items()):
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(content)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--manifest", type=Path)
    parser.add_argument("--check", action="store_true", help="fail if generated outputs differ")
    args = parser.parse_args(argv)
    repo = args.repo.resolve()
    manifest_path = args.manifest.resolve() if args.manifest else repo / MANIFEST_REL
    try:
        outputs = build_outputs(repo, manifest_path)
    except (OSError, ValueError, KeyError, TypeError, json.JSONDecodeError) as exc:
        print(f"ERROR: cannot generate Stone Age content: {exc}", file=sys.stderr)
        return 1
    if args.check:
        errors = compare_outputs(repo, outputs)
        if errors:
            for error in errors:
                print(f"ERROR: {error}", file=sys.stderr)
            return 1
        print(f"Stone Age generated content is deterministic and current: {len(outputs)} files PASS")
        return 0
    write_outputs(repo, outputs)
    print(f"Generated {len(outputs)} deterministic Stone Age content files")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
