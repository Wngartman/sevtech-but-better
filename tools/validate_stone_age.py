#!/usr/bin/env python3
"""Statically validate the deterministic v0.0.4 first-hour progression slice.

This validates authored JSON, generated FTB Quests SNBT, display-less physical
milestone advancements, ProgressiveStages TOML, and bounded EMI visibility.  It
does not launch Minecraft and must not be reported as runtime acceptance.
"""

from __future__ import annotations

import argparse
import json
import re
import sys
import tomllib
from collections import Counter
from pathlib import Path
from typing import Any, Iterable

from generate_stone_age_content import (
    ADVANCEMENT_ROOT_REL,
    BUTCHERCRAFT_CARCASS_IDS,
    BUTCHERCRAFT_COOKED_FOOD_IDS,
    BUTCHERCRAFT_RAW_FOOD_IDS,
    EARNED_STAGE_ORDER,
    EMI_HIDDEN_FLUID_TAG_REL,
    EMI_HIDDEN_ITEM_TAG_REL,
    EMI_PERMANENTLY_HIDDEN_FLUID_IDS,
    EMI_PERMANENTLY_HIDDEN_ITEM_IDS,
    FTB_FILE_VERSION,
    FUTURE_HEAT_BLOCK_IDS,
    FUTURE_HEAT_ITEM_IDS,
    FUTURE_STAGE_ID,
    GROUND_ROCK_BLOCK_IDS,
    GROUND_STICK_BLOCK_IDS,
    MANIFEST_REL,
    OVERWORLD_LOG_ITEM_IDS,
    QUEST_ROOT_REL,
    SPAWN_EMI_ITEM_ALLOWLIST,
    STAGE_ROOT_REL,
    STAGE_RULES,
    VANILLA_COOKED_FOOD_IDS,
    VANILLA_RAW_FOOD_IDS,
    build_emi_item_snapshots,
    build_outputs,
    build_stage_rules,
    compare_outputs,
    stable_id,
)


EXPECTED_ROUTE = (
    "read_the_ground",
    "fallen_wood",
    "first_edge",
    "tool_not_a_rock",
    "fibers_of_life",
    "twist_and_bind",
    "food_from_land",
    "fire_by_design",
    "cooked_not_raw",
    "hungry_night",
    "hatchet",
    "first_tree",
)
EXPECTED_CHAPTERS = (
    "before_the_first_fire",
    "stone_and_edge",
    "fiber_and_food",
    "the_first_night",
    "wood_and_shelter",
)
EXPECTED_STAGE_ORDER = (*EARNED_STAGE_ORDER, FUTURE_STAGE_ID)
EXPECTED_STAGE_NAMES = (
    "Awakened",
    "Stone Knowledge",
    "Edge Knowledge",
    "Knife Knowledge",
    "Fiber Knowledge",
    "Twine Knowledge",
    "Food Knowledge",
    "Firecraft Knowledge",
    "Cooking Knowledge",
    "Night Knowledge",
    "Hatchet Knowledge",
    "Woodcraft Knowledge",
    "Controlled Heat Future",
)
EXPECTED_FOOD_TASKS = (
    "food_route_forage",
    "food_route_fish",
    "food_route_hunt",
)
EXPECTED_LOCK_MESSAGE = "The way forward is still hidden."
EXPECTED_EMI_SNAPSHOT_COUNTS = {
    "spawn": 4,
    "sbb:awakened": 4,
    "sbb:stone_knowledge": 5,
    "sbb:edge_knowledge": 6,
    "sbb:knife_knowledge": 7,
    "sbb:fiber_knowledge": 8,
    "sbb:twine_knowledge": 27,
    "sbb:food_knowledge": 29,
    "sbb:firecraft_knowledge": 34,
    "sbb:cooking_knowledge": 34,
    "sbb:night_knowledge": 36,
    "sbb:hatchet_knowledge": 37,
    "sbb:woodcraft_knowledge": 37,
    FUTURE_STAGE_ID: 67,
}
HEX_ID = re.compile(r"^[0-7][0-9A-F]{15}$")
RESOURCE_ID = re.compile(r"^[a-z0-9_.-]+:[a-z0-9_./-]+$")
SLUG = re.compile(r"^[a-z0-9]+(?:_[a-z0-9]+)*$")
RAW_ID_IN_COPY = re.compile(r"\b[a-z0-9_.-]+:[a-z0-9_./-]+\b")

KNOWN_PROVIDER_ITEM_IDS = frozenset(
    {
        "better_campfires:firewood",
        "butchercraft:meat_hook_item",
        "primitivestart:flint_hatchet",
        "primitivestart:flint_knife",
        "primitivestart:plant_fiber",
        "primitivestart:twine",
        "rocks:cobblestone_splitter",
        "simpleknapping:flint_axe_head",
        "simpleknapping:flint_knife_blade",
        *BUTCHERCRAFT_CARCASS_IDS,
        *BUTCHERCRAFT_RAW_FOOD_IDS,
        *BUTCHERCRAFT_COOKED_FOOD_IDS,
    }
)
KNOWN_PROVIDER_BLOCK_IDS = frozenset(
    {"butchercraft:meat_hook", *GROUND_ROCK_BLOCK_IDS, *GROUND_STICK_BLOCK_IDS}
)
PLACEHOLDER_ICON_IDS = frozenset(
    {
        "minecraft:barrier",
        "minecraft:knowledge_book",
        "minecraft:structure_void",
    }
)

# Each physical proof must be available before the stage that it grants.
MILESTONE_PROOF_RESOURCES: dict[str, set[str]] = {
    "sbb:awakened": set(),
    "sbb:stone_knowledge": {"minecraft:flint", "rocks:cobblestone_splitter"},
    "sbb:edge_knowledge": {"simpleknapping:flint_knife_blade"},
    "sbb:knife_knowledge": {"primitivestart:flint_knife"},
    "sbb:fiber_knowledge": {"primitivestart:plant_fiber"},
    "sbb:twine_knowledge": {"primitivestart:twine"},
    "sbb:food_knowledge": {
        "minecraft:apple",
        "minecraft:potato",
        "minecraft:fishing_rod",
        "butchercraft:cow_carcass",
    },
    "sbb:firecraft_knowledge": {"minecraft:campfire"},
    "sbb:cooking_knowledge": {"butchercraft:cooked_beef_ribs", "minecraft:baked_potato"},
    "sbb:night_knowledge": set(),
    "sbb:hatchet_knowledge": {"primitivestart:flint_hatchet"},
    "sbb:woodcraft_knowledge": {"minecraft:oak_log"},
    FUTURE_STAGE_ID: set(),
}

# Focused defense-in-depth assertions over the generated stage documents.
BYPASS_MATRIX: dict[str, tuple[tuple[str, str, str, str], ...]] = {
    "simple_knapping_blade": (
        ("sbb:stone_knowledge", "items", "locked", "id:simpleknapping:flint_knife_blade"),
        ("sbb:stone_knowledge", "recipes", "locked_items", "id:simpleknapping:flint_knife_blade"),
    ),
    "primitive_knife": (
        ("sbb:edge_knowledge", "items", "locked", "id:primitivestart:flint_knife"),
        ("sbb:edge_knowledge", "recipes", "locked_items", "id:primitivestart:flint_knife"),
    ),
    "knife_before_fiber": (
        ("sbb:knife_knowledge", "items", "locked", "id:primitivestart:plant_fiber"),
        ("sbb:knife_knowledge", "loot", "locked", "id:primitivestart:plant_fiber"),
    ),
    "primitive_twine": (
        ("sbb:fiber_knowledge", "items", "locked", "id:primitivestart:twine"),
        ("sbb:fiber_knowledge", "recipes", "locked_items", "id:primitivestart:twine"),
    ),
    "three_food_routes": (
        ("sbb:twine_knowledge", "items", "locked", "id:minecraft:apple"),
        ("sbb:twine_knowledge", "items", "locked", "id:minecraft:fishing_rod"),
        ("sbb:twine_knowledge", "items", "locked", "id:butchercraft:cow_carcass"),
        ("sbb:twine_knowledge", "items", "locked", "id:butchercraft:meat_hook_item"),
        ("sbb:twine_knowledge", "blocks", "locked", "id:butchercraft:meat_hook"),
    ),
    "campfire_construction": (
        ("sbb:food_knowledge", "items", "locked", "id:better_campfires:firewood"),
        ("sbb:food_knowledge", "items", "locked", "id:minecraft:campfire"),
        ("sbb:food_knowledge", "blocks", "locked", "id:minecraft:campfire"),
    ),
    "cooked_food": (
        ("sbb:firecraft_knowledge", "items", "locked", "id:butchercraft:cooked_beef_ribs"),
        ("sbb:firecraft_knowledge", "recipes", "locked_items", "id:butchercraft:cooked_beef_ribs"),
    ),
    "hatchet_then_logs": (
        ("sbb:night_knowledge", "items", "locked", "id:simpleknapping:flint_axe_head"),
        ("sbb:night_knowledge", "items", "locked", "id:primitivestart:flint_hatchet"),
        ("sbb:hatchet_knowledge", "items", "locked", "id:minecraft:oak_log"),
        ("sbb:hatchet_knowledge", "blocks", "locked", "tag:minecraft:logs"),
    ),
    "future_deny_by_default": (
        (FUTURE_STAGE_ID, "items", "locked", "all:*"),
        (FUTURE_STAGE_ID, "recipes", "locked_items", "all:*"),
        (FUTURE_STAGE_ID, "items", "locked", "id:minecraft:furnace"),
        (FUTURE_STAGE_ID, "blocks", "locked", "id:minecraft:furnace"),
        (FUTURE_STAGE_ID, "items", "locked", "id:minecraft:iron_ingot"),
        (FUTURE_STAGE_ID, "loot", "locked", "id:minecraft:raw_iron"),
    ),
}


class SnbtError(ValueError):
    pass


class SnbtParser:
    """Strict parser for the small SNBT subset emitted by the generator."""

    _number = re.compile(r"^[+-]?(?:\d+(?:\.\d*)?|\.\d+)(?:[bBsSlLfFdD])?$")

    def __init__(self, text: str, source: str):
        self.text = text
        self.source = source
        self.pos = 0

    def parse(self) -> Any:
        value = self._value()
        self._space()
        if self.pos != len(self.text):
            self._fail("trailing content")
        return value

    def _fail(self, message: str) -> None:
        line = self.text.count("\n", 0, self.pos) + 1
        raise SnbtError(f"{self.source}:{line}: {message}")

    def _space(self) -> None:
        while self.pos < len(self.text) and self.text[self.pos].isspace():
            self.pos += 1

    def _value(self) -> Any:
        self._space()
        if self.pos >= len(self.text):
            self._fail("expected value")
        if self.text[self.pos] == "{":
            return self._object()
        if self.text[self.pos] == "[":
            return self._array()
        if self.text[self.pos] == '"':
            return self._quoted()
        return self._bare()

    def _quoted(self) -> str:
        try:
            value, consumed = json.JSONDecoder().raw_decode(self.text[self.pos :])
        except json.JSONDecodeError as exc:
            self._fail(f"invalid quoted string: {exc.msg}")
        if not isinstance(value, str):
            self._fail("quoted value is not a string")
        self.pos += consumed
        return value

    def _key(self) -> str:
        self._space()
        if self.pos < len(self.text) and self.text[self.pos] == '"':
            return self._quoted()
        start = self.pos
        while self.pos < len(self.text) and self.text[self.pos] not in ": \t\r\n":
            self.pos += 1
        if self.pos == start:
            self._fail("expected object key")
        return self.text[start : self.pos]

    def _object(self) -> dict[str, Any]:
        self.pos += 1
        result: dict[str, Any] = {}
        while True:
            self._space()
            if self.pos >= len(self.text):
                self._fail("unterminated object")
            if self.text[self.pos] == "}":
                self.pos += 1
                return result
            key = self._key()
            self._space()
            if self.pos >= len(self.text) or self.text[self.pos] != ":":
                self._fail("expected ':' after object key")
            self.pos += 1
            if key in result:
                self._fail(f"duplicate object key {key!r}")
            result[key] = self._value()
            self._space()
            if self.pos < len(self.text) and self.text[self.pos] == ",":
                self.pos += 1

    def _array(self) -> list[Any]:
        self.pos += 1
        result: list[Any] = []
        while True:
            self._space()
            if self.pos >= len(self.text):
                self._fail("unterminated array")
            if self.text[self.pos] == "]":
                self.pos += 1
                return result
            result.append(self._value())
            self._space()
            if self.pos < len(self.text) and self.text[self.pos] == ",":
                self.pos += 1

    def _bare(self) -> Any:
        start = self.pos
        while self.pos < len(self.text) and self.text[self.pos] not in ",]} \t\r\n":
            self.pos += 1
        token = self.text[start : self.pos]
        if not token:
            self._fail("expected bare value")
        if token == "true":
            return True
        if token == "false":
            return False
        if self._number.fullmatch(token):
            suffix = token[-1].lower() if token[-1].isalpha() else ""
            raw = token[:-1] if suffix else token
            return float(raw) if "." in raw or suffix in {"f", "d"} else int(raw)
        return token


def parse_snbt(path: Path) -> Any:
    return SnbtParser(path.read_text(encoding="utf-8"), path.as_posix()).parse()


def _duplicates(values: Iterable[str]) -> set[str]:
    counts = Counter(values)
    return {value for value, count in counts.items() if count > 1}


def _graph_errors(graph: dict[str, set[str]], label: str) -> list[str]:
    errors: list[str] = []
    visiting: set[str] = set()
    visited: set[str] = set()

    def visit(node: str, path: list[str]) -> None:
        if node in visiting:
            errors.append(f"{label} cycle: " + " -> ".join(path + [node]))
            return
        if node in visited:
            return
        visiting.add(node)
        for dep in graph.get(node, set()):
            if dep not in graph:
                errors.append(f"{label} {node} references missing dependency {dep}")
            else:
                visit(dep, path + [node])
        visiting.remove(node)
        visited.add(node)

    for node in graph:
        visit(node, [])
    return errors


def _quest_tasks(quest: dict[str, Any]) -> list[dict[str, str]]:
    if quest.get("tasks"):
        return [dict(task) for task in quest["tasks"]]
    return [
        {
            "slug": quest["slug"],
            "criterion": "earned",
            "milestone": quest["milestone"],
            "icon": quest["icon"],
        }
    ]


def _all_icons(manifest: dict[str, Any], *, include_future: bool = False) -> set[str]:
    result = {chapter["icon"] for chapter in manifest["quest_chapters"]}
    for quest in manifest["quests"]:
        result.add(quest["icon"])
        result.update(task["icon"] for task in _quest_tasks(quest))
    result.update(
        stage["icon"]
        for stage in manifest["access_stages"]
        if include_future or stage["id"] != FUTURE_STAGE_ID
    )
    return result


def _contains_forbidden_key(value: Any, keys: set[str]) -> bool:
    if isinstance(value, dict):
        return bool(set(value) & keys) or any(_contains_forbidden_key(item, keys) for item in value.values())
    if isinstance(value, list):
        return any(_contains_forbidden_key(item, keys) for item in value)
    return False


def validate_manifest(manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    if manifest.get("schema_version") != 3:
        errors.append("manifest schema_version must be 3")
    if manifest.get("milestone_version") != "stone_age_v4_first_hour":
        errors.append("manifest milestone_version must identify the v0.0.4 first-hour route")

    chapters = manifest.get("quest_chapters", [])
    quests = manifest.get("quests", [])
    if not isinstance(chapters, list) or not isinstance(quests, list):
        return ["manifest chapters and quests must be lists"], {}
    chapter_slugs = tuple(chapter.get("slug") for chapter in chapters)
    quest_slugs = tuple(quest.get("slug") for quest in quests)
    if chapter_slugs != EXPECTED_CHAPTERS:
        errors.append(f"chapter route differs: {chapter_slugs!r}")
    if quest_slugs != EXPECTED_ROUTE:
        errors.append(f"required route differs: {quest_slugs!r}")
    if len(chapters) != 5:
        errors.append(f"the first-hour route must have exactly 5 chapters, found {len(chapters)}")
    if len(quests) != 12:
        errors.append(f"the first-hour route must have exactly 12 quests, found {len(quests)}")
    if _duplicates(quest_slugs):
        errors.append(f"duplicate quest slugs: {sorted(_duplicates(quest_slugs))}")

    placements = [placement.get("slug") for chapter in chapters for placement in chapter.get("quests", [])]
    if tuple(placements) != EXPECTED_ROUTE:
        errors.append(f"chapter placement order differs: {placements!r}")
    if _duplicates(placements) or set(placements) != set(quest_slugs):
        errors.append("every quest must be placed exactly once")
    if manifest.get("chapter", {}).get("root") != EXPECTED_ROUTE[0]:
        errors.append("read_the_ground must be the declared root")

    graph: dict[str, set[str]] = {}
    for index, quest in enumerate(quests):
        slug = quest.get("slug", "")
        if not SLUG.fullmatch(slug):
            errors.append(f"quest has invalid slug {slug!r}")
        expected_deps = [] if index == 0 else [EXPECTED_ROUTE[index - 1]]
        if quest.get("deps") != expected_deps:
            errors.append(f"{slug}: must depend only on its direct predecessor {expected_deps}")
        graph[slug] = set(quest.get("deps", []))
        if quest.get("kind") != "required":
            errors.append(f"{slug}: every visible first-hour quest must be required")
        for forbidden in ("optional", "invisible", "dependency_requirement"):
            if forbidden in quest:
                errors.append(f"{slug}: forbidden quest field {forbidden}")
        title = quest.get("title")
        description = quest.get("description")
        if not isinstance(title, str) or not 2 <= len(title.split()) <= 5 or title.endswith((".", "?", "!")):
            errors.append(f"{slug}: title must be a natural two-to-five-word label")
        if not isinstance(description, str) or not description:
            errors.append(f"{slug}: description must be one sentence")
        else:
            if len(description) > 160:
                errors.append(f"{slug}: description exceeds 160 characters")
            if description[-1:] != "." or sum(description.count(mark) for mark in ".!?") != 1:
                errors.append(f"{slug}: description must be exactly one declarative sentence")
            if "?" in description or RAW_ID_IN_COPY.search(description):
                errors.append(f"{slug}: description exposes a placeholder or registry identifier")
        icon = quest.get("icon", "")
        if not RESOURCE_ID.fullmatch(icon) or icon in PLACEHOLDER_ICON_IDS or icon.startswith("sbb_core:"):
            errors.append(f"{slug}: quest icon must be a current provider item, found {icon!r}")

    errors.extend(_graph_errors(graph, "quest graph"))
    roots = [slug for slug, deps in graph.items() if not deps]
    dependents = {dep for deps in graph.values() for dep in deps}
    leaves = [slug for slug in graph if slug not in dependents]
    if roots != ["read_the_ground"]:
        errors.append(f"quest graph must have one root read_the_ground, found {roots}")
    if leaves != ["first_tree"]:
        errors.append(f"quest graph must have sole leaf first_tree, found {leaves}")

    food = next((quest for quest in quests if quest.get("slug") == "food_from_land"), {})
    food_tasks = tuple(task.get("slug") for task in food.get("tasks", []))
    if food.get("one_completed") is not True or food_tasks != EXPECTED_FOOD_TASKS:
        errors.append("food_from_land must contain forage, fish, and hunt tasks with one_completed convergence")
    for quest in quests:
        if quest.get("slug") != "food_from_land" and (quest.get("one_completed") or quest.get("tasks")):
            errors.append(f"{quest.get('slug')}: only the food convergence may define alternative tasks")

    copy_contract = {
        "read_the_ground": ("Break low-profile", "loose rock", "flint"),
        "fallen_wood": ("Break low-profile sticks",),
        "first_edge": ("main hand", "offhand", "Simple Knapping"),
        "tool_not_a_rock": ("flint knife blade", "stick", "primitive knife"),
        "fibers_of_life": ("Primitive Start knife", "plant fiber"),
        "twist_and_bind": ("Primitive Start plant fiber", "twine"),
        "food_from_land": ("forage", "fishing rod", "carcass", "meat hook"),
        "fire_by_design": ("four large sticks", "flint in both hands"),
        "hungry_night": ("without a bed",),
        "first_tree": ("HT TreeChop", "whole trunk"),
    }
    by_slug = {quest["slug"]: quest for quest in quests}
    for slug, fragments in copy_contract.items():
        description = str(by_slug.get(slug, {}).get("description", ""))
        for fragment in fragments:
            if fragment not in description:
                errors.append(f"{slug}: description is missing exact mechanic copy {fragment!r}")

    stages = manifest.get("access_stages", [])
    stage_ids = tuple(stage.get("id") for stage in stages)
    stage_names = tuple(stage.get("name") for stage in stages)
    if stage_ids != EXPECTED_STAGE_ORDER:
        errors.append(f"access stage order differs: {stage_ids!r}")
    if stage_names != EXPECTED_STAGE_NAMES:
        errors.append(f"access stage display names differ: {stage_names!r}")
    stage_graph: dict[str, set[str]] = {}
    for index, stage in enumerate(stages):
        stage_id = stage.get("id", "")
        expected_deps = [] if index == 0 else [EXPECTED_STAGE_ORDER[index - 1]]
        if stage.get("depends") != expected_deps:
            errors.append(f"{stage_id}: stage must depend only on {expected_deps}")
        if stage.get("hidden") is not True:
            errors.append(f"{stage_id}: access stage must remain hidden")
        if stage_id == FUTURE_STAGE_ID:
            if stage.get("milestone") is not None:
                errors.append(f"{FUTURE_STAGE_ID}: future stage must never be granted by a milestone")
        elif not stage.get("milestone"):
            errors.append(f"{stage_id}: earned stage lacks a physical milestone")
        stage_graph[stage_id] = set(stage.get("depends", []))
    errors.extend(_graph_errors(stage_graph, "stage graph"))

    classification = manifest.get("registry_classification", {})
    if set(classification.get("spawn_visible_items", [])) != set(SPAWN_EMI_ITEM_ALLOWLIST):
        errors.append("manifest spawn-visible item classification differs from the exact sparse allowlist")
    if set(classification.get("spawn_world_blocks", [])) != set(GROUND_STICK_BLOCK_IDS | GROUND_ROCK_BLOCK_IDS):
        errors.append("manifest This Rocks ground-block classification differs from the exact opening set")
    if classification.get("intentional_world_story_visible") != []:
        errors.append("deleted SBB world-story blocks must not remain in the current registry classification")

    all_ids = [stable_id("quest", slug) for slug in quest_slugs]
    all_ids += [stable_id("chapter", slug) for slug in chapter_slugs]
    all_ids += [stable_id("task", task["slug"]) for quest in quests for task in _quest_tasks(quest)]
    if any(not HEX_ID.fullmatch(value) for value in all_ids) or _duplicates(all_ids):
        errors.append("stable FTB IDs must be unique positive 16-digit uppercase hex values")

    return errors, {
        "required_route": len(quests),
        "quest_chapters": len(chapters),
        "access_stages": len(stages),
        "root": roots[0] if len(roots) == 1 else None,
        "leaf": leaves[0] if len(leaves) == 1 else None,
    }


def validate_ftb_quests(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    root = repo / QUEST_ROOT_REL
    try:
        data = parse_snbt(root / "data.snbt")
        language = parse_snbt(root / "lang" / "en_us.snbt")
    except (OSError, SnbtError) as exc:
        return [f"FTB Quests parse failure: {exc}"], {}
    if data.get("version") != FTB_FILE_VERSION:
        errors.append(f"FTB Quests version must be {FTB_FILE_VERSION}")
    if data.get("default_quest_shape") != "rsquare" or data.get("show_lock_icons") is not False:
        errors.append("FTB global presentation must use squares with lock icons hidden")
    if data.get("lock_message") != EXPECTED_LOCK_MESSAGE:
        errors.append("FTB lock message differs")
    if data.get("default_autoclaim_rewards") != "disabled" or data.get("suppress_all_autoclaiming") is not True:
        errors.append("FTB reward policy must remain disabled")

    expected_chapter_paths = {
        root / "chapters" / f"{chapter['slug']}.snbt" for chapter in manifest["quest_chapters"]
    }
    actual_chapter_paths = set((root / "chapters").glob("*.snbt"))
    if actual_chapter_paths != expected_chapter_paths:
        errors.append(
            "FTB chapter files differ: "
            f"missing={sorted(path.name for path in expected_chapter_paths-actual_chapter_paths)} "
            f"extra={sorted(path.name for path in actual_chapter_paths-expected_chapter_paths)}"
        )

    quest_by_slug = {quest["slug"]: quest for quest in manifest["quests"]}
    quest_ids = {slug: stable_id("quest", slug) for slug in quest_by_slug}
    parsed_quests: dict[str, dict[str, Any]] = {}
    referenced_advancements: set[str] = set()
    for order_index, chapter in enumerate(manifest["quest_chapters"]):
        path = root / "chapters" / f"{chapter['slug']}.snbt"
        try:
            document = parse_snbt(path)
        except (OSError, SnbtError) as exc:
            errors.append(f"{path.name}: {exc}")
            continue
        for field, expected in (
            ("always_invisible", False),
            ("default_quest_shape", "rsquare"),
            ("hide_quest_details_until_startable", True),
            ("hide_quest_until_deps_complete", True),
            ("order_index", order_index),
        ):
            if document.get(field) != expected:
                errors.append(f"{path.name}: {field} must be {expected!r}")
        if document.get("icon", {}).get("id") != chapter["icon"]:
            errors.append(f"{path.name}: chapter icon differs")
        if _contains_forbidden_key(document, {"rewards", "command", "commands", "optional", "invisible"}):
            errors.append(f"{path.name}: contains rewards, commands, optional, or invisible content")
        placements = chapter["quests"]
        document_quests = document.get("quests", [])
        if len(document_quests) != len(placements):
            errors.append(f"{path.name}: quest count differs")
            continue
        for placement, parsed in zip(placements, document_quests):
            slug = placement["slug"]
            quest = quest_by_slug[slug]
            parsed_quests[slug] = parsed
            if parsed.get("id") != quest_ids[slug]:
                errors.append(f"{slug}: stable quest ID differs")
            if parsed.get("shape") != "rsquare" or parsed.get("hide_lock_icon") is not True:
                errors.append(f"{slug}: must be square with hide_lock_icon enabled")
            if parsed.get("icon", {}).get("id") != quest["icon"]:
                errors.append(f"{slug}: quest icon differs")
            expected_deps = [quest_ids[dep] for dep in quest["deps"]]
            if parsed.get("dependencies", []) != expected_deps:
                errors.append(f"{slug}: generated dependencies differ from direct predecessor")
            if parsed.get("one_completed", False) is not bool(quest.get("one_completed")):
                errors.append(f"{slug}: one_completed differs")
            tasks = parsed.get("tasks", [])
            expected_tasks = _quest_tasks(quest)
            if len(tasks) != len(expected_tasks):
                errors.append(f"{slug}: advancement task count differs")
                continue
            for parsed_task, expected_task in zip(tasks, expected_tasks):
                expected_advancement = "sbb_core:stone_age/" + expected_task["slug"]
                referenced_advancements.add(expected_advancement)
                if parsed_task != {
                    "id": stable_id("task", expected_task["slug"]),
                    "type": "advancement",
                    "icon": {"id": expected_task["icon"]},
                    "advancement": expected_advancement,
                    "criterion": expected_task["criterion"],
                }:
                    errors.append(f"{slug}: generated advancement task differs for {expected_task['slug']}")

    if tuple(parsed_quests) != EXPECTED_ROUTE:
        errors.append(f"FTB quest order differs: {tuple(parsed_quests)!r}")
    for chapter in manifest["quest_chapters"]:
        chapter_id = stable_id("chapter", chapter["slug"])
        if language.get(f"chapter.{chapter_id}.title") != chapter["title"]:
            errors.append(f"{chapter['slug']}: localized chapter title differs")
        if language.get(f"chapter.{chapter_id}.chapter_subtitle") != chapter["subtitle"]:
            errors.append(f"{chapter['slug']}: localized chapter subtitle differs")
    for quest in manifest["quests"]:
        quest_id = stable_id("quest", quest["slug"])
        if language.get(f"quest.{quest_id}.title") != quest["title"]:
            errors.append(f"{quest['slug']}: localized quest title differs")
        if language.get(f"quest.{quest_id}.quest_desc") != [quest["description"]]:
            errors.append(f"{quest['slug']}: localized description must be exactly one sentence")
    if "?" in json.dumps(language, ensure_ascii=False):
        errors.append("FTB language contains a question-mark placeholder")
    return errors, {
        "ftb_chapters": len(actual_chapter_paths),
        "ftb_quest_entries": len(parsed_quests),
        "ftb_required_route": len(parsed_quests),
        "referenced_advancements": sorted(referenced_advancements),
    }


def _selector(value: str) -> str:
    return value if value.startswith(("all:", "id:", "mod:", "tag:", "name:")) else "id:" + value


def _toml_rule_values(document: dict[str, Any], surface: str) -> set[str]:
    mapping = {
        "items": ("items", "locked"),
        "blocks": ("blocks", "locked"),
        "recipe_ids": ("recipes", "locked_ids"),
        "recipe_items": ("recipes", "locked_items"),
        "loot": ("loot", "locked"),
        "unlocks_items": ("unlocks", "items"),
    }
    section, field = mapping[surface]
    return set(document.get(section, {}).get(field, []))


def validate_stages(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    root = repo / STAGE_ROOT_REL
    expected_paths = {root / f"{stage['id'].split(':', 1)[1]}.toml" for stage in manifest["access_stages"]}
    actual_paths = set(root.glob("*.toml"))
    if actual_paths != expected_paths:
        errors.append(
            "stage files differ: "
            f"missing={sorted(path.name for path in expected_paths-actual_paths)} "
            f"extra={sorted(path.name for path in actual_paths-expected_paths)}"
        )
    documents: dict[str, dict[str, Any]] = {}
    for path in sorted(actual_paths):
        try:
            with path.open("rb") as stream:
                document = tomllib.load(stream)
        except (OSError, tomllib.TOMLDecodeError) as exc:
            errors.append(f"{path.name}: TOML parse failure: {exc}")
            continue
        stage_id = document.get("stage", {}).get("id")
        if stage_id:
            documents[stage_id] = document

    expected_rules = build_stage_rules(manifest)
    stage_by_id = {stage["id"]: stage for stage in manifest["access_stages"]}
    if set(documents) != set(EXPECTED_STAGE_ORDER):
        errors.append(f"parsed stage IDs differ: {sorted(set(documents) ^ set(EXPECTED_STAGE_ORDER))}")
    for stage_id, stage in stage_by_id.items():
        document = documents.get(stage_id, {})
        stage_doc = document.get("stage", {})
        if stage_doc.get("display_name") != stage["name"] or stage_doc.get("icon") != stage["icon"]:
            errors.append(f"{stage_id}: display name or icon differs")
        if stage_doc.get("hidden") is not True or stage_doc.get("dependency", []) != stage["depends"]:
            errors.append(f"{stage_id}: hidden state or dependency differs")
        display = document.get("display", {})
        if any(display.get(key) is not False for key in (
            "display_as_unknown_item",
            "obscure_icon",
            "show_tooltip",
            "show_description_on_tooltip",
        )):
            errors.append(f"{stage_id}: placeholder/tooltip display must remain disabled")
        for surface in ("items", "blocks", "recipe_ids", "recipe_items", "loot", "unlocks_items"):
            expected = {_selector(value) for value in expected_rules[stage_id].get(surface, [])}
            actual = _toml_rule_values(document, surface)
            if actual != expected:
                errors.append(
                    f"{stage_id}: {surface} differs: missing={sorted(expected-actual)} extra={sorted(actual-expected)}"
                )
        if set(document.get("unlocks", {})) - {"items"}:
            errors.append(f"{stage_id}: namespace/mod unlock carve-outs are forbidden")

    for stage_id, rules in expected_rules.items():
        locked = {
            value
            for surface in ("items", "blocks", "recipe_ids", "recipe_items", "loot")
            for value in rules.get(surface, [])
        }
        overlap = locked & MILESTONE_PROOF_RESOURCES[stage_id]
        if overlap:
            errors.append(f"{stage_id}: self-locks its physical proof {sorted(overlap)}")

    matrix_assertions = 0
    for label, assertions in BYPASS_MATRIX.items():
        for stage_id, section, field, selector in assertions:
            matrix_assertions += 1
            values = documents.get(stage_id, {}).get(section, {}).get(field, [])
            if selector not in values:
                errors.append(f"bypass matrix {label}: missing {stage_id} [{section}].{field} {selector}")

    future = documents.get(FUTURE_STAGE_ID, {})
    future_unlocks = set(future.get("unlocks", {}).get("items", []))
    if any(value.startswith("id:sbb_core:") for value in future_unlocks):
        errors.append("future deny-by-default stage must not carve out any SBB item")
    if "all:*" not in future.get("items", {}).get("locked", []):
        errors.append("future stage must deny all non-current items")
    if "all:*" not in future.get("recipes", {}).get("locked_items", []):
        errors.append("future stage must deny all non-current recipe outputs")
    future_blocks = set(future.get("blocks", {}).get("locked", []))
    for stage_id, document in documents.items():
        for section in ("items", "blocks", "recipes", "loot", "unlocks"):
            for values in document.get(section, {}).values():
                if isinstance(values, list) and any("sbb_core:" in value for value in values):
                    errors.append(f"{stage_id}: deleted SBB registry selector remains in [{section}]")
    all_block_locks = {
        value
        for document in documents.values()
        for value in document.get("blocks", {}).get("locked", [])
    }
    opening_blocks = GROUND_STICK_BLOCK_IDS | GROUND_ROCK_BLOCK_IDS
    leaked_opening_locks = {_selector(value) for value in opening_blocks} & all_block_locks
    if leaked_opening_locks:
        errors.append(f"This Rocks opening blocks are prematurely locked: {sorted(leaked_opening_locks)}")

    return errors, {
        "stage_files": len(actual_paths),
        "parsed_stage_ids": len(documents),
        "bypass_assertions": matrix_assertions,
    }


def validate_advancements(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    expected_tasks = {
        task["slug"]: task for quest in manifest["quests"] for task in _quest_tasks(quest)
    }
    root = repo / ADVANCEMENT_ROOT_REL
    expected_paths = {root / f"{slug}.json" for slug in expected_tasks}
    actual_paths = set(root.glob("*.json"))
    if actual_paths != expected_paths:
        errors.append(
            "hidden advancement files differ: "
            f"missing={sorted(path.name for path in expected_paths-actual_paths)} "
            f"extra={sorted(path.name for path in actual_paths-expected_paths)}"
        )
    for slug, task in expected_tasks.items():
        path = root / f"{slug}.json"
        try:
            document = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as exc:
            errors.append(f"{slug}: advancement parse failure: {exc}")
            continue
        if set(document) != {"criteria", "requirements"}:
            errors.append(f"{slug}: hidden advancement must contain only criteria and requirements")
        criterion = task["criterion"]
        if document.get("criteria") != {
            criterion: {
                "trigger": "sbb_core:milestone",
                "conditions": {"milestone": task["milestone"]},
            }
        }:
            errors.append(f"{slug}: milestone criterion differs")
        if document.get("requirements") != [[criterion]]:
            errors.append(f"{slug}: advancement requirements differ")
        if _contains_forbidden_key(document, {"display", "rewards", "command", "commands"}):
            errors.append(f"{slug}: hidden advancement exposes display or reward content")
    return errors, {"hidden_advancements": len(actual_paths)}


def _registered_names(path: Path, patterns: tuple[str, ...]) -> set[str]:
    text = path.read_text(encoding="utf-8")
    names: set[str] = set()
    for pattern in patterns:
        names.update(re.findall(pattern, text))
    return names


def validate_registry_and_emi(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    rules = build_stage_rules(manifest)
    current_icons = _all_icons(manifest)
    for resource_id in current_icons:
        namespace = resource_id.split(":", 1)[0]
        if namespace in {"rocks", "simpleknapping", "primitivestart", "better_campfires", "butchercraft"}:
            if resource_id not in KNOWN_PROVIDER_ITEM_IDS:
                errors.append(f"unresolved provider item reference: {resource_id}")

    for stage_rules in rules.values():
        for surface in ("items", "recipe_items", "loot"):
            for selector in stage_rules.get(surface, []):
                if selector.startswith(("all:", "mod:", "tag:")):
                    continue
                namespace = selector.split(":", 1)[0]
                if namespace in {"rocks", "simpleknapping", "primitivestart", "better_campfires", "butchercraft"}:
                    if selector not in KNOWN_PROVIDER_ITEM_IDS:
                        errors.append(f"unresolved provider item reference: {selector}")
        for selector in stage_rules.get("blocks", []):
            if selector.startswith(("all:", "mod:", "tag:")) or selector.startswith(("minecraft:", "sbb_core:")):
                continue
            if selector not in KNOWN_PROVIDER_BLOCK_IDS:
                errors.append(f"unresolved provider block reference: {selector}")

    sbb_blocks_path = repo / "core/sbb_core/src/main/java/dev/sbb/core/registry/SbbBlocks.java"
    registered_blocks = (
        _registered_names(
            sbb_blocks_path,
            (r'BLOCKS\.register\("([a-z0-9_]+)"', r'groundResource\("([a-z0-9_]+)"'),
        )
        if sbb_blocks_path.is_file()
        else set()
    )
    if registered_blocks:
        errors.append(f"provider-owned route must have zero current SBB blocks, found {sorted(registered_blocks)}")

    sbb_items_path = repo / "core/sbb_core/src/main/java/dev/sbb/core/registry/SbbItems.java"
    registered_items = (
        _registered_names(
            sbb_items_path,
            (
                r'\bsimple\("([a-z0-9_]+)"',
                r'ITEMS\.register\("([a-z0-9_]+)"',
                r'ITEMS\.registerSimpleItem\("([a-z0-9_]+)"',
            ),
        )
        if sbb_items_path.is_file()
        else set()
    )
    if registered_items:
        errors.append(f"provider-owned route must have zero current SBB items, found {sorted(registered_items)}")
    future_rules = rules[FUTURE_STAGE_ID]
    if "all:*" not in future_rules.get("items", []) or any(
        value.startswith("sbb_core:") for value in future_rules.get("unlocks_items", [])
    ):
        errors.append("every registered SBB item must remain hidden behind the never-granted future stage")
    if any(icon.startswith("sbb_core:") for icon in current_icons):
        errors.append("active quest, chapter, and earned-stage icons must not expose SBB content")

    snapshots = build_emi_item_snapshots(manifest, rules)
    if set(snapshots["spawn"]["visible_items"]) != set(SPAWN_EMI_ITEM_ALLOWLIST):
        errors.append("spawn EMI snapshot is not the exact four-item sparse allowlist")
    previous = set(snapshots["spawn"]["visible_items"])
    for stage_id in EARNED_STAGE_ORDER:
        current = set(snapshots[stage_id]["visible_items"])
        if not previous <= current:
            errors.append(f"{stage_id}: EMI snapshot is not monotonic")
        previous = current
    snapshot_counts = {
        state: snapshot["visible_entry_count"] for state, snapshot in snapshots.items()
    }
    if snapshot_counts != EXPECTED_EMI_SNAPSHOT_COUNTS:
        errors.append(f"EMI snapshot counts differ: {snapshot_counts}")
    if manifest["access_stages"][-1].get("milestone") is not None:
        errors.append("controlled_heat_future must remain absent from the earned route")

    quest_icon_state = {
        "read_the_ground": "spawn",
        "fallen_wood": "sbb:stone_knowledge",
        "first_edge": "sbb:stone_knowledge",
        "tool_not_a_rock": "sbb:edge_knowledge",
        "fibers_of_life": "sbb:knife_knowledge",
        "twist_and_bind": "sbb:fiber_knowledge",
        "food_from_land": "sbb:twine_knowledge",
        "fire_by_design": "sbb:food_knowledge",
        "cooked_not_raw": "sbb:firecraft_knowledge",
        "hungry_night": "sbb:cooking_knowledge",
        "hatchet": "sbb:night_knowledge",
        "first_tree": "sbb:hatchet_knowledge",
    }
    quest_by_slug = {quest["slug"]: quest for quest in manifest["quests"]}
    for slug, state in quest_icon_state.items():
        if quest_by_slug[slug]["icon"] not in snapshots[state]["visible_items"]:
            errors.append(f"{slug}: current quest icon is hidden in EMI state {state}")
    chapter_icon_state = {
        "before_the_first_fire": "spawn",
        "stone_and_edge": "sbb:stone_knowledge",
        "fiber_and_food": "sbb:knife_knowledge",
        "the_first_night": "sbb:food_knowledge",
        "wood_and_shelter": "sbb:night_knowledge",
    }
    chapters = {chapter["slug"]: chapter for chapter in manifest["quest_chapters"]}
    for slug, state in chapter_icon_state.items():
        if chapters[slug]["icon"] not in snapshots[state]["visible_items"]:
            errors.append(f"{slug}: current chapter icon is hidden in EMI state {state}")

    try:
        with (repo / "pack/config/progressivestages/progressivestages.toml").open("rb") as stream:
            config = tomllib.load(stream)
    except (OSError, tomllib.TOMLDecodeError) as exc:
        errors.append(f"ProgressiveStages config parse failure: {exc}")
        config = {}
    emi = config.get("emi", {})
    if emi.get("enabled") is not True or emi.get("show_locked_recipes") is not False:
        errors.append("ProgressiveStages EMI integration must live-hide locked entries")
    if any(emi.get(key) is not False for key in ("show_lock_icon", "show_highlight", "show_tooltip")):
        errors.append("EMI must not show lock placeholders, highlights, or internal tooltips")

    fluid_path = repo / EMI_HIDDEN_FLUID_TAG_REL
    try:
        fluid_tag = json.loads(fluid_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"EMI hidden-fluid tag parse failure: {exc}")
        fluid_tag = {}
    if fluid_tag != {"replace": False, "values": sorted(EMI_PERMANENTLY_HIDDEN_FLUID_IDS)}:
        errors.append("EMI source-fluid presentation tag differs")

    item_path = repo / EMI_HIDDEN_ITEM_TAG_REL
    try:
        item_tag = json.loads(item_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(f"EMI hidden-item tag parse failure: {exc}")
        item_tag = {}
    if item_tag != {"replace": False, "values": sorted(EMI_PERMANENTLY_HIDDEN_ITEM_IDS)}:
        errors.append("EMI incidental-variant presentation tag differs")

    return errors, {
        "sbb_registered_items_hidden": len(registered_items),
        "sbb_registered_blocks_classified": len(registered_blocks),
        "emi_spawn_allowlist_count": len(snapshots["spawn"]["visible_items"]),
        "emi_entry_snapshot_counts": {
            state: snapshot["visible_entry_count"] for state, snapshot in snapshots.items()
        },
        "emi_current_slice_item_count": snapshots["sbb:woodcraft_knowledge"]["visible_item_count"],
        "emi_permanently_hidden_fluid_entries": len(EMI_PERMANENTLY_HIDDEN_FLUID_IDS),
        "emi_permanently_hidden_item_entries": len(EMI_PERMANENTLY_HIDDEN_ITEM_IDS),
    }


def validate(repo: Path, manifest_path: Path | None = None) -> tuple[list[str], dict[str, Any]]:
    manifest_path = manifest_path or repo / MANIFEST_REL
    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        return [f"manifest parse failure: {exc}"], {"status": "FAIL"}
    errors: list[str] = []
    summary: dict[str, Any] = {
        "manifest": manifest_path.relative_to(repo).as_posix(),
        "runtime_boundary": "static_only_owner_client_route_acceptance_required",
    }
    for validator in (
        validate_manifest,
        lambda value: validate_ftb_quests(repo, value),
        lambda value: validate_stages(repo, value),
        lambda value: validate_advancements(repo, value),
        lambda value: validate_registry_and_emi(repo, value),
    ):
        found_errors, found_summary = validator(manifest)
        errors.extend(found_errors)
        summary.update(found_summary)
    expected_outputs = build_outputs(repo, manifest_path)
    deterministic_errors = compare_outputs(repo, expected_outputs)
    errors.extend(deterministic_errors)
    summary["generated_files"] = len(expected_outputs)
    summary["generated_parity"] = not deterministic_errors
    summary["earned_access_stages"] = len(EARNED_STAGE_ORDER)
    summary["status"] = "PASS" if not errors else "FAIL"
    return errors, summary


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--manifest", type=Path)
    parser.add_argument("--report", type=Path, help="write the validation result as JSON")
    parser.add_argument("--json", action="store_true", help="print machine-readable result")
    args = parser.parse_args(argv)
    repo = args.repo.resolve()
    manifest_path = args.manifest.resolve() if args.manifest else repo / MANIFEST_REL
    try:
        errors, summary = validate(repo, manifest_path)
    except (KeyError, TypeError, ValueError) as exc:
        errors, summary = [f"validator could not interpret content: {exc}"], {"status": "FAIL"}
    report = {**summary, "errors": errors}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if args.json:
        print(json.dumps(report, indent=2, sort_keys=True))
    else:
        if errors:
            for error in errors:
                print(f"ERROR: {error}", file=sys.stderr)
        print(json.dumps(summary, indent=2, sort_keys=True))
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
