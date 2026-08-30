#!/usr/bin/env python3
"""Generate the canonical Stone Age FTB Quests and ProgressiveStages data.

The human-authored source of truth is ``progression-spec/stone-age-v0.0.2.json``.
This script deliberately has no third-party dependencies so CI and pack export can
reproduce the exact same bytes on Windows and Linux.
"""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
from pathlib import Path
from typing import Any


MANIFEST_REL = Path("progression-spec/stone-age-v0.0.2.json")
QUEST_ROOT_REL = Path("pack/config/ftbquests/quests")
ADVANCEMENT_ROOT_REL = Path(
    "core/sbb_core/src/main/resources/data/sbb_core/advancement/stone_age"
)
STAGE_ROOT_REL = Path("pack/kubejs/data/sbb/progressivestages/stages")
FTB_FILE_VERSION = 13
ID_SEED_PREFIX = "sbb:v0.0.2"


# Locks are attached to the stage that makes the content available.  In
# particular, none of these lists contains the physical proof used to earn its
# own stage.  Repeated entries across stages intentionally mean "requires all"
# in ProgressiveStages (the hafted tools require both edge and fiber knowledge).
STAGE_RULES: dict[str, dict[str, list[str]]] = {
    "sbb:awakened": {},
    "sbb:stone_knowledge": {
        "items": ["sbb_core:loose_flint"],
        "blocks": ["sbb_core:knapping_surface"],
    },
    "sbb:fiber_knowledge": {
        "items": ["sbb_core:cordage", "sbb_core:hafted_knife", "sbb_core:primitive_axe"],
        "recipe_items": ["sbb_core:cordage", "sbb_core:hafted_knife", "sbb_core:primitive_axe"],
    },
    "sbb:edge_knowledge": {
        "items": ["sbb_core:hafted_knife", "sbb_core:primitive_axe"],
        "recipe_items": ["sbb_core:hafted_knife", "sbb_core:primitive_axe"],
    },
    "sbb:knife_knowledge": {
        "items": [
            "butchercraft:meat_hook_item",
            "butchercrafttannery:raw_hide",
            "butchercrafttannery:scraped_hide",
            "sbb_core:carcass",
            "sbb_core:dried_meat",
            "sbb_core:prepared_fish",
            "sbb_core:raw_cut_meat",
            "sbb_core:treated_hide",
            "sbb_core:wild_roots",
        ],
        "blocks": ["butchercraft:meat_hook", "sbb_core:fish_trap"],
        "recipe_items": [
            "butchercraft:meat_hook_item",
            "butchercrafttannery:scraped_hide",
            "sbb_core:dried_meat",
            "sbb_core:fish_trap",
            "sbb_core:prepared_fish",
            "sbb_core:treated_hide",
        ],
        "loot": ["sbb_core:carcass", "sbb_core:raw_cut_meat"],
    },
    "sbb:food_knowledge": {
        "items": ["minecraft:campfire", "sbb_core:firestarter"],
        "blocks": ["minecraft:campfire"],
        "recipe_items": ["minecraft:campfire", "sbb_core:firestarter"],
    },
    "sbb:hearth_knowledge": {
        "items": ["sbb_core:cooked_meat"],
        "recipe_items": ["sbb_core:cooked_meat"],
    },
    "sbb:woodcraft_knowledge": {
        "items": [
            "sbb_core:bark",
            "sbb_core:firewood",
            "sbb_core:wood_billet",
            "sbb_core:woven_basket",
        ],
        "blocks": ["sbb_core:processing_stump", "sbb_core:woven_basket"],
        "recipe_items": [
            "sbb_core:wood_billet",
            "sbb_core:woven_basket",
        ],
    },
    "sbb:stone_tool_knowledge": {
        "items": ["sbb_core:handstone", "sbb_core:stone_adze", "sbb_core:stone_hammer"],
        "recipe_items": ["sbb_core:handstone", "sbb_core:stone_adze", "sbb_core:stone_hammer"],
    },
    "sbb:clay_knowledge": {
        "items": ["minecraft:clay_ball", "sbb_core:pit_kiln", "sbb_core:unfired_vessel"],
        "blocks": ["sbb_core:clay_lump", "sbb_core:pit_kiln"],
        "recipe_items": ["sbb_core:pit_kiln", "sbb_core:unfired_vessel"],
    },
    "sbb:pottery_knowledge": {
        "items": [
            "butchercrafttannery:tanning_rack",
            "minecraft:leather",
            "sbb_core:dried_meat",
            "sbb_core:fired_vessel",
            "sbb_core:treated_hide",
        ],
        "blocks": ["butchercrafttannery:tanning_rack"],
        "recipe_items": [
            "butchercrafttannery:tanning_rack",
            "minecraft:leather",
            "sbb_core:dried_meat",
            "sbb_core:fired_vessel",
            "sbb_core:treated_hide",
        ],
    },
    "sbb:settlement_knowledge": {
        "items": [
            "minecraft:black_bed",
            "minecraft:blue_bed",
            "minecraft:brown_bed",
            "minecraft:cyan_bed",
            "minecraft:gray_bed",
            "minecraft:green_bed",
            "minecraft:light_blue_bed",
            "minecraft:light_gray_bed",
            "minecraft:lime_bed",
            "minecraft:magenta_bed",
            "minecraft:orange_bed",
            "minecraft:pink_bed",
            "minecraft:purple_bed",
            "minecraft:red_bed",
            "minecraft:white_bed",
            "minecraft:yellow_bed",
        ],
        "recipe_ids": [
            "sbb:settlement_oak_planks",
            "sbb:settlement_crafting_table",
            "sbb:settlement_proper_bed",
        ],
        "blocks": [
            "minecraft:black_bed",
            "minecraft:blue_bed",
            "minecraft:brown_bed",
            "minecraft:cyan_bed",
            "minecraft:gray_bed",
            "minecraft:green_bed",
            "minecraft:light_blue_bed",
            "minecraft:light_gray_bed",
            "minecraft:lime_bed",
            "minecraft:magenta_bed",
            "minecraft:orange_bed",
            "minecraft:pink_bed",
            "minecraft:purple_bed",
            "minecraft:red_bed",
            "minecraft:white_bed",
            "minecraft:yellow_bed",
        ],
        "recipe_items": [
            "minecraft:black_bed",
            "minecraft:blue_bed",
            "minecraft:brown_bed",
            "minecraft:cyan_bed",
            "minecraft:gray_bed",
            "minecraft:green_bed",
            "minecraft:light_blue_bed",
            "minecraft:light_gray_bed",
            "minecraft:lime_bed",
            "minecraft:magenta_bed",
            "minecraft:orange_bed",
            "minecraft:pink_bed",
            "minecraft:purple_bed",
            "minecraft:red_bed",
            "minecraft:white_bed",
            "minecraft:yellow_bed",
        ],
    },
    "sbb:charcoal_knowledge": {
        "items": ["minecraft:charcoal", "sbb_core:high_heat_kiln"],
        "blocks": ["sbb_core:high_heat_kiln"],
        "recipe_items": ["minecraft:charcoal", "sbb_core:high_heat_kiln"],
        "loot": ["minecraft:charcoal"],
    },
    "sbb:prospecting_knowledge": {
        "items": [
            "minecraft:deepslate_copper_ore",
            "minecraft:raw_copper",
            "minecraft:raw_copper_block",
            "minecraft:copper_ore",
            "sbb_core:copper_sample",
            "sbb_core:prepared_copper",
        ],
        "blocks": [
            "minecraft:copper_ore",
            "minecraft:deepslate_copper_ore",
            "minecraft:raw_copper_block",
        ],
        "recipe_items": ["sbb_core:prepared_copper"],
        "loot": ["minecraft:raw_copper", "sbb_core:copper_sample"],
    },
    "sbb:copperwork_knowledge": {
        "items": [
            "sbb_core:casting_mold",
            "sbb_core:copper_bead",
            "sbb_core:fired_crucible",
            "sbb_core:unfired_crucible",
        ],
        "recipe_items": [
            "sbb_core:casting_mold",
            "sbb_core:copper_bead",
            "sbb_core:fired_crucible",
            "sbb_core:unfired_crucible",
        ],
    },
    "sbb:age_1_dawn": {},
    "sbb:controlled_heat_future": {
        "items": [
            "mod:butchercraft",
            "mod:butchercrafttannery",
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
        ],
        "items_always_unlocked": [
            "butchercraft:meat_hook_item",
            "butchercrafttannery:raw_hide",
            "butchercrafttannery:scraped_hide",
            "butchercrafttannery:tanning_rack",
        ],
        "blocks": [
            "mod:butchercraft",
            "mod:butchercrafttannery",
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
        ],
        "blocks_always_unlocked": [
            "butchercraft:meat_hook",
            "butchercrafttannery:tanning_rack",
        ],
        "recipe_items": [
            "minecraft:anvil",
            "minecraft:blast_furnace",
            "minecraft:bucket",
            "minecraft:cauldron",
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
            "minecraft:iron_pickaxe",
            "minecraft:iron_shovel",
            "minecraft:iron_sword",
            "minecraft:iron_trapdoor",
            "minecraft:shears",
            "minecraft:shield",
            "minecraft:smoker",
        ],
        "loot": [
            "minecraft:iron_ingot",
            "minecraft:iron_nugget",
            "minecraft:raw_iron",
        ],
    },
}

STAGE_LOCK_SURFACES = {"items", "blocks", "recipe_ids", "recipe_items", "loot"}


def build_stage_rules(manifest: dict[str, Any]) -> dict[str, dict[str, list[str]]]:
    """Merge exact manifest registry classifications into the generated plan."""
    rules = {
        stage_id: {surface: list(values) for surface, values in stage_rules.items()}
        for stage_id, stage_rules in STAGE_RULES.items()
    }
    classification = manifest.get("registry_classification", {})
    entries = classification.get("stage_locked", []) if isinstance(classification, dict) else []
    if not isinstance(entries, list):
        return rules
    for entry in entries:
        if not isinstance(entry, dict):
            continue
        stage_id = entry.get("stage")
        resource_id = entry.get("id")
        surfaces = entry.get("surfaces", [])
        if stage_id not in rules or not isinstance(resource_id, str) or not isinstance(surfaces, list):
            continue
        for surface in surfaces:
            if surface in STAGE_LOCK_SURFACES:
                rules[stage_id].setdefault(surface, []).append(resource_id)
    return rules


ENCRYPTED_STAGES = {"sbb:prospecting_knowledge", "sbb:controlled_heat_future"}
QUEST_SHAPES = {
    "required": "rsquare",
    "optional": "circle",
    "mastery": "diamond",
    "story": "hexagon",
}


def stable_id(kind: str, slug: str) -> str:
    """Return an FTB-safe, positive signed-long ID as exactly 16 hex digits."""
    digest = hashlib.sha256(f"{ID_SEED_PREFIX}:{kind}:{slug}".encode("utf-8")).digest()
    value = int.from_bytes(digest[:8], "big") & 0x7FFF_FFFF_FFFF_FFFF
    if value == 0:
        value = 1
    return f"{value:016X}"


def _string(value: str) -> str:
    return json.dumps(value, ensure_ascii=False)


def _selector(value: str) -> str:
    return value if value.startswith(("all:", "id:", "mod:", "tag:", "name:")) else f"id:{value}"


def _toml_array(values: list[str]) -> list[str]:
    if not values:
        return ["[]"]
    result = ["["]
    result.extend(f"  {_string(value)}," for value in values)
    result.append("]")
    return result


def _quest_tags(quest: dict[str, Any], milestone_stages: dict[str, str]) -> list[str]:
    tags = [f"sbb_{quest['kind']}", f"sbb_milestone/{quest['milestone']}"]
    stage_id = milestone_stages.get(quest["milestone"])
    if stage_id:
        tags.append("sbb_access_stage/" + stage_id.replace(":", "/"))
    return tags


def render_data_snbt() -> str:
    # ftbquests:book remains in inventory on death and is also the only emergency
    # recovery item.  The normal FTB Quests key/menu remains available even if the
    # physical copy is misplaced.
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
  hide_excluded_quests: false
  lock_message: \"The way forward is still hidden.\"
  pause_game: false
  progression_mode: \"linear\"
  show_lock_icons: true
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
        f"  default_quest_shape: {_string('rsquare')}",
        "  default_hide_dependency_lines: false",
        f"  filename: {_string(chapter['slug'])}",
        f"  group: {_string('')}",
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
        quest_id = quest_ids[quest["slug"]]
        task_id = stable_id("task", quest["slug"])
        shape = "octagon" if quest["slug"] == "copper_dawn" else QUEST_SHAPES[quest["kind"]]
        lines.extend(
            [
                "    {",
                f"      id: {_string(quest_id)}",
                f"      x: {placement['x']}",
                f"      y: {placement['y']}",
                f"      shape: {_string(shape)}",
                f"      icon: {{id: {_string(quest['icon'])}}}",
                "      tags: ["
                + ", ".join(_string(tag) for tag in _quest_tags(quest, milestone_stages))
                + "]",
            ]
        )
        if quest["slug"] == "copper_dawn":
            lines.append("      size: 2.0d")
        if quest["deps"]:
            lines.append(
                "      dependencies: ["
                + ", ".join(_string(quest_ids[dep]) for dep in quest["deps"])
                + "]"
            )
        if quest.get("dependency_requirement"):
            lines.append(f"      dependency_requirement: {_string(quest['dependency_requirement'])}")
        if quest["kind"] != "required":
            lines.append("      optional: true")
        if quest["kind"] == "story":
            lines.extend(["      invisible: true", "      hide_dependent_lines: true"])
        lines.extend(
            [
                "      tasks: [",
                "        {",
                f"          id: {_string(task_id)}",
                "          type: \"advancement\"",
                f"          icon: {{id: {_string(quest['icon'])}}}",
                f"          advancement: {_string('sbb_core:stone_age/' + quest['slug'])}",
                "          criterion: \"earned\"",
                "        }",
                "      ]",
                "    }" + ("," if index < len(chapter["quests"]) - 1 else ""),
            ]
        )

    lines.extend(["  ]", "  quest_links: []", "  images: []", "}", ""])
    return "\n".join(lines)


def render_lang_snbt(manifest: dict[str, Any]) -> str:
    entries: dict[str, str | list[str]] = {
        "file.0000000000000001.title": "SevTech But Better",
    }
    for chapter in manifest["quest_chapters"]:
        chapter_id = stable_id("chapter", chapter["slug"])
        entries[f"chapter.{chapter_id}.title"] = chapter["title"]
        entries[f"chapter.{chapter_id}.chapter_subtitle"] = chapter["subtitle"]
    for quest in manifest["quests"]:
        quest_id = stable_id("quest", quest["slug"])
        entries[f"quest.{quest_id}.title"] = quest["title"]
        if quest["kind"] == "required":
            entries[f"quest.{quest_id}.quest_desc"] = [
                quest["problem"],
                quest["action"],
                quest["unlock"],
            ]
        else:
            entries[f"quest.{quest_id}.quest_desc"] = [quest["description"]]

    lines = ["{"]
    ordered = sorted(entries.items())
    for index, (key, value) in enumerate(ordered):
        if isinstance(value, list):
            rendered = "[" + ", ".join(_string(item) for item in value) + "]"
        else:
            rendered = _string(value)
        lines.append(f"  {_string(key)}: {rendered}" + ("," if index < len(ordered) - 1 else ""))
    lines.extend(["}", ""])
    return "\n".join(lines)


def render_advancement(quest: dict[str, Any]) -> str:
    # No display block means the advancement is never a competing player-facing
    # progression graph.  FTB Quests watches its single physical criterion.
    value = {
        "criteria": {
            "earned": {
                "trigger": "sbb_core:milestone",
                "conditions": {"milestone": quest["milestone"]},
            }
        },
        "requirements": [["earned"]],
    }
    return json.dumps(value, indent=2, ensure_ascii=False) + "\n"


def render_stage_toml(stage: dict[str, Any], stage_rules: dict[str, dict[str, list[str]]]) -> str:
    stage_id = stage["id"]
    rules = stage_rules[stage_id]
    lines = [
        "# Generated from progression-spec/stone-age-v0.0.2.json. Do not edit by hand.",
        "[stage]",
        f"id = {_string(stage_id)}",
        f"display_name = {_string(stage['name'])}",
        f"description = {_string('Internal progression state')}",
        f"icon = {_string(stage['icon'])}",
        f"category = {_string('Age 0 — Stone and Flame')}",
        f"tags = [{_string('sbb')}, {_string('stone_age_v2')}, {_string('access_token')}]",
    ]
    if stage.get("depends"):
        deps = sorted(stage["depends"])
        lines.append("dependency = " + "[" + ", ".join(_string(dep) for dep in deps) + "]")
    if stage.get("hidden"):
        lines.append("hidden = true")

    lines.extend(
        [
            "",
            "[display]",
            "display_as_unknown_item = true",
            "obscure_icon = true",
            "show_tooltip = false",
            "show_description_on_tooltip = false",
        ]
    )
    if stage_id in ENCRYPTED_STAGES:
        lines.extend(["encrypt_blocks = true", "encrypt_as = \"minecraft:stone\""])

    for toml_section, fields in (
        ("items", (("locked", "items"), ("always_unlocked", "items_always_unlocked"))),
        ("blocks", (("locked", "blocks"), ("always_unlocked", "blocks_always_unlocked"))),
        ("recipes", (("locked_ids", "recipe_ids"), ("locked_items", "recipe_items"))),
        ("loot", (("locked", "loot"),)),
    ):
        rendered_fields = []
        for toml_key, rule_key in fields:
            values = sorted({_selector(value) for value in rules.get(rule_key, [])})
            if values:
                rendered_fields.append((toml_key, values))
        if not rendered_fields:
            continue
        lines.extend(["", f"[{toml_section}]"])
        for toml_key, values in rendered_fields:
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
    for quest in manifest["quests"]:
        outputs[repo / ADVANCEMENT_ROOT_REL / f"{quest['slug']}.json"] = render_advancement(quest).encode("utf-8")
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
    chapter_root = quest_root / "chapters"
    if chapter_root.is_dir():
        paths.update(path for path in chapter_root.glob("*.snbt") if path.is_file())
    advancement_root = repo / ADVANCEMENT_ROOT_REL
    if advancement_root.is_dir():
        paths.update(path for path in advancement_root.glob("*.json") if path.is_file())
    stage_root = repo / STAGE_ROOT_REL
    if stage_root.is_dir():
        paths.update(path for path in stage_root.glob("*.toml") if path.is_file())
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
    parser.add_argument("--check", action="store_true", help="fail if committed outputs differ")
    args = parser.parse_args(argv)

    repo = args.repo.resolve()
    manifest_path = args.manifest.resolve() if args.manifest else repo / MANIFEST_REL
    try:
        outputs = build_outputs(repo, manifest_path)
    except (OSError, ValueError, KeyError, json.JSONDecodeError) as exc:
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
