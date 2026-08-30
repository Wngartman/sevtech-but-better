#!/usr/bin/env python3
"""Scan supplied Minecraft logs for fatal SBB integration markers without launching the game."""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Iterable, Pattern


DEFAULT_MAX_BYTES = 128 * 1024 * 1024
DEFAULT_MAX_FINDINGS = 200


@dataclass(frozen=True)
class Marker:
    category: str
    code: str
    expression: Pattern[str]


@dataclass(frozen=True)
class Finding:
    category: str
    code: str
    path: str
    line: int


def _marker(category: str, code: str, expression: str) -> Marker:
    return Marker(category, code, re.compile(expression, re.IGNORECASE))


MARKERS = (
    _marker(
        "kubejs", "KUBEJS_FATAL_CONTEXT",
        r"(?:kubejs|lootjs).*(?:syntaxerror|referenceerror|typeerror|error (?:in|loading)|failed(?!\s+recipes\b)|failure|exception|could not|couldn't|unable to)",
    ),
    _marker(
        "kubejs", "KUBEJS_FAILED_RECIPE_COUNT",
        r"(?:kubejs|lootjs).*\b[1-9]\d*\s+failed recipes?\b",
    ),
    _marker(
        "kubejs", "SCRIPT_EXCEPTION",
        r"(?:syntaxerror|referenceerror|typeerror).*(?:kubejs|lootjs|(?:startup|server|client)_scripts|\.js(?::|\s))",
    ),
    _marker(
        "kubejs", "SCRIPT_LOAD_FAILURE",
        r"(?:failed|error).*(?:load|loading|evaluate|evaluating|parse|parsing).*(?:kubejs|lootjs|script)",
    ),
    _marker(
        "kubejs", "SCRIPT_ERROR_COUNT",
        r"(?:startup|server|client) script errors?\s*[:=]\s*[1-9]\d*",
    ),
    _marker(
        "kubejs", "SCRIPT_FILE_FAILURE",
        r"(?:error|exception|failed).*(?:(?:startup|server|client)_scripts[/\\].*\.js|\.js[#:]\d+)",
    ),
    _marker(
        "stage", "PROGRESSION_MANIFEST_REJECTED",
        r"(?:rejected progression manifest|expected exactly one sbb_core progression manifest|invalid progression manifest|unsupported progression schema)",
    ),
    _marker(
        "stage", "WORLD_DATA_TOO_NEW",
        r"world data version\s+\d+\s+is newer than supported",
    ),
    _marker(
        "stage", "PERSISTED_STATE_REJECTED",
        r"(?:skipping invalid authored hearth|skipping player state without UUID|skipping unknown persisted crime type)",
    ),
    _marker(
        "stage", "STAGE_AUTHORITY_MISMATCH",
        r"civilization authority=(?!custom:sbb_core\b)[^\s]+",
    ),
    _marker(
        "stage", "SBB_AUDIT_FINDING",
        r"\bAUDIT:\s*\S",
    ),
    _marker(
        "stage", "STAGE_OPERATION_FAILURE",
        r"(?:stage|progression).*(?:load|sync|transition).*(?:fatal|failed|failure|exception)",
    ),
    _marker(
        "compat", "MIXIN_APPLY_FAILURE",
        r"(?:mixin apply failed|critical injection failure|invalidmixinexception|mixin.*(?:failed injection check|unexpected critical error))",
    ),
    _marker(
        "compat", "RECIPE_VIEWER_RELOAD_FAILURE",
        r"(?:emi caught an exception while baking search|failed to load plugin from .*\b(?:emi|jei)\b|progressivestages.*failed to trigger emi reload|itememistack\.client\.level)",
    ),
    _marker(
        "registry", "BOUNDARY_UNLISTED",
        r"\bBOUNDARY_UNLISTED:\s*\S",
    ),
    _marker(
        "registry", "BOUNDARY_UNLISTED_TOTAL",
        r"registry classification totals:.*boundary-unlisted\s*=\s*[1-9]\d*",
    ),
    _marker(
        "registry", "REGISTRY_LOAD_FAILURE",
        r"(?:failed to load registr(?:y|ies)|registry remap(?:ping)? failed|unbound values? in registr(?:y|ies)|registry object not present|unknown registry key|errors? during registry creation)",
    ),
    _marker(
        "ftb_quests", "FTB_QUESTS_FAILURE",
        r"(?:ftb[ _-]?quests?|ftbquests).*(?:fatal|error|failed|failure|exception|could not|couldn't|unable to|invalid)",
    ),
    _marker(
        "ftb_quests", "FTB_QUESTS_FAILURE_REVERSED",
        r"(?:fatal|error|failed|failure|exception|could not|couldn't|unable to|invalid).*(?:ftb[ _-]?quests?|ftbquests)",
    ),
    _marker(
        "datapack", "DATAPACK_LOAD_FAILURE",
        r"(?:failed to load data ?packs?|errors? in currently selected data ?packs?|data ?pack validation failed|failed to load registries due to above errors)",
    ),
    _marker(
        "datapack", "DATA_RESOURCE_PARSE_FAILURE",
        r"(?:couldn't|could not|failed to) (?:load|parse) (?:data file|tag|recipe|advancement|loot table)",
    ),
    _marker(
        "config", "CONFIG_SCHEMA_CORRECTION",
        r"configuration file .* is not correct\. correcting",
    ),
    _marker(
        "stage", "SHOWCASE_STAGE_FALLBACK",
        r"(?:no stage files found, generating defaults|generated showcase stage file)",
    ),
    _marker(
        "asset", "MODEL_LOAD_FAILURE",
        r"(?:exception loading blockstate definition|missing textures? in model)",
    ),
)


# These are successful loader/debug operations whose method names, signatures, or
# jar filenames can contain words such as "failed", "exception", or "ftbquests".
# Keep the exclusions tied to the emitting logger, level, and complete diagnostic
# shape so similarly worded real failures still reach the fatal markers above.
BENIGN_DIAGNOSTICS = tuple(re.compile(expression) for expression in (
    r"/TRACE\] \[net\.neoforged\.fml\.loading\.moddiscovery\.locators\.JarInJarDependencyLocator/\]: Failed to load resource META-INF[\\/]jarjar[\\/]metadata\.json from \S+, it does not contain dependency information\.\s*$",
    r"/DEBUG\] \[net\.neoforged\.fml\.javafmlmod\.AutomaticEventSubscriber/LOADING\]: Subscribing method .+ to the event bus of mod \S+\s*$",
    r"/DEBUG\] \[mixin/\]: Renaming synthetic method .+ in \S+\.mixins\.json:\S+ from mod \S+\s*$",
))


def _is_benign_diagnostic(line: str) -> bool:
    return any(expression.search(line) for expression in BENIGN_DIAGNOSTICS)


def scan_paths(
    paths: Iterable[Path],
    *,
    max_bytes: int = DEFAULT_MAX_BYTES,
    max_findings: int = DEFAULT_MAX_FINDINGS,
) -> tuple[list[Finding], list[str], int]:
    findings: list[Finding] = []
    input_errors: list[str] = []
    scanned_lines = 0
    for supplied in paths:
        path = supplied.resolve()
        if not path.is_file():
            input_errors.append(f"missing runtime log: {path}")
            continue
        try:
            size = path.stat().st_size
        except OSError as failure:
            input_errors.append(f"cannot stat runtime log {path}: {failure}")
            continue
        if size > max_bytes:
            input_errors.append(f"runtime log exceeds {max_bytes} byte scan limit: {path}")
            continue
        try:
            with path.open("r", encoding="utf-8", errors="replace") as stream:
                for line_number, line in enumerate(stream, start=1):
                    scanned_lines += 1
                    if _is_benign_diagnostic(line):
                        continue
                    for marker in MARKERS:
                        if marker.expression.search(line):
                            findings.append(Finding(marker.category, marker.code, path.as_posix(), line_number))
                            break
                    if len(findings) >= max_findings:
                        input_errors.append(f"finding limit {max_findings} reached; scan is incomplete")
                        return findings, input_errors, scanned_lines
        except OSError as failure:
            input_errors.append(f"cannot read runtime log {path}: {failure}")
    return findings, input_errors, scanned_lines


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("logs", nargs="+", type=Path, help="latest.log/debug.log paths supplied by the owner")
    parser.add_argument("--report", type=Path)
    parser.add_argument("--max-bytes", type=int, default=DEFAULT_MAX_BYTES)
    parser.add_argument("--max-findings", type=int, default=DEFAULT_MAX_FINDINGS)
    args = parser.parse_args(argv)
    if args.max_bytes < 1 or args.max_findings < 1:
        parser.error("scan limits must be positive")
    findings, input_errors, scanned_lines = scan_paths(
        args.logs, max_bytes=args.max_bytes, max_findings=args.max_findings,
    )
    report = {
        "findings": [asdict(item) for item in findings],
        "input_errors": input_errors,
        "log_count": len(args.logs),
        "marker_categories": sorted({marker.category for marker in MARKERS}),
        "scanned_lines": scanned_lines,
        "status": "PASS" if not findings and not input_errors else "FAIL",
    }
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    for failure in input_errors:
        print(f"ERROR: {failure}", file=sys.stderr)
    for finding in findings:
        print(
            f"{finding.path}:{finding.line}: {finding.category}/{finding.code}",
            file=sys.stderr,
        )
    if findings or input_errors:
        return 1
    print(f"Scanned {len(args.logs)} supplied runtime log(s), {scanned_lines} lines: PASS")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
