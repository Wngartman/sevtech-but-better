#!/usr/bin/env python3
"""Inspect SBB client/server artifacts for format, hashes, and redistribution boundaries."""

from __future__ import annotations

import argparse
import hashlib
import json
import sys
import zipfile
from pathlib import Path
from typing import Any

from build_artifacts import (
    CHECKSUM_NAME,
    CLIENT_NAME,
    CORE_NAME,
    SERVER_NAME,
    VERSION,
    ZIP_TIME,
    canonical_powershell_bytes,
    source_files,
)


def digest(path: Path, algorithm: str = "sha256") -> str:
    hasher = hashlib.new(algorithm)
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            hasher.update(chunk)
    return hasher.hexdigest()


def parse_checksums(path: Path) -> dict[str, str]:
    result: dict[str, str] = {}
    for line in path.read_text(encoding="utf-8").splitlines():
        checksum, separator, filename = line.partition("  ")
        if not separator or not filename or filename in result:
            raise ValueError(f"invalid checksum line: {line!r}")
        result[filename] = checksum
    return result


def inspect(repo: Path, dist: Path) -> tuple[list[str], dict[str, Any]]:
    errors: list[str] = []
    expected_names = {CLIENT_NAME, SERVER_NAME, CORE_NAME, CHECKSUM_NAME}
    found_names = {path.name for path in dist.iterdir() if path.is_file()} if dist.is_dir() else set()
    if found_names != expected_names:
        errors.append(f"dist file set mismatch: missing={sorted(expected_names-found_names)}, extra={sorted(found_names-expected_names)}")
    for name in expected_names:
        if not (dist / name).is_file():
            return errors or [f"missing artifact: {name}"], {"status": "FAIL"}

    try:
        checksums = parse_checksums(dist / CHECKSUM_NAME)
    except ValueError as exc:
        errors.append(str(exc))
        checksums = {}
    for name in (CLIENT_NAME, SERVER_NAME, CORE_NAME):
        actual = digest(dist / name)
        if checksums.get(name) != actual:
            errors.append(f"SHA256SUMS mismatch for {name}")

    lock = json.loads((repo / "pack/runtime-mods.lock.json").read_text(encoding="utf-8"))
    expected_mods = {mod["filename"]: mod for mod in lock["mods"]}
    expected_owned = {relative: path.read_bytes() for relative, path in source_files(repo / "pack")}
    expected_server_tools = {
        name: canonical_powershell_bytes(repo / "tools" / name)
        for name in ("OWNER_INSTALL_SERVER.ps1", "OWNER_RUN_SERVER_SMOKE.ps1", "Invoke-BoundedProcess.ps1")
    }
    core_hash = digest(dist / CORE_NAME)

    client_path = dist / CLIENT_NAME
    with zipfile.ZipFile(client_path) as archive:
        bad = archive.testzip()
        if bad:
            errors.append(f"client archive CRC failure: {bad}")
        names = archive.namelist()
        if names != sorted(names) or any(entry.date_time != ZIP_TIME for entry in archive.infolist()):
            errors.append("client archive ordering/timestamps are not deterministic")
        if "modrinth.index.json" not in names:
            errors.append("client archive lacks modrinth.index.json")
            client_index: dict[str, Any] = {}
        else:
            client_index = json.loads(archive.read("modrinth.index.json"))
        if client_index.get("formatVersion") != 1 or client_index.get("game") != "minecraft":
            errors.append("client archive is not Modrinth pack format version 1")
        if client_index.get("versionId") != VERSION:
            errors.append(f"client candidate version mismatch: {client_index.get('versionId')!r} != {VERSION!r}")
        if client_index.get("dependencies") != {"minecraft": "1.21.1", "neoforge": "21.1.249"}:
            errors.append("client dependency pins mismatch")
        indexed_mods = {Path(entry["path"]).name: entry for entry in client_index.get("files", [])}
        if set(indexed_mods) != set(expected_mods):
            errors.append(f"client provider file set mismatch: {sorted(set(indexed_mods) ^ set(expected_mods))}")
        for filename, mod in expected_mods.items():
            entry = indexed_mods.get(filename)
            if not entry:
                continue
            if entry.get("downloads") != [mod["url"]] or entry.get("hashes") != {"sha1": mod["sha1"], "sha512": mod["sha512"]}:
                errors.append(f"client provider reference mismatch: {filename}")
            if entry.get("fileSize") != mod["size"] or entry.get("env") != mod["pack_environment"]:
                errors.append(f"client provider size/environment mismatch: {filename}")
        bundled_jars = [name for name in names if name.lower().endswith(".jar")]
        if bundled_jars != [f"overrides/mods/{CORE_NAME}"]:
            errors.append(f"client bundles unexpected JARs: {bundled_jars}")
        if bundled_jars and hashlib.sha256(archive.read(bundled_jars[0])).hexdigest() != core_hash:
            errors.append("client embedded core JAR differs from standalone core artifact")
        if any(name.startswith("overrides/overrides/") for name in names):
            errors.append("client archive contains double-overrides paths")
        expected_client_owned = {f"overrides/{relative}" for relative in expected_owned}
        actual_client_owned = {
            name for name in names
            if name.startswith("overrides/config/") or name.startswith("overrides/kubejs/")
        }
        if actual_client_owned != expected_client_owned:
            errors.append(
                "client pack-owned file set mismatch: "
                f"missing={sorted(expected_client_owned-actual_client_owned)}, "
                f"extra={sorted(actual_client_owned-expected_client_owned)}"
            )
        for relative, expected_bytes in expected_owned.items():
            archived_name = f"overrides/{relative}"
            if archived_name in names and archive.read(archived_name) != expected_bytes:
                errors.append(f"client pack-owned bytes mismatch: {archived_name}")

    server_path = dist / SERVER_NAME
    with zipfile.ZipFile(server_path) as archive:
        bad = archive.testzip()
        if bad:
            errors.append(f"server archive CRC failure: {bad}")
        names = archive.namelist()
        if names != sorted(names) or any(entry.date_time != ZIP_TIME for entry in archive.infolist()):
            errors.append("server archive ordering/timestamps are not deterministic")
        required = {"server-manifest.json", "SERVER_README.txt", "OWNER_INSTALL_SERVER.ps1", "OWNER_RUN_SERVER_SMOKE.ps1", "Invoke-BoundedProcess.ps1", f"mods/{CORE_NAME}"}
        if not required.issubset(names):
            errors.append(f"server archive missing entries: {sorted(required-set(names))}")
        for name, expected_bytes in expected_server_tools.items():
            if name in names and archive.read(name) != expected_bytes:
                errors.append(f"server owner-tool bytes mismatch: {name}")
        manifest = json.loads(archive.read("server-manifest.json")) if "server-manifest.json" in names else {}
        if manifest.get("version") != VERSION:
            errors.append(f"server candidate version mismatch: {manifest.get('version')!r} != {VERSION!r}")
        if manifest.get("target") != lock["target"] or manifest.get("loader_installer") != lock["loader_installer"]:
            errors.append("server manifest target/loader mismatch")
        expected_server_mods = {name for name, mod in expected_mods.items() if mod["pack_environment"]["server"] != "unsupported"}
        manifest_mods = {mod["filename"] for mod in manifest.get("mods", [])}
        if manifest_mods != expected_server_mods:
            errors.append(f"server provider file set mismatch: {sorted(manifest_mods ^ expected_server_mods)}")
        if manifest.get("eula_accepted") is not False or manifest.get("server_started") is not False:
            errors.append("server manifest falsely reports EULA acceptance or execution")
        bundled_jars = [name for name in names if name.lower().endswith(".jar")]
        if bundled_jars != [f"mods/{CORE_NAME}"]:
            errors.append(f"server bundles unexpected JARs: {bundled_jars}")
        if bundled_jars and hashlib.sha256(archive.read(bundled_jars[0])).hexdigest() != core_hash:
            errors.append("server embedded core JAR differs from standalone core artifact")
        forbidden_names = [name for name in names if name.lower() in {"eula.txt", "server.jar", "run.bat", "run.sh"}]
        if forbidden_names:
            errors.append(f"server archive contains execution/EULA state: {forbidden_names}")
        expected_server_owned = set(expected_owned)
        actual_server_owned = {
            name for name in names
            if name.startswith("config/") or name.startswith("kubejs/")
        }
        if actual_server_owned != expected_server_owned:
            errors.append(
                "server pack-owned file set mismatch: "
                f"missing={sorted(expected_server_owned-actual_server_owned)}, "
                f"extra={sorted(actual_server_owned-expected_server_owned)}"
            )
        for relative, expected_bytes in expected_owned.items():
            if relative in names and archive.read(relative) != expected_bytes:
                errors.append(f"server pack-owned bytes mismatch: {relative}")

    report = {
        "status": "PASS" if not errors else "FAIL",
        "errors": errors,
        "artifacts": {
            name: {"sha256": digest(dist / name), "size": (dist / name).stat().st_size}
            for name in (CLIENT_NAME, SERVER_NAME, CORE_NAME, CHECKSUM_NAME)
        },
        "client_provider_mods": len(expected_mods),
        "server_provider_mods": sum(1 for mod in expected_mods.values() if mod["pack_environment"]["server"] != "unsupported"),
        "third_party_jars_bundled": 0,
        "pack_owned_files_verified": len(expected_owned),
        "server_owner_tool_files_verified": len(expected_server_tools),
        "eula_accepted": False,
        "minecraft_or_server_executed": False,
    }
    return errors, report


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--dist", type=Path, default=Path(__file__).resolve().parents[1] / "dist")
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    errors, report = inspect(args.repo.resolve(), args.dist.resolve())
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        f"Artifact inspection PASS: client={report['client_provider_mods']} provider refs, "
        f"server={report['server_provider_mods']} provider refs, third-party JARs bundled=0"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
