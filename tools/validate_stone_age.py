#!/usr/bin/env python3
"""Statically validate the generated Stone Age progression candidate.

This validator checks the authored manifest, the exact generated FTB Quests
SNBT, the hidden physical-milestone advancements, and ProgressiveStages TOML.
It does not launch Minecraft and therefore does not claim runtime behavior.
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
    EMI_HIDDEN_FLUID_TAG_REL,
    EMI_PERMANENTLY_HIDDEN_FLUID_IDS,
    ENCRYPTED_STAGES,
    FUTURE_STAGE_ID,
    FIBER_PLANT_NATURAL_DROP_IDS,
    FTB_FILE_VERSION,
    MANIFEST_REL,
    OVERWORLD_LOG_ITEM_IDS,
    PIT_KILN_EARTH_ITEM_IDS,
    QUEST_ROOT_REL,
    QUEST_SHAPES,
    SPAWN_EMI_ITEM_ALLOWLIST,
    STAGE_ROOT_REL,
    STAGE_RULES,
    build_emi_item_snapshots,
    build_stage_rules,
    build_outputs,
    compare_outputs,
    stable_id,
)


EXPECTED_COUNTS = {"required": 36, "optional": 14, "mastery": 6, "story": 5}
HEX_ID = re.compile(r"^[0-7][0-9A-F]{15}$")
RESOURCE_ID = re.compile(r"^[a-z0-9_.-]+:[a-z0-9_./-]+$")
SLUG = re.compile(r"^[a-z0-9]+(?:_[a-z0-9]+)*$")
STAGE_ID = re.compile(r"^sbb:[a-z0-9]+(?:_[a-z0-9]+)*$")
CORE_LANG_REL = Path("core/sbb_core/src/main/resources/assets/sbb_core/lang/en_us.json")
PLAYER_COPY_MAX_CHARS = 160
PLAYER_COPY_TITLE_WORDS = re.compile(r"[A-Za-z0-9]+(?:[’'-][A-Za-z0-9]+)*")
PLAYER_COPY_RAW_ID = re.compile(r"\b[a-z0-9_.-]+:[a-z0-9_./-]+\b|\b[a-z]+(?:_[a-z0-9]+)+\b")
PLAYER_COPY_FORBIDDEN_HEADING = re.compile(
    r"^\s*(?:problem|action|unlock|implementation|capability|token|projection)\s*:",
    re.IGNORECASE,
)
PLAYER_COPY_FORBIDDEN_VOCABULARY = re.compile(
    r"\b(?:authored|validation|proof|bypass(?:ed|es|ing)?|access tokens?|raw ids?|"
    r"progression|visible[- ]state|implementation|capability|projection|token|"
    r"registry ids?|milestones?|admitted|bounded|size[- ]scaled)\b",
    re.IGNORECASE,
)
EXPECTED_LOCK_MESSAGE = "The way forward is still hidden."
EXPECTED_CORE_FORMAT_ARGUMENTS = {
    "message.sbb_core.knapping.strike": 2,
    "message.sbb_core.felling.invalid_tree": 2,
    "message.sbb_core.felling.started": 3,
    "message.sbb_core.felling.progress": 2,
    "message.sbb_core.felling.complete": 1,
    "message.sbb_core.stump.progress": 2,
    "message.sbb_core.vessel.needs_batch": 1,
    "message.sbb_core.vessel.needs_preservation": 1,
    "message.sbb_core.ruin.first_layer": 3,
}


# This is the source-level registry spelling contract for generated references.
# Some entries are deliberately planned by the milestone and may not exist in
# SbbItems/SbbBlocks until the parallel core implementation lands; those are
# reported separately instead of being misrepresented as runtime-confirmed.
SBB_REGISTRY_CONTRACT = {
    "bark",
    "bedroll",
    "carcass",
    "casting_mold",
    "clay_lump",
    "cooked_meat",
    "copper_bead",
    "copper_sample",
    "cordage",
    "dried_meat",
    "fallen_branch",
    "field_journal",
    "firestarter",
    "firewood",
    "fired_crucible",
    "fired_vessel",
    "fish_trap",
    "hafted_knife",
    "handstone",
    "high_heat_kiln",
    "knapping_surface",
    "loose_flint",
    "loose_stone",
    "pit_kiln",
    "plant_fiber",
    "prepared_copper",
    "prepared_fish",
    "prepared_roots",
    "primitive_axe",
    "processing_stump",
    "raw_cut_meat",
    "roasted_roots",
    "sharp_flake",
    "stone_adze",
    "stone_hammer",
    "treated_hide",
    "unfired_crucible",
    "unfired_mold",
    "unfired_vessel",
    "wild_roots",
    "wood_billet",
    "woven_basket",
}

EXPECTED_STAGE_CLASSIFICATIONS = {
    "sbb_core:prepared_roots": ("item", "sbb:knife_knowledge", frozenset({"items"})),
    "sbb_core:roasted_roots": (
        "item",
        "sbb:hearth_knowledge",
        frozenset({"items", "recipe_items"}),
    ),
    "sbb_core:unfired_mold": (
        "item",
        "sbb:copperwork_knowledge",
        frozenset({"items", "recipe_items"}),
    ),
}
EXPECTED_INTENTIONAL_WORLD_STORY_VISIBLE = {"sbb_core:sealed_hearth_marker": "block"}


# A proof resource must be available before the stage whose physical milestone
# it proves.  This explicit table makes accidental micro-stage self-locks fail
# closed during generation review.
MILESTONE_PROOF_RESOURCES: dict[str, set[str]] = {
    "sbb:awakened": set(),
    "sbb:stone_knowledge": {"sbb_core:loose_stone"},
    "sbb:fiber_knowledge": {"sbb_core:plant_fiber"},
    "sbb:edge_knowledge": {"sbb_core:sharp_flake"},
    "sbb:knife_knowledge": {"sbb_core:hafted_knife"},
    "sbb:food_knowledge": {"sbb_core:prepared_fish", "sbb_core:raw_cut_meat", "sbb_core:wild_roots"},
    "sbb:hearth_knowledge": {"minecraft:campfire"},
    "sbb:night_knowledge": set(),
    "sbb:woodcraft_knowledge": {"minecraft:oak_log"},
    "sbb:stone_tool_knowledge": {"sbb_core:wood_billet"},
    "sbb:clay_knowledge": {"sbb_core:handstone"},
    "sbb:pottery_knowledge": {"sbb_core:pit_kiln"},
    "sbb:settlement_knowledge": {"sbb_core:fish_trap", "sbb_core:fired_vessel"},
    "sbb:charcoal_knowledge": {"sbb_core:pit_kiln"},
    "sbb:prospecting_knowledge": {"sbb_core:high_heat_kiln"},
    "sbb:copperwork_knowledge": {"sbb_core:prepared_copper"},
    "sbb:age_1_dawn": {"sbb_core:copper_bead"},
    "sbb:controlled_heat_future": set(),
}


# Required defense-in-depth checks.  Each tuple is stage, TOML section, field,
# exact resource.  The matrix covers crafting, use/pickup, block interaction,
# loot transfer, future heat, concealment, and multi-prerequisite hafting.
BYPASS_MATRIX: dict[str, tuple[tuple[str, str, str, str], ...]] = {
    "knapping_work_surface": (
        ("sbb:stone_knowledge", "items", "locked", "id:sbb_core:loose_flint"),
        ("sbb:stone_knowledge", "blocks", "locked", "id:sbb_core:knapping_surface"),
    ),
    "hafting_requires_edge_and_fiber": (
        ("sbb:edge_knowledge", "items", "locked", "id:sbb_core:hafted_knife"),
        ("sbb:fiber_knowledge", "items", "locked", "id:sbb_core:hafted_knife"),
        ("sbb:edge_knowledge", "recipes", "locked_items", "id:sbb_core:primitive_axe"),
        ("sbb:fiber_knowledge", "recipes", "locked_items", "id:sbb_core:primitive_axe"),
    ),
    "butchery_pickup_and_loot": (
        ("sbb:knife_knowledge", "items", "locked", "id:sbb_core:carcass"),
        ("sbb:knife_knowledge", "loot", "locked", "id:sbb_core:carcass"),
        ("sbb:knife_knowledge", "blocks", "locked", "id:sbb_core:fish_trap"),
    ),
    "forage_preparation": (
        ("sbb:knife_knowledge", "items", "locked", "id:sbb_core:prepared_roots"),
    ),
    "butchery_tannery_adapter": (
        ("sbb:knife_knowledge", "items", "locked", "id:butchercraft:meat_hook_item"),
        ("sbb:knife_knowledge", "blocks", "locked", "id:butchercraft:meat_hook"),
        ("sbb:knife_knowledge", "items", "locked", "id:butchercrafttannery:raw_hide"),
        ("sbb:pottery_knowledge", "items", "locked", "id:butchercrafttannery:tanning_rack"),
        ("sbb:pottery_knowledge", "blocks", "locked", "id:butchercrafttannery:tanning_rack"),
        ("sbb:pottery_knowledge", "items", "locked", "id:minecraft:leather"),
        ("sbb:pottery_knowledge", "items", "locked", "id:sbb_core:treated_hide"),
        ("sbb:pottery_knowledge", "recipes", "locked_items", "id:sbb_core:treated_hide"),
        ("sbb:controlled_heat_future", "items", "locked", "mod:butchercraft"),
        ("sbb:controlled_heat_future", "items", "locked", "mod:butchercrafttannery"),
        ("sbb:controlled_heat_future", "items", "always_unlocked", "id:butchercraft:meat_hook_item"),
        ("sbb:controlled_heat_future", "blocks", "always_unlocked", "id:butchercrafttannery:tanning_rack"),
    ),
    "designed_hearth": (
        ("sbb:food_knowledge", "items", "locked", "id:minecraft:campfire"),
        ("sbb:food_knowledge", "blocks", "locked", "id:minecraft:campfire"),
        ("sbb:food_knowledge", "recipes", "locked_items", "id:minecraft:campfire"),
        ("sbb:hearth_knowledge", "items", "locked", "id:sbb_core:roasted_roots"),
        ("sbb:hearth_knowledge", "recipes", "locked_items", "id:sbb_core:roasted_roots"),
    ),
    "wood_processing": (
        ("sbb:woodcraft_knowledge", "blocks", "locked", "id:sbb_core:processing_stump"),
        ("sbb:woodcraft_knowledge", "recipes", "locked_items", "id:sbb_core:wood_billet"),
    ),
    "stone_tools": (
        ("sbb:stone_tool_knowledge", "items", "locked", "id:sbb_core:stone_hammer"),
        ("sbb:stone_tool_knowledge", "recipes", "locked_items", "id:sbb_core:handstone"),
    ),
    "pottery": (
        ("sbb:clay_knowledge", "items", "locked", "id:sbb_core:unfired_vessel"),
        ("sbb:pottery_knowledge", "items", "locked", "id:sbb_core:fired_vessel"),
    ),
    "proper_sleep": (
        ("sbb:settlement_knowledge", "items", "locked", "id:minecraft:white_bed"),
        ("sbb:settlement_knowledge", "blocks", "locked", "id:minecraft:white_bed"),
        ("sbb:settlement_knowledge", "recipes", "locked_items", "id:minecraft:white_bed"),
    ),
    "charcoal_high_heat": (
        ("sbb:charcoal_knowledge", "items", "locked", "id:minecraft:charcoal"),
        ("sbb:charcoal_knowledge", "loot", "locked", "id:minecraft:charcoal"),
        ("sbb:charcoal_knowledge", "blocks", "locked", "id:sbb_core:high_heat_kiln"),
    ),
    "copper_concealment": (
        ("sbb:prospecting_knowledge", "items", "locked", "id:sbb_core:copper_sample"),
        ("sbb:prospecting_knowledge", "blocks", "locked", "id:minecraft:copper_ore"),
        ("sbb:prospecting_knowledge", "loot", "locked", "id:sbb_core:copper_sample"),
    ),
    "primitive_casting": (
        ("sbb:copperwork_knowledge", "items", "locked", "id:sbb_core:fired_crucible"),
        ("sbb:copperwork_knowledge", "recipes", "locked_items", "id:sbb_core:casting_mold"),
        ("sbb:copperwork_knowledge", "items", "locked", "id:sbb_core:unfired_mold"),
        ("sbb:copperwork_knowledge", "recipes", "locked_items", "id:sbb_core:unfired_mold"),
    ),
    "future_furnace_and_iron": (
        ("sbb:controlled_heat_future", "items", "locked", "id:minecraft:furnace"),
        ("sbb:controlled_heat_future", "blocks", "locked", "id:minecraft:furnace"),
        ("sbb:controlled_heat_future", "recipes", "locked_items", "id:minecraft:furnace"),
        ("sbb:controlled_heat_future", "items", "locked", "id:minecraft:iron_ingot"),
        ("sbb:controlled_heat_future", "blocks", "locked", "id:minecraft:iron_ore"),
        ("sbb:controlled_heat_future", "loot", "locked", "id:minecraft:raw_iron"),
    ),
    "emi_deny_by_default_and_current_slice_carveout": (
        ("sbb:controlled_heat_future", "items", "locked", "all:*"),
        ("sbb:controlled_heat_future", "unlocks", "mods", "mod:sbb_core"),
        ("sbb:controlled_heat_future", "unlocks", "items", "id:ftbquests:book"),
        ("sbb:controlled_heat_future", "unlocks", "items", "id:minecraft:stick"),
        ("sbb:controlled_heat_future", "unlocks", "items", "id:minecraft:oak_log"),
        ("sbb:stone_knowledge", "items", "locked", "id:sbb_core:sharp_flake"),
        ("sbb:fiber_knowledge", "items", "locked", "id:sbb_core:field_journal"),
        ("sbb:woodcraft_knowledge", "items", "locked", "id:sbb_core:field_journal"),
        ("sbb:woodcraft_knowledge", "recipes", "locked_ids", "id:sbb_core:field_journal"),
        ("sbb:fiber_knowledge", "items", "locked", "tag:minecraft:logs_that_burn"),
        ("sbb:edge_knowledge", "items", "locked", "tag:minecraft:logs_that_burn"),
        ("sbb:knife_knowledge", "items", "locked", "id:minecraft:cod"),
        ("sbb:night_knowledge", "items", "locked", "id:sbb_core:bedroll"),
        ("sbb:stone_tool_knowledge", "items", "locked", "id:minecraft:gravel"),
        ("sbb:clay_knowledge", "items", "locked", "id:minecraft:dirt"),
        ("sbb:clay_knowledge", "items", "locked", "id:minecraft:clay"),
        ("sbb:settlement_knowledge", "items", "locked", "id:minecraft:oak_planks"),
        ("sbb:settlement_knowledge", "items", "locked", "id:minecraft:crafting_table"),
        ("sbb:settlement_knowledge", "recipes", "locked_items", "id:minecraft:oak_planks"),
        ("sbb:settlement_knowledge", "recipes", "locked_items", "id:minecraft:crafting_table"),
    ),
}


class SnbtError(ValueError):
    pass


class SnbtParser:
    """Small strict parser for the dependency-free SNBT subset we generate."""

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
        char = self.text[self.pos]
        if char == "{":
            return self._object()
        if char == "[":
            return self._array()
        if char == '"':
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
    seen: set[str] = set()
    duplicates: set[str] = set()
    for value in values:
        if value in seen:
            duplicates.add(value)
        seen.add(value)
    return duplicates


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


def _ancestors(node: str, graph: dict[str, set[str]]) -> set[str]:
    result: set[str] = set()
    pending = list(graph.get(node, set()))
    while pending:
        dep = pending.pop()
        if dep not in result:
            result.add(dep)
            pending.extend(graph.get(dep, set()))
    return result


def _player_copy_errors(
    label: str,
    value: Any,
    *,
    sentence: bool = False,
    quest_title: bool = False,
) -> list[str]:
    if not isinstance(value, str) or not value.strip():
        return [f"{label}: player copy is empty or not a string"]
    text = value.strip()
    errors: list[str] = []
    if value != text:
        errors.append(f"{label}: player copy has leading or trailing whitespace")
    if len(text) > PLAYER_COPY_MAX_CHARS:
        errors.append(
            f"{label}: player copy is {len(text)} characters; maximum is {PLAYER_COPY_MAX_CHARS}"
        )
    if text[0].isalpha() and not text[0].isupper():
        errors.append(f"{label}: player copy must begin with a capital letter")
    if sentence and text[-1] not in ".!?":
        errors.append(f"{label}: player-facing sentence has no closing punctuation")
    if quest_title:
        word_count = len(PLAYER_COPY_TITLE_WORDS.findall(text))
        if not 2 <= word_count <= 5:
            errors.append(f"{label}: quest title must contain two to five words, found {word_count}")
        if text[-1] in ".!?;:":
            errors.append(f"{label}: quest title ends with sentence punctuation")
    if PLAYER_COPY_FORBIDDEN_HEADING.search(text):
        errors.append(f"{label}: player copy begins with a forbidden template heading")
    match = PLAYER_COPY_FORBIDDEN_VOCABULARY.search(text)
    if match:
        errors.append(f"{label}: player copy exposes implementation vocabulary {match.group(0)!r}")
    match = PLAYER_COPY_RAW_ID.search(text)
    if match:
        errors.append(f"{label}: player copy exposes an internal identifier {match.group(0)!r}")
    if "Bare hands cannot work a trunk.".lower() in text.lower():
        errors.append(f"{label}: player copy contains the rejected tree-denial sentence")
    return errors


def validate_manifest_player_copy(manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    checked: list[tuple[str, str]] = []

    def check(label: str, value: Any, *, sentence: bool = False, quest_title: bool = False) -> None:
        errors.extend(_player_copy_errors(label, value, sentence=sentence, quest_title=quest_title))
        if isinstance(value, str) and value.strip():
            checked.append((label, value.strip()))

    chapter = manifest.get("chapter", {})
    if isinstance(chapter, dict):
        check("chapter.title", chapter.get("title"))
        subtitles = chapter.get("subtitle", [])
        if isinstance(subtitles, list):
            for index, line in enumerate(subtitles):
                check(f"chapter.subtitle[{index}]", line, sentence=True)

    chapters = manifest.get("quest_chapters", [])
    if isinstance(chapters, list):
        for chapter_spec in chapters:
            if not isinstance(chapter_spec, dict):
                continue
            slug = chapter_spec.get("slug", "unknown")
            check(f"chapter {slug}.title", chapter_spec.get("title"))
            subtitles = chapter_spec.get("subtitle", [])
            if isinstance(subtitles, list):
                for index, line in enumerate(subtitles):
                    check(f"chapter {slug}.subtitle[{index}]", line, sentence=True)

    quests = manifest.get("quests", [])
    if isinstance(quests, list):
        for quest in quests:
            if not isinstance(quest, dict):
                continue
            slug = quest.get("slug", "unknown")
            check(f"quest {slug}.title", quest.get("title"), quest_title=True)
            if quest.get("kind") == "required":
                for field in ("problem", "action", "unlock"):
                    check(f"quest {slug}.{field}", quest.get(field), sentence=True)
            else:
                check(f"quest {slug}.description", quest.get("description"), sentence=True)
            for field in ("reward_text", "reward_description"):
                if field in quest:
                    check(f"quest {slug}.{field}", quest.get(field), sentence=True)

    duplicate_labels: dict[str, list[str]] = {}
    for label, value in checked:
        duplicate_labels.setdefault(value.casefold(), []).append(label)
    for labels in duplicate_labels.values():
        quest_labels = [label for label in labels if label.startswith("quest ")]
        if len(quest_labels) > 1:
            errors.append(f"duplicate player wording across quests: {quest_labels}")
    return errors, {"manifest_player_copy_lines": len(checked)}


def validate_core_language(repo: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    path = repo / CORE_LANG_REL
    try:
        language = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        return [f"cannot load SBB Core English language file: {exc}"], {"core_player_copy_entries": 0}
    if not isinstance(language, dict):
        return ["SBB Core English language file is not an object"], {"core_player_copy_entries": 0}

    for key, value in language.items():
        sentence = key.startswith("message.") or key.endswith(".description")
        errors.extend(_player_copy_errors(f"core language {key}", value, sentence=sentence))
        if isinstance(value, str):
            expected_arguments = EXPECTED_CORE_FORMAT_ARGUMENTS.get(key, 0)
            actual_arguments = value.count("%s")
            if actual_arguments != expected_arguments:
                errors.append(
                    f"core language {key}: expected {expected_arguments} format arguments, found {actual_arguments}"
                )
    if language.get("message.sbb_core.logs.need_cutting_tool") != (
        "You need a proper cutting tool to fell this tree."
    ):
        errors.append("tree-denial copy differs from the owner-approved natural sentence")
    return errors, {"core_player_copy_entries": len(language)}


def validate_manifest(manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    if manifest.get("schema_version") != 2:
        errors.append("manifest schema_version must be 2")
    if manifest.get("milestone_version") != "stone_age_v2":
        errors.append("manifest milestone_version must be stone_age_v2")
    copy_errors, copy_summary = validate_manifest_player_copy(manifest)
    errors.extend(copy_errors)

    classification = manifest.get("registry_classification", {})
    if not isinstance(classification, dict) or set(classification) != {
        "stage_locked",
        "intentional_world_story_visible",
    }:
        errors.append("manifest registry_classification schema differs")
        classification = {}
    stage_classifications: dict[str, tuple[str, str, frozenset[str]]] = {}
    entries = classification.get("stage_locked", [])
    if not isinstance(entries, list):
        errors.append("registry_classification.stage_locked must be a list")
        entries = []
    for entry in entries:
        if not isinstance(entry, dict) or set(entry) != {"id", "kind", "stage", "surfaces"}:
            errors.append("stage-locked registry classification has invalid fields")
            continue
        resource_id = entry.get("id")
        surfaces = entry.get("surfaces")
        if not isinstance(resource_id, str) or not RESOURCE_ID.fullmatch(resource_id):
            errors.append(f"invalid staged registry classification id: {resource_id!r}")
            continue
        if resource_id in stage_classifications:
            errors.append(f"duplicate staged registry classification: {resource_id}")
            continue
        if (
            not isinstance(surfaces, list)
            or not surfaces
            or len(surfaces) != len(set(surfaces))
            or any(
                surface not in {"items", "blocks", "recipe_ids", "recipe_items", "loot"}
                for surface in surfaces
            )
        ):
            errors.append(f"invalid staged registry surfaces for {resource_id}")
            continue
        stage_classifications[resource_id] = (
            entry.get("kind"),
            entry.get("stage"),
            frozenset(surfaces),
        )
    if stage_classifications != EXPECTED_STAGE_CLASSIFICATIONS:
        errors.append("staged registry classifications differ from the Stone Age contract")

    story_visible: dict[str, str] = {}
    visible_entries = classification.get("intentional_world_story_visible", [])
    if not isinstance(visible_entries, list):
        errors.append("registry_classification.intentional_world_story_visible must be a list")
        visible_entries = []
    for entry in visible_entries:
        if not isinstance(entry, dict) or set(entry) != {"id", "kind", "reason"}:
            errors.append("intentional world-story classification has invalid fields")
            continue
        resource_id = entry.get("id")
        reason = entry.get("reason")
        if not isinstance(resource_id, str) or not RESOURCE_ID.fullmatch(resource_id):
            errors.append(f"invalid intentional world-story id: {resource_id!r}")
            continue
        if resource_id in story_visible:
            errors.append(f"duplicate intentional world-story classification: {resource_id}")
            continue
        if not isinstance(reason, str) or len(reason) < 32:
            errors.append(f"intentional world-story reason is too weak: {resource_id}")
        story_visible[resource_id] = entry.get("kind")
    if story_visible != EXPECTED_INTENTIONAL_WORLD_STORY_VISIBLE:
        errors.append("intentional visible world-story allowlist is not exact")
    overlap = set(stage_classifications) & set(story_visible)
    if overlap:
        errors.append(f"world-story resources must not be stage-locked: {sorted(overlap)}")

    quests = manifest.get("quests", [])
    stages = manifest.get("access_stages", [])
    counts = Counter(quest.get("kind") for quest in quests)
    if dict(counts) != EXPECTED_COUNTS:
        errors.append(f"quest category counts differ: {dict(counts)!r} != {EXPECTED_COUNTS!r}")
    slugs = [quest.get("slug", "") for quest in quests]
    for duplicate in sorted(_duplicates(slugs)):
        errors.append(f"duplicate quest slug: {duplicate}")
    for slug in slugs:
        if not SLUG.fullmatch(slug):
            errors.append(f"invalid quest slug: {slug!r}")
    for quest in quests:
        required_fields = {"slug", "kind", "title", "milestone", "deps", "icon", "x", "y"}
        missing = required_fields - set(quest)
        if missing:
            errors.append(f"quest {quest.get('slug')} missing fields {sorted(missing)}")
        if quest.get("kind") == "required":
            missing_required = {"problem", "action", "unlock"} - set(quest)
            if missing_required:
                errors.append(f"required quest {quest.get('slug')} missing {sorted(missing_required)}")
        elif "description" not in quest:
            errors.append(f"branch quest {quest.get('slug')} has no description")
        title = str(quest.get("title", "")).lower()
        if any(name in title for name in ("ftb quests", "progressivestages", "kubejs", "butchercraft", "tannery")):
            errors.append(f"quest title exposes a mod name: {quest.get('title')!r}")

    quest_chapters = manifest.get("quest_chapters", [])
    if not isinstance(quest_chapters, list) or len(quest_chapters) < 6:
        errors.append("quest_chapters must contain at least six readable chapters")
        quest_chapters = []
    chapter_slugs: list[str] = []
    placed_quests: list[str] = []
    placement_by_quest: dict[str, dict[str, Any]] = {}
    for chapter in quest_chapters:
        if not isinstance(chapter, dict):
            errors.append("quest chapter is not an object")
            continue
        chapter_slug = chapter.get("slug", "")
        chapter_slugs.append(chapter_slug)
        if not SLUG.fullmatch(chapter_slug):
            errors.append(f"invalid quest chapter slug: {chapter_slug!r}")
        if not isinstance(chapter.get("title"), str) or not chapter["title"].strip():
            errors.append(f"quest chapter has no title: {chapter_slug!r}")
        if not isinstance(chapter.get("subtitle"), list) or not chapter["subtitle"]:
            errors.append(f"quest chapter has no subtitle: {chapter_slug!r}")
        if not isinstance(chapter.get("icon"), str) or not RESOURCE_ID.fullmatch(chapter["icon"]):
            errors.append(f"quest chapter has invalid icon: {chapter_slug!r}")
        placements = chapter.get("quests", [])
        if not isinstance(placements, list) or not placements:
            errors.append(f"quest chapter is empty: {chapter_slug!r}")
            continue
        if len(placements) > 16:
            errors.append(f"quest chapter exceeds the 16-node readability cap: {chapter_slug}")
        occupied: set[tuple[int | float, int | float]] = set()
        for placement in placements:
            if not isinstance(placement, dict) or set(placement) != {"slug", "x", "y"}:
                errors.append(f"quest chapter placement has invalid fields: {chapter_slug}")
                continue
            slug = placement["slug"]
            placed_quests.append(slug)
            placement_by_quest[slug] = placement
            if not isinstance(placement["x"], (int, float)) or not isinstance(placement["y"], (int, float)):
                errors.append(f"quest chapter placement is not numeric: {slug}")
            coordinate = (placement["x"], placement["y"])
            if coordinate in occupied:
                errors.append(f"quest chapter has overlapping nodes at {coordinate}: {chapter_slug}")
            occupied.add(coordinate)
            quest = next((candidate for candidate in quests if candidate.get("slug") == slug), None)
            if quest is not None and bool(chapter.get("story")) != (quest.get("kind") == "story"):
                errors.append(f"story visibility boundary differs for quest {slug}")
    for duplicate in sorted(_duplicates(chapter_slugs)):
        errors.append(f"duplicate quest chapter slug: {duplicate}")
    for duplicate in sorted(_duplicates(placed_quests)):
        errors.append(f"quest appears in multiple chapters: {duplicate}")
    if set(placed_quests) != set(slugs):
        errors.append(
            f"quest chapter coverage differs: missing={sorted(set(slugs)-set(placed_quests))}, "
            f"extra={sorted(set(placed_quests)-set(slugs))}"
        )

    graph = {quest["slug"]: set(quest.get("deps", [])) for quest in quests if "slug" in quest}
    errors.extend(_graph_errors(graph, "quest"))
    root = manifest.get("chapter", {}).get("root")
    by_slug = {quest.get("slug"): quest for quest in quests}
    if root not in by_slug:
        errors.append(f"chapter root does not exist: {root!r}")
    elif by_slug[root].get("kind") != "required" or by_slug[root].get("deps"):
        errors.append("chapter root must be a required quest with no dependencies")
    empty_deps = sorted(quest["slug"] for quest in quests if not quest.get("deps"))
    if empty_deps != [root]:
        errors.append(f"only the visible root may have no dependencies: {empty_deps}")
    for slug in graph:
        if slug != root and root not in _ancestors(slug, graph):
            errors.append(f"quest is not reachable from root {root}: {slug}")

    convergence = by_slug.get("food_from_land", {})
    expected_routes = {"food_route_fish", "food_route_forage", "food_route_hunt"}
    if set(convergence.get("deps", [])) != expected_routes or convergence.get("dependency_requirement") != "one_completed":
        errors.append("food route convergence must require one_completed across all three routes")
    capstone = by_slug.get("copper_dawn", {})
    if set(capstone.get("deps", [])) != {"first_metal", "real_bed"}:
        errors.append("copper_dawn must join first metal and stable settlement")

    stage_ids = [stage.get("id", "") for stage in stages]
    for duplicate in sorted(_duplicates(stage_ids)):
        errors.append(f"duplicate access stage: {duplicate}")
    for stage_id in stage_ids:
        if not STAGE_ID.fullmatch(stage_id):
            errors.append(f"invalid access stage id: {stage_id!r}")
    stage_graph = {stage["id"]: set(stage.get("depends", [])) for stage in stages if "id" in stage}
    errors.extend(_graph_errors(stage_graph, "access stage"))
    stage_roots = sorted(stage_id for stage_id, deps in stage_graph.items() if not deps)
    if stage_roots != ["sbb:awakened"]:
        errors.append(f"access stage graph must have only sbb:awakened as root: {stage_roots}")
    if set(stage_graph) != set(STAGE_RULES):
        errors.append(
            f"stage rule coverage differs: missing={sorted(set(stage_graph)-set(STAGE_RULES))}, "
            f"extra={sorted(set(STAGE_RULES)-set(stage_graph))}"
        )
    milestones = {quest.get("milestone") for quest in quests}
    for stage in stages:
        milestone = stage.get("milestone")
        if stage["id"] == "sbb:controlled_heat_future":
            if milestone is not None or not stage.get("hidden"):
                errors.append("future controlled heat must be hidden and have no grant milestone")
        elif not milestone or milestone not in milestones:
            errors.append(f"access stage {stage['id']} has no physical quest milestone")
    if set(MILESTONE_PROOF_RESOURCES) != set(stage_graph):
        errors.append("milestone proof resource coverage differs from access stages")

    all_ids = [stable_id("chapter", chapter["slug"]) for chapter in quest_chapters]
    all_ids.extend(stable_id("quest", slug) for slug in slugs)
    all_ids.extend(stable_id("task", slug) for slug in slugs)
    for value in all_ids:
        if not HEX_ID.fullmatch(value):
            errors.append(f"deterministic ID is not a positive signed-long 16-hex value: {value}")
    for duplicate in sorted(_duplicates(all_ids)):
        errors.append(f"deterministic ID collision: {duplicate}")

    summary = {
        **copy_summary,
        "quest_counts": dict(counts),
        "quests": len(quests),
        "quest_chapters": len(quest_chapters),
        "access_stages": len(stages),
        "deterministic_ids": len(all_ids),
        "staged_registry_classifications": len(stage_classifications),
        "intentional_world_story_visible": len(story_visible),
    }
    return errors, summary


def validate_ftb_quests(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    root = repo / QUEST_ROOT_REL
    try:
        data = parse_snbt(root / "data.snbt")
        lang = parse_snbt(root / "lang/en_us.snbt")
    except (OSError, SnbtError) as exc:
        return [f"FTB Quests SNBT parse failed: {exc}"], {"ftb_quest_entries": 0}

    if not isinstance(data, dict) or data.get("version") != FTB_FILE_VERSION:
        errors.append(f"FTB Quests data.snbt must use file version {FTB_FILE_VERSION}")
    if data.get("default_autoclaim_rewards") != "disabled" or data.get("suppress_all_autoclaiming") is not True:
        errors.append("FTB Quests rewards must be non-authoritative and autoclaim-suppressed")
    if data.get("emergency_items") != [{"id": "ftbquests:book"}]:
        errors.append("the only emergency recovery item must be the physical FTB quest book")
    if data.get("drop_book_on_death") is not False or data.get("disable_gui") is not False:
        errors.append("quest book recovery and normal FTB GUI/key access are not configured")
    if data.get("verify_on_load") is not True:
        errors.append("FTB Quests must verify advancement tasks on load")
    if data.get("lock_message") != EXPECTED_LOCK_MESSAGE:
        errors.append("FTB locked-quest message differs from the natural hidden-path copy")
    if any(key in data for key in ("rewards", "commands", "command")):
        errors.append("FTB data file contains a command or reward authority")

    quest_entries: list[Any] = []
    placement_by_id: dict[str, dict[str, Any]] = {}
    parsed_chapter_count = 0
    for order_index, chapter_spec in enumerate(manifest["quest_chapters"]):
        chapter_path = root / "chapters" / f"{chapter_spec['slug']}.snbt"
        try:
            chapter = parse_snbt(chapter_path)
        except (OSError, SnbtError) as exc:
            errors.append(f"FTB Quests chapter parse failed: {exc}")
            continue
        parsed_chapter_count += 1
        chapter_id = stable_id("chapter", chapter_spec["slug"])
        if not isinstance(chapter, dict) or chapter.get("id") != chapter_id:
            errors.append(f"FTB chapter ID differs from deterministic manifest ID: {chapter_spec['slug']}")
            continue
        if chapter.get("filename") != chapter_spec["slug"] or chapter.get("always_invisible") is not False:
            errors.append(f"FTB chapter filename/visibility differs from manifest: {chapter_spec['slug']}")
        if chapter.get("group") != "" or chapter.get("order_index") != order_index:
            errors.append(f"FTB chapter group/order differs: {chapter_spec['slug']}")
        if chapter.get("icon") != {"id": chapter_spec["icon"]}:
            errors.append(f"FTB chapter icon differs: {chapter_spec['slug']}")
        if chapter.get("hide_quest_details_until_startable") is not True:
            errors.append(f"FTB chapter exposes locked quest details: {chapter_spec['slug']}")
        if chapter.get("hide_quest_until_deps_complete") is not True:
            errors.append(f"FTB chapter exposes quests before direct dependencies complete: {chapter_spec['slug']}")
        if chapter.get("quest_links") != [] or chapter.get("images") != []:
            errors.append(f"generated chapter contains an unexpected link or image object: {chapter_spec['slug']}")
        entries = chapter.get("quests", [])
        if not isinstance(entries, list) or len(entries) != len(chapter_spec["quests"]):
            errors.append(
                f"FTB chapter quest count differs for {chapter_spec['slug']}: "
                f"{len(entries) if isinstance(entries, list) else 'invalid'}"
            )
            continue
        quest_entries.extend(entries)
        for placement in chapter_spec["quests"]:
            placement_by_id[stable_id("quest", placement["slug"])] = placement

    if len(quest_entries) != len(manifest["quests"]):
        errors.append(f"FTB total quest count differs: {len(quest_entries)}")

    manifest_by_id = {
        stable_id("quest", quest["slug"]): quest for quest in manifest["quests"]
    }
    generated_ids: list[str] = []
    required_count = 0
    for entry in quest_entries:
        if not isinstance(entry, dict):
            errors.append("FTB quest entry is not a compound")
            continue
        quest_id = entry.get("id")
        generated_ids.append(str(quest_id))
        quest = manifest_by_id.get(quest_id)
        if quest is None:
            errors.append(f"FTB quest uses unknown deterministic ID: {quest_id!r}")
            continue
        expected_deps = [stable_id("quest", dep) for dep in quest["deps"]]
        if entry.get("dependencies", []) != expected_deps:
            errors.append(f"{quest['slug']}: FTB dependencies differ from manifest")
        expected_shape = "octagon" if quest["slug"] == "copper_dawn" else QUEST_SHAPES[quest["kind"]]
        if entry.get("shape") != expected_shape:
            errors.append(f"{quest['slug']}: FTB quest shape differs ({entry.get('shape')!r})")
        if entry.get("icon") != {"id": quest["icon"]}:
            errors.append(f"{quest['slug']}: FTB icon differs from manifest")
        placement = placement_by_id.get(quest_id, {})
        if entry.get("x") != placement.get("x") or entry.get("y") != placement.get("y"):
            errors.append(f"{quest['slug']}: FTB coordinates differ from manifest")
        if quest["kind"] == "required":
            required_count += 1
            if entry.get("optional", False):
                errors.append(f"required quest is marked optional: {quest['slug']}")
        elif entry.get("optional") is not True:
            errors.append(f"non-required branch can gate chapter completion: {quest['slug']}")
        if quest["kind"] == "story":
            if entry.get("invisible") is not True or entry.get("hide_dependent_lines") is not True:
                errors.append(f"story quest is visible before discovery: {quest['slug']}")
        elif entry.get("invisible", False):
            errors.append(f"ordinary quest is unexpectedly invisible: {quest['slug']}")
        if quest.get("dependency_requirement"):
            if entry.get("dependency_requirement") != quest["dependency_requirement"]:
                errors.append(f"{quest['slug']}: dependency requirement differs")
        elif "dependency_requirement" in entry:
            errors.append(f"{quest['slug']}: unexpected dependency requirement")
        tasks = entry.get("tasks")
        if not isinstance(tasks, list) or len(tasks) != 1:
            errors.append(f"{quest['slug']}: expected exactly one advancement task")
        else:
            task = tasks[0]
            expected_task = {
                "id": stable_id("task", quest["slug"]),
                "type": "advancement",
                "icon": {"id": quest["icon"]},
                "advancement": "sbb_core:stone_age/" + quest["slug"],
                "criterion": "earned",
            }
            if task != expected_task:
                errors.append(f"{quest['slug']}: advancement task differs from physical milestone contract")
        if any(key in entry for key in ("rewards", "command", "commands")):
            errors.append(f"{quest['slug']}: FTB quest contains forbidden reward/command authority")

    if len(generated_ids) != len(set(generated_ids)):
        errors.append("FTB chapter contains duplicate quest IDs")
    if set(generated_ids) != set(manifest_by_id):
        errors.append("FTB quest ID coverage differs from manifest")
    if required_count != EXPECTED_COUNTS["required"]:
        errors.append(f"FTB required route is not exactly {EXPECTED_COUNTS['required']} quests")

    root_quest = next(
        (entry for entry in quest_entries if entry.get("id") == stable_id("quest", manifest["chapter"]["root"])),
        None,
    )
    if root_quest is None or root_quest.get("dependencies") or root_quest.get("invisible", False):
        errors.append("FTB root quest is not immediately visible")
    food_entry = next(
        (entry for entry in quest_entries if entry.get("id") == stable_id("quest", "food_from_land")),
        {},
    )
    if food_entry.get("dependency_requirement") != "one_completed":
        errors.append("FTB food-route convergence lost one_completed semantics")

    if not isinstance(lang, dict):
        errors.append("FTB language table is not a compound")
        lang = {}
    expected_lang_keys = {"file.0000000000000001.title"}
    if lang.get("file.0000000000000001.title") != "SevTech But Better":
        errors.append("FTB quest-file title differs from the pack title")
    for chapter_spec in manifest["quest_chapters"]:
        chapter_id = stable_id("chapter", chapter_spec["slug"])
        title_key = f"chapter.{chapter_id}.title"
        subtitle_key = f"chapter.{chapter_id}.chapter_subtitle"
        expected_lang_keys.update(
            {
                title_key,
                subtitle_key,
            }
        )
        if lang.get(title_key) != chapter_spec["title"]:
            errors.append(f"{chapter_spec['slug']}: generated chapter title differs from manifest")
        if lang.get(subtitle_key) != chapter_spec["subtitle"]:
            errors.append(f"{chapter_spec['slug']}: generated chapter subtitle differs from manifest")
    for quest in manifest["quests"]:
        quest_id = stable_id("quest", quest["slug"])
        title_key = f"quest.{quest_id}.title"
        description_key = f"quest.{quest_id}.quest_desc"
        expected_lang_keys.update({title_key, description_key})
        if lang.get(title_key) != quest["title"]:
            errors.append(f"{quest['slug']}: generated quest title differs from manifest")
        desc = lang.get(description_key)
        if quest["kind"] == "required":
            expected_desc = [quest["problem"], quest["action"], quest["unlock"]]
        else:
            expected_desc = [quest["description"]]
        if desc != expected_desc:
            errors.append(f"{quest['slug']}: generated quest description differs from manifest")
    if set(lang) != expected_lang_keys:
        errors.append(
            f"FTB translation coverage differs: missing={sorted(expected_lang_keys-set(lang))}, "
            f"extra={sorted(set(lang)-expected_lang_keys)}"
        )

    return errors, {
        "ftb_chapters": parsed_chapter_count,
        "ftb_quest_entries": len(quest_entries),
        "ftb_required_route": required_count,
        "ftb_translation_entries": len(lang),
    }


def _selector_values(rules: dict[str, list[str]], key: str) -> list[str]:
    return sorted(
        value if value.startswith(("all:", "id:", "mod:", "tag:", "name:")) else "id:" + value
        for value in rules.get(key, [])
    )


def validate_stages(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any], dict[str, dict[str, Any]]]:
    errors: list[str] = []
    parsed: dict[str, dict[str, Any]] = {}
    stage_by_id = {stage["id"]: stage for stage in manifest["access_stages"]}
    effective_stage_rules = build_stage_rules(manifest)
    for stage_id, stage in stage_by_id.items():
        path = repo / STAGE_ROOT_REL / f"{stage_id.split(':', 1)[1]}.toml"
        try:
            with path.open("rb") as stream:
                doc = tomllib.load(stream)
        except (OSError, tomllib.TOMLDecodeError) as exc:
            errors.append(f"{path.relative_to(repo).as_posix()}: TOML parse failed: {exc}")
            continue
        parsed[stage_id] = doc
        metadata = doc.get("stage", {})
        if metadata.get("id") != stage_id or metadata.get("display_name") != stage["name"]:
            errors.append(f"{stage_id}: stage identity/display name differs from manifest")
        if metadata.get("icon") != stage["icon"]:
            errors.append(f"{stage_id}: stage icon differs from manifest")
        if set(metadata.get("dependency", [])) != set(stage.get("depends", [])):
            errors.append(f"{stage_id}: stage dependencies differ from manifest")
        if bool(metadata.get("hidden", False)) != bool(stage.get("hidden", False)):
            errors.append(f"{stage_id}: hidden flag differs from manifest")
        if metadata.get("description") != "Internal progression state":
            errors.append(f"{stage_id}: player-facing stage description leaks implementation detail")
        if any(key in doc for key in ("rewards", "cost", "triggers", "revokes")):
            errors.append(f"{stage_id}: generated access token has an alternate grant/reward path")

        expected_rules = effective_stage_rules[stage_id]
        lock_comparisons = (
            ("items", "locked", "items"),
            ("blocks", "locked", "blocks"),
            ("recipes", "locked_ids", "recipe_ids"),
            ("recipes", "locked_items", "recipe_items"),
            ("loot", "locked", "loot"),
        )
        exception_comparisons = (
            ("items", "always_unlocked", "items_always_unlocked"),
            ("blocks", "always_unlocked", "blocks_always_unlocked"),
            ("unlocks", "items", "unlocks_items"),
            ("unlocks", "mods", "unlocks_mods"),
        )
        comparisons = lock_comparisons + exception_comparisons
        for section, field, rule_key in comparisons:
            actual = sorted(doc.get(section, {}).get(field, []))
            expected = _selector_values(expected_rules, rule_key)
            if actual != expected:
                errors.append(f"{stage_id}: [{section}].{field} differs from generated lock plan")
            for selector in actual:
                allowed_broad_lock = (
                    stage_id == FUTURE_STAGE_ID
                    and field == "locked"
                    and section in {"items", "blocks"}
                    and selector
                    in {"all:*", "mod:butchercraft", "mod:butchercrafttannery"}
                ) or (
                    stage_id in {"sbb:edge_knowledge", "sbb:fiber_knowledge"}
                    and section == "items"
                    and field == "locked"
                    and selector == "tag:minecraft:logs_that_burn"
                )
                allowed_unlock_namespace = (
                    stage_id == FUTURE_STAGE_ID
                    and section == "unlocks"
                    and field == "mods"
                    and selector == "mod:sbb_core"
                )
                if not selector.startswith("id:") and not (
                    allowed_broad_lock or allowed_unlock_namespace
                ):
                    errors.append(
                        f"{stage_id}: broad selector is forbidden in release stage policy: {selector}"
                    )
        display = doc.get("display", {})
        if display.get("display_as_unknown_item") is not True or display.get("obscure_icon") is not True:
            errors.append(f"{stage_id}: locked content is not masked")
        if display.get("show_tooltip") is not False or display.get("show_description_on_tooltip") is not False:
            errors.append(f"{stage_id}: access-token tooltip leaks progression internals")
        should_encrypt = stage_id in ENCRYPTED_STAGES
        if bool(display.get("encrypt_blocks", False)) != should_encrypt:
            errors.append(f"{stage_id}: encrypted-block policy differs from concealment plan")
        if should_encrypt and display.get("encrypt_as") != "minecraft:stone":
            errors.append(f"{stage_id}: encrypted blocks must masquerade as ordinary stone")

        owned_locks = {
            selector.removeprefix("id:")
            for section, field, _ in lock_comparisons
            for selector in doc.get(section, {}).get(field, [])
            if selector.startswith("id:")
        }
        self_locked = owned_locks & MILESTONE_PROOF_RESOURCES[stage_id]
        if self_locked:
            errors.append(f"{stage_id}: physical proof is self-locked: {sorted(self_locked)}")

    for gate, checks in BYPASS_MATRIX.items():
        for stage_id, section, field, resource in checks:
            values = parsed.get(stage_id, {}).get(section, {}).get(field, [])
            if resource not in values:
                errors.append(f"bypass matrix {gate}: missing {stage_id} [{section}].{field} {resource}")

    snapshots = build_emi_item_snapshots(manifest, effective_stage_rules)
    spawn_visible = set(snapshots["spawn"]["visible_items"])
    if spawn_visible != set(SPAWN_EMI_ITEM_ALLOWLIST):
        errors.append(
            "EMI spawn snapshot differs from the explicit allowlist: "
            f"expected={sorted(SPAWN_EMI_ITEM_ALLOWLIST)} actual={sorted(spawn_visible)}"
        )
    expected_snapshot_count = len(manifest["access_stages"]) + 1
    if len(snapshots) != expected_snapshot_count:
        errors.append(
            f"EMI snapshots cover {len(snapshots)} states, expected {expected_snapshot_count}"
        )
    for state, snapshot in snapshots.items():
        if snapshot["visible_non_item_entries"]:
            errors.append(
                f"EMI {state} snapshot leaks non-item entries: "
                f"{snapshot['visible_non_item_entries']}"
            )
        if snapshot["visible_entry_count"] != snapshot["visible_item_count"]:
            errors.append(
                f"EMI {state} total-entry count differs from its item count"
            )

    return errors, {
        "stage_tomls": len(parsed),
        "bypass_matrix_gates": len(BYPASS_MATRIX),
        "bypass_matrix_assertions": sum(len(checks) for checks in BYPASS_MATRIX.values()),
        "emi_configured_item_universe": snapshots[FUTURE_STAGE_ID]["visible_item_count"],
        "emi_item_snapshot_counts": {
            state: snapshot["visible_item_count"] for state, snapshot in snapshots.items()
        },
        "emi_entry_snapshot_counts": {
            state: snapshot["visible_entry_count"] for state, snapshot in snapshots.items()
        },
        "emi_item_snapshots": snapshots,
    }, parsed


def validate_emi_presentation(repo: Path) -> tuple[list[str], dict[str, Any]]:
    """Validate the exact presentation-only filter for EMI's source fluids."""
    errors: list[str] = []
    path = repo / EMI_HIDDEN_FLUID_TAG_REL
    expected = {
        "replace": False,
        "values": sorted(EMI_PERMANENTLY_HIDDEN_FLUID_IDS),
    }
    try:
        actual = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        errors.append(
            f"{EMI_HIDDEN_FLUID_TAG_REL.as_posix()}: invalid EMI fluid visibility tag: {exc}"
        )
        actual = None
    if actual is not None and actual != expected:
        errors.append(
            "EMI hidden-fluid tag differs from the pinned water/lava/milk contract: "
            f"expected={expected!r} actual={actual!r}"
        )
    return errors, {
        "emi_permanently_hidden_fluid_entries": len(EMI_PERMANENTLY_HIDDEN_FLUID_IDS),
    }


def _source_registry_names(repo: Path) -> tuple[set[str], set[str]]:
    registry_root = repo / "core/sbb_core/src/main/java/dev/sbb/core/registry"
    item_source = (registry_root / "SbbItems.java").read_text(encoding="utf-8")
    block_source = (registry_root / "SbbBlocks.java").read_text(encoding="utf-8")
    item_pattern = re.compile(r'(?:registerSimpleItem|register|simple)\(\s*"([a-z0-9_]+)"')
    block_pattern = re.compile(r'(?:register|groundResource)\(\s*"([a-z0-9_]+)"')
    return set(item_pattern.findall(item_source)), set(block_pattern.findall(block_source))


def validate_resources(
    repo: Path,
    manifest: dict[str, Any],
    stages: dict[str, dict[str, Any]],
) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    refs: set[str] = {"ftbquests:book"}
    item_refs = {quest["icon"] for quest in manifest["quests"]}
    item_refs.update(stage["icon"] for stage in manifest["access_stages"])
    block_refs: set[str] = set()
    stage_selector_refs: set[str] = set()
    refs.update(item_refs)
    for doc in stages.values():
        for section, field in (
            ("items", "locked"),
            ("items", "always_unlocked"),
            ("blocks", "locked"),
            ("blocks", "always_unlocked"),
            ("recipes", "locked_ids"),
            ("recipes", "locked_items"),
            ("loot", "locked"),
            ("unlocks", "items"),
        ):
            for selector in doc.get(section, {}).get(field, []):
                if selector.startswith("id:"):
                    ref = selector[3:]
                    refs.add(ref)
                    if (section, field) in {
                        ("items", "locked"),
                        ("blocks", "locked"),
                        ("recipes", "locked_items"),
                        ("loot", "locked"),
                    }:
                        stage_selector_refs.add(ref)
                    if (section, field) in {
                        ("items", "locked"),
                        ("items", "always_unlocked"),
                        ("recipes", "locked_items"),
                        ("loot", "locked"),
                        ("unlocks", "items"),
                    }:
                        item_refs.add(ref)
                    elif (section, field) in {
                        ("blocks", "locked"),
                        ("blocks", "always_unlocked"),
                    }:
                        block_refs.add(ref)
    for ref in sorted(refs):
        if not RESOURCE_ID.fullmatch(ref):
            errors.append(f"invalid registry resource identifier: {ref!r}")
    sbb_refs = {ref.split(":", 1)[1] for ref in refs if ref.startswith("sbb_core:")}
    unknown_contract = sbb_refs - SBB_REGISTRY_CONTRACT
    if unknown_contract:
        errors.append(f"generated references missing from SBB registry contract: {sorted(unknown_contract)}")
    source_items, source_blocks = _source_registry_names(repo)
    story_entries = manifest.get("registry_classification", {}).get(
        "intentional_world_story_visible", []
    )
    story_ids = {
        entry.get("id")
        for entry in story_entries
        if isinstance(entry, dict) and isinstance(entry.get("id"), str)
    }
    story_stage_locks = story_ids & stage_selector_refs
    if story_stage_locks:
        errors.append(
            f"intentional visible world-story resources appear in stage TOMLs: {sorted(story_stage_locks)}"
        )
    for entry in story_entries:
        if not isinstance(entry, dict) or entry.get("kind") != "block":
            continue
        resource_id = entry.get("id", "")
        if not resource_id.startswith("sbb_core:"):
            continue
        name = resource_id.split(":", 1)[1]
        if name not in source_blocks:
            errors.append(f"intentional world-story block absent from SbbBlocks: {name}")
        if name in source_items:
            errors.append(f"intentional world-story block must remain block-only: {name}")
    sbb_item_refs = {ref.split(":", 1)[1] for ref in item_refs if ref.startswith("sbb_core:")}
    sbb_block_refs = {ref.split(":", 1)[1] for ref in block_refs if ref.startswith("sbb_core:")}
    unresolved_items = sbb_item_refs - source_items
    unresolved_blocks = sbb_block_refs - source_blocks
    if unresolved_items:
        errors.append(f"generated item references absent from SbbItems: {sorted(unresolved_items)}")
    if unresolved_blocks:
        errors.append(f"generated block references absent from SbbBlocks: {sorted(unresolved_blocks)}")

    # The future-stage all:* item gate is intentionally strict.  Its sbb_core
    # namespace carve-out is safe only while every source-registered item is
    # either an explicit spawn proof or protected by a current-slice item gate.
    source_item_ids = {f"sbb_core:{name}" for name in source_items}
    spawn_sbb_items = {
        item_id for item_id in SPAWN_EMI_ITEM_ALLOWLIST if item_id.startswith("sbb_core:")
    }
    unknown_spawn_sbb_items = spawn_sbb_items - source_item_ids
    if unknown_spawn_sbb_items:
        errors.append(
            f"EMI spawn allowlist references unknown sbb_core items: {sorted(unknown_spawn_sbb_items)}"
        )

    current_item_gates: set[str] = set()
    for stage_id, doc in stages.items():
        if stage_id == FUTURE_STAGE_ID:
            continue
        for section, field in (("items", "locked"), ("recipes", "locked_items")):
            for selector in doc.get(section, {}).get(field, []):
                if selector.startswith("id:"):
                    current_item_gates.add(selector[3:])
                elif selector == "tag:minecraft:logs_that_burn":
                    current_item_gates.update(OVERWORLD_LOG_ITEM_IDS)

    classified_sbb_items = {
        item_id for item_id in current_item_gates if item_id.startswith("sbb_core:")
    }
    unclassified_sbb_items = source_item_ids - classified_sbb_items - spawn_sbb_items
    if unclassified_sbb_items:
        errors.append(
            "sbb_core items would leak through the future namespace carve-out without a "
            f"microstage classification: {sorted(unclassified_sbb_items)}"
        )
    spawn_stage_overlap = spawn_sbb_items & classified_sbb_items
    if spawn_stage_overlap:
        errors.append(
            f"spawn-visible sbb_core items are also microstage-gated: {sorted(spawn_stage_overlap)}"
        )

    future_doc = stages.get(FUTURE_STAGE_ID, {})
    future_item_locks = future_doc.get("items", {}).get("locked", [])
    if "all:*" not in future_item_locks:
        errors.append(f"{FUTURE_STAGE_ID}: future item gate is missing all:*")
    future_unlocks = future_doc.get("unlocks", {})
    if future_unlocks.get("mods", []) != ["mod:sbb_core"]:
        errors.append(
            f"{FUTURE_STAGE_ID}: namespace carve-out must be exactly ['mod:sbb_core']"
        )
    external_unlocked = {
        selector.removeprefix("id:")
        for selector in future_unlocks.get("items", [])
        if selector.startswith("id:") and not selector.removeprefix("id:").startswith("sbb_core:")
    }
    external_spawn_items = {
        item_id for item_id in SPAWN_EMI_ITEM_ALLOWLIST if not item_id.startswith("sbb_core:")
    }
    external_current_gates = {
        item_id for item_id in current_item_gates if not item_id.startswith("sbb_core:")
    }
    leaked_external_carveouts = external_unlocked - external_spawn_items - external_current_gates
    if leaked_external_carveouts:
        errors.append(
            "external future-stage carve-outs are neither spawn-visible nor microstage-gated: "
            f"{sorted(leaked_external_carveouts)}"
        )
    missing_external_carveouts = (
        external_spawn_items | external_current_gates
    ) - external_unlocked
    if missing_external_carveouts:
        errors.append(
            "spawn/current external items remain trapped behind all:*: "
            f"{sorted(missing_external_carveouts)}"
        )
    intentionally_future_copper_items = {
        "minecraft:copper_ore",
        "minecraft:deepslate_copper_ore",
        "minecraft:raw_copper",
        "minecraft:raw_copper_block",
    }
    prematurely_carved_copper_items = intentionally_future_copper_items & external_unlocked
    if prematurely_carved_copper_items:
        errors.append(
            "non-route copper items are prematurely carved out of all:*: "
            f"{sorted(prematurely_carved_copper_items)}"
        )
    route_process_items = (
        set(OVERWORLD_LOG_ITEM_IDS)
        | set(PIT_KILN_EARTH_ITEM_IDS)
        | set(FIBER_PLANT_NATURAL_DROP_IDS)
    )
    missing_route_process_gates = route_process_items - external_current_gates
    if missing_route_process_gates:
        errors.append(
            "cross-stage natural/process inputs lack a microstage item gate: "
            f"{sorted(missing_route_process_gates)}"
        )
    missing_route_process_carveouts = route_process_items - external_unlocked
    if missing_route_process_carveouts:
        errors.append(
            "cross-stage natural/process inputs lack a future-stage carve-out: "
            f"{sorted(missing_route_process_carveouts)}"
        )

    unresolved = unresolved_items | unresolved_blocks
    source_confirmed = sbb_refs - unresolved
    return errors, {
        "registry_refs": len(refs),
        "sbb_registry_refs": len(sbb_refs),
        "source_confirmed_sbb_refs": len(source_confirmed),
        "unresolved_sbb_item_refs": sorted(unresolved_items),
        "unresolved_sbb_block_refs": sorted(unresolved_blocks),
        "unresolved_sbb_registry_refs": sorted(unresolved),
        "intentional_world_story_visible_refs": len(story_ids),
        "emi_spawn_allowlist_count": len(SPAWN_EMI_ITEM_ALLOWLIST),
        "emi_sbb_microstage_classified_items": len(classified_sbb_items),
        "emi_external_current_slice_carveouts": len(external_unlocked),
        "emi_cross_stage_process_items": len(route_process_items),
    }


def validate_advancements(repo: Path, manifest: dict[str, Any]) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    root = repo / ADVANCEMENT_ROOT_REL
    found = {path.stem: path for path in root.glob("*.json") if path.is_file()}
    expected = {quest["slug"] for quest in manifest["quests"]}
    if set(found) != expected:
        errors.append(
            f"hidden advancement coverage differs: missing={sorted(expected-set(found))}, "
            f"extra={sorted(set(found)-expected)}"
        )
    by_slug = {quest["slug"]: quest for quest in manifest["quests"]}
    for slug, path in sorted(found.items()):
        try:
            advancement = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError) as exc:
            errors.append(f"{path.relative_to(repo).as_posix()}: invalid advancement JSON: {exc}")
            continue
        quest = by_slug.get(slug)
        if quest is None:
            continue
        expected_advancement = {
            "criteria": {
                "earned": {
                    "trigger": "sbb_core:milestone",
                    "conditions": {"milestone": quest["milestone"]},
                }
            },
            "requirements": [["earned"]],
        }
        if advancement != expected_advancement:
            errors.append(f"{slug}: hidden advancement differs from physical milestone contract")
        if "display" in advancement or "rewards" in advancement or "parent" in advancement:
            errors.append(f"{slug}: hidden advancement leaks into a competing UI or reward graph")
    return errors, {"hidden_advancements": len(found)}


def validate_generated_parity(repo: Path, manifest_path: Path) -> tuple[list[str], dict[str, Any]]:
    try:
        first = build_outputs(repo, manifest_path)
        second = build_outputs(repo, manifest_path)
    except (OSError, ValueError, KeyError, json.JSONDecodeError) as exc:
        return [f"generator failed: {exc}"], {"generated_files": 0}
    errors = compare_outputs(repo, first)
    if first != second:
        errors.append("generator returned different bytes across repeated in-process runs")
    return errors, {"generated_files": len(first)}


def validate(repo: Path, manifest_path: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    try:
        manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        return [f"cannot load Stone Age manifest: {exc}"], {"status": "FAIL"}

    manifest_errors, manifest_summary = validate_manifest(manifest)
    errors.extend(manifest_errors)
    language_errors, language_summary = validate_core_language(repo)
    errors.extend(language_errors)
    parity_errors, parity_summary = validate_generated_parity(repo, manifest_path)
    errors.extend(parity_errors)
    quest_errors, quest_summary = validate_ftb_quests(repo, manifest)
    errors.extend(quest_errors)
    stage_errors, stage_summary, stages = validate_stages(repo, manifest)
    errors.extend(stage_errors)
    emi_errors, emi_summary = validate_emi_presentation(repo)
    errors.extend(emi_errors)
    advancement_errors, advancement_summary = validate_advancements(repo, manifest)
    errors.extend(advancement_errors)
    resource_errors, resource_summary = validate_resources(repo, manifest, stages)
    errors.extend(resource_errors)

    summary = {
        **manifest_summary,
        **language_summary,
        **parity_summary,
        **quest_summary,
        **stage_summary,
        **emi_summary,
        **advancement_summary,
        **resource_summary,
        "runtime_validation": "not_run_static_only",
        "status": "PASS" if not errors else "FAIL",
    }
    return errors, summary


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--manifest", type=Path)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args(argv)

    repo = args.repo.resolve()
    manifest_path = args.manifest.resolve() if args.manifest else repo / MANIFEST_REL
    errors, summary = validate(repo, manifest_path)
    report = {**summary, "errors": errors}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        "Validated Stone Age static content: "
        f"{summary['ftb_required_route']} required / {summary['ftb_quest_entries']} total quests, "
        f"{summary['access_stages']} access stages, {summary['hidden_advancements']} hidden advancements, "
        f"{summary['bypass_matrix_assertions']} bypass assertions, static-only PASS"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
