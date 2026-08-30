#!/usr/bin/env python3
"""Validate a real Packwiz refresh/export performed in an isolated pack copy."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import tomllib
import zipfile
from pathlib import Path
from typing import Any


def validate(repo: Path, staging_pack: Path, export: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    source_pack = repo / "pack"
    lock = json.loads((source_pack / "runtime-mods.lock.json").read_text(encoding="utf-8"))
    with (source_pack / "pack.toml").open("rb") as stream:
        pack_version = tomllib.load(stream)["version"]

    source_index = source_pack / "index.toml"
    staging_index = staging_pack / "index.toml"
    if not staging_index.is_file():
        errors.append("isolated Packwiz refresh did not produce index.toml")
    elif staging_index.read_bytes() != source_index.read_bytes():
        errors.append("Packwiz refresh changed index.toml; committed Packwiz index is stale")

    expected_mods = {mod["filename"]: mod for mod in lock["mods"]}
    expected_owned: dict[str, bytes] = {}
    for root_name in ("config", "kubejs"):
        root = source_pack / root_name
        for path in sorted(candidate for candidate in root.rglob("*") if candidate.is_file()):
            relative = path.relative_to(source_pack).as_posix()
            expected_owned[f"overrides/{relative}"] = path.read_bytes()

    if not export.is_file():
        return [*errors, "Packwiz Modrinth export was not created"], {"status": "FAIL"}

    try:
        with zipfile.ZipFile(export) as archive:
            bad = archive.testzip()
            if bad:
                errors.append(f"Packwiz export CRC failure: {bad}")
            names = archive.namelist()
            if len(names) != len(set(names)):
                errors.append("Packwiz export contains duplicate ZIP entries")
            if "modrinth.index.json" not in names:
                return [*errors, "Packwiz export lacks modrinth.index.json"], {"status": "FAIL"}
            index = json.loads(archive.read("modrinth.index.json"))
            if index.get("formatVersion") != 1 or index.get("game") != "minecraft":
                errors.append("Packwiz export is not Modrinth format version 1")
            if index.get("versionId") != pack_version:
                errors.append(f"Packwiz export candidate version mismatch: {index.get('versionId')!r} != {pack_version!r}")
            if index.get("dependencies") != {"minecraft": "1.21.1", "neoforge": "21.1.249"}:
                errors.append("Packwiz export dependency pins mismatch")

            # Packwiz cannot encode CurseForge-identified downloads as native
            # Modrinth-provider entries and falls back to embedding the exact files in its temporary
            # diagnostic export. The
            # canonical SBB artifact builder is separately required to keep every third-party
            # files as provider references; here we verify Packwiz's three unavoidable FTB fallback
            # bytes exactly instead of mistaking the tool limitation for an unbounded bundle.
            packwiz_fallbacks = {
                filename: mod for filename, mod in expected_mods.items() if mod.get("provider") == "curseforge"
            }
            expected_provider_mods = {
                filename: mod for filename, mod in expected_mods.items() if filename not in packwiz_fallbacks
            }
            actual_mods = {Path(entry.get("path", "")).name: entry for entry in index.get("files", [])}
            if set(actual_mods) != set(expected_provider_mods):
                errors.append(
                    f"Packwiz export provider set mismatch: {sorted(set(actual_mods) ^ set(expected_provider_mods))}"
                )
            for filename, mod in expected_provider_mods.items():
                entry = actual_mods.get(filename)
                if not entry:
                    continue
                if entry.get("downloads") != [mod["url"]]:
                    errors.append(f"Packwiz export provider URL mismatch: {filename}")
                if entry.get("hashes") != {"sha1": mod["sha1"], "sha512": mod["sha512"]}:
                    errors.append(f"Packwiz export provider hash mismatch: {filename}")
                if entry.get("fileSize") != mod["size"] or entry.get("env") != mod["pack_environment"]:
                    errors.append(f"Packwiz export provider size/environment mismatch: {filename}")

            actual_owned = {
                name for name in names
                if name.startswith("overrides/config/") or name.startswith("overrides/kubejs/")
            }
            if actual_owned != set(expected_owned):
                errors.append(
                    "Packwiz export pack-owned file set mismatch: "
                    f"missing={sorted(set(expected_owned)-actual_owned)}, extra={sorted(actual_owned-set(expected_owned))}"
                )
            for name in sorted(actual_owned & set(expected_owned)):
                if archive.read(name) != expected_owned[name]:
                    errors.append(f"Packwiz export pack-owned bytes mismatch: {name}")

            bundled_jars = sorted(name for name in names if name.lower().endswith(".jar"))
            expected_fallback_paths = sorted(f"overrides/mods/{filename}" for filename in packwiz_fallbacks)
            if bundled_jars != expected_fallback_paths:
                errors.append(
                    "Packwiz validation export fallback JAR set mismatch: "
                    f"missing={sorted(set(expected_fallback_paths)-set(bundled_jars))}, "
                    f"extra={sorted(set(bundled_jars)-set(expected_fallback_paths))}"
                )
            for filename, mod in packwiz_fallbacks.items():
                path = f"overrides/mods/{filename}"
                if path not in names:
                    continue
                data = archive.read(path)
                if len(data) != mod["size"]:
                    errors.append(f"Packwiz fallback size mismatch: {filename}")
                if hashlib.sha1(data).hexdigest() != mod["sha1"] or hashlib.sha512(data).hexdigest() != mod["sha512"]:
                    errors.append(f"Packwiz fallback hash mismatch: {filename}")
    except (OSError, zipfile.BadZipFile, json.JSONDecodeError) as exc:
        errors.append(f"Packwiz validation export could not be inspected: {type(exc).__name__}")

    report = {
        "status": "PASS" if not errors else "FAIL",
        "errors": errors,
        "provider_references": len(expected_mods) - len([mod for mod in expected_mods.values() if mod.get("provider") == "curseforge"]),
        "verified_curseforge_packwiz_fallbacks": len([mod for mod in expected_mods.values() if mod.get("provider") == "curseforge"]),
        "pack_owned_files": len(expected_owned),
        "isolated_refresh_matches_source_index": not any("index.toml" in error for error in errors),
        "diagnostic_export_third_party_jars_bundled": len(
            [mod for mod in expected_mods.values() if mod.get("provider") == "curseforge"]
        ),
    }
    return errors, report


def main() -> int:
    if sys.version_info < (3, 11):
        print("ERROR: Python 3.11 or newer is required.", file=sys.stderr)
        return 2
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--staging-pack", type=Path, required=True)
    parser.add_argument("--export", type=Path, required=True)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    errors, report = validate(args.repo.resolve(), args.staging_pack.resolve(), args.export.resolve())
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        f"Isolated Packwiz refresh/export PASS: {report['provider_references']} native provider refs, "
        f"{report['verified_curseforge_packwiz_fallbacks']} exact-hash CurseForge tool fallbacks, "
        f"{report['pack_owned_files']} pack-owned files; canonical candidate bundling is validated separately"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
