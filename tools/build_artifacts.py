#!/usr/bin/env python3
"""Build deterministic Modrinth client and provider-referenced server artifacts."""

from __future__ import annotations

import argparse
import hashlib
import json
import os
import shutil
import tempfile
import zipfile
from pathlib import Path
from typing import Iterable


VERSION = "0.0.4-prealpha"
CLIENT_NAME = "SevTech-But-Better-0.0.4-prealpha.mrpack"
SERVER_NAME = "SevTech-But-Better-0.0.4-prealpha-server.zip"
CORE_NAME = "sbb_core-0.0.4-prealpha.jar"
CHECKSUM_NAME = "SHA256SUMS.txt"
ZIP_TIME = (1980, 1, 1, 0, 0, 0)


def hash_file(path: Path, algorithm: str) -> str:
    digest = hashlib.new(algorithm)
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def deterministic_json(value: object) -> bytes:
    return (json.dumps(value, indent=2, sort_keys=True, ensure_ascii=False) + "\n").encode("utf-8")


def canonical_powershell_bytes(path: Path) -> bytes:
    """Return checkout-independent UTF-8/no-BOM PowerShell bytes with CRLF."""
    text = path.read_text(encoding="utf-8-sig")
    normalized = text.replace("\r\n", "\n").replace("\r", "\n")
    return normalized.replace("\n", "\r\n").encode("utf-8")


def source_files(pack: Path) -> Iterable[tuple[str, Path]]:
    for source_name in ("config", "kubejs"):
        source_root = pack / source_name
        for path in sorted((candidate for candidate in source_root.rglob("*") if candidate.is_file()), key=lambda item: item.as_posix()):
            yield path.relative_to(pack).as_posix(), path


def write_zip(path: Path, byte_entries: dict[str, bytes], file_entries: dict[str, Path]) -> None:
    names = set(byte_entries) | set(file_entries)
    if len(names) != len(byte_entries) + len(file_entries):
        raise ValueError("duplicate ZIP entry")
    temporary = path.with_name(f".{path.name}.tmp")
    if temporary.exists():
        temporary.unlink()
    with zipfile.ZipFile(temporary, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as archive:
        for name in sorted(names):
            data = byte_entries[name] if name in byte_entries else file_entries[name].read_bytes()
            info = zipfile.ZipInfo(name, ZIP_TIME)
            info.compress_type = zipfile.ZIP_DEFLATED
            info.create_system = 3
            info.external_attr = 0o100644 << 16
            archive.writestr(info, data, compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
    os.replace(temporary, path)


def modrinth_environment(environment: dict[str, str]) -> dict[str, str]:
    return {"client": environment["client"], "server": environment["server"]}


def build(repo: Path, core_jar: Path, output: Path) -> dict[str, object]:
    pack = repo / "pack"
    tools = repo / "tools"
    lock = json.loads((pack / "runtime-mods.lock.json").read_text(encoding="utf-8"))
    output.mkdir(parents=True, exist_ok=True)
    if not core_jar.is_file():
        raise FileNotFoundError(f"core JAR not found: {core_jar}")

    client_files = []
    for mod in sorted(lock["mods"], key=lambda entry: entry["filename"].lower()):
        client_files.append({
            "path": f"mods/{mod['filename']}",
            "hashes": {"sha1": mod["sha1"], "sha512": mod["sha512"]},
            "env": modrinth_environment(mod["pack_environment"]),
            "downloads": [mod["url"]],
            "fileSize": mod["size"],
        })
    modrinth_index = {
        "formatVersion": 1,
        "game": "minecraft",
        "versionId": VERSION,
        "name": "SevTech But Better",
        "summary": "A NeoForge 1.21.1 pre-alpha primitive-foundation slice with server-owned progression.",
        "files": client_files,
        "dependencies": {"minecraft": "1.21.1", "neoforge": "21.1.249"},
    }

    shared_files = {f"overrides/{relative}": path for relative, path in source_files(pack)}
    shared_files[f"overrides/mods/{CORE_NAME}"] = core_jar
    client_path = output / CLIENT_NAME
    write_zip(client_path, {"modrinth.index.json": deterministic_json(modrinth_index)}, shared_files)

    server_mods = [mod for mod in lock["mods"] if mod["pack_environment"]["server"] != "unsupported"]
    core_metadata = {
        "filename": CORE_NAME,
        "size": core_jar.stat().st_size,
        "sha256": hash_file(core_jar, "sha256"),
        "sha512": hash_file(core_jar, "sha512"),
        "redistribution": "first_party_bundled",
    }
    server_manifest = {
        "schema_version": 1,
        "name": "SevTech But Better dedicated server preparation",
        "version": VERSION,
        "target": lock["target"],
        "loader_installer": lock["loader_installer"],
        "mods": [
            {
                "name": mod["name"],
                "filename": mod["filename"],
                "size": mod["size"],
                "sha1": mod["sha1"],
                "sha512": mod["sha512"],
                "url": mod["url"],
                "provider_environment": mod["provider_environment"],
                "pack_environment": mod["pack_environment"],
                "redistribution": "provider_reference_only",
            }
            for mod in sorted(server_mods, key=lambda entry: entry["filename"].lower())
        ],
        "first_party_core": core_metadata,
        "eula_accepted": False,
        "server_started": False,
    }
    server_readme = (
        "SevTech But Better 0.0.4-prealpha server preparation\r\n"
        "\r\n"
        "This ZIP bundles only the first-party sbb_core JAR and pack-owned config/scripts.\r\n"
        "Third-party mods and NeoForge remain provider references with pinned hashes.\r\n"
        "OWNER_INSTALL_SERVER.ps1 may download and verify them when deliberately invoked.\r\n"
        "It creates an SBB managed-instance marker bound to the first-party core hash.\r\n"
        "OWNER_RUN_SERVER_SMOKE.ps1 accepts only that marker and proves SBB state across two clean cycles.\r\n"
        "Nothing here accepts the Minecraft EULA or starts a server.\r\n"
    ).encode("utf-8")
    server_files = {relative: path for relative, path in source_files(pack)}
    server_files[f"mods/{CORE_NAME}"] = core_jar
    server_tool_bytes = {
        name: canonical_powershell_bytes(tools / name)
        for name in ("OWNER_INSTALL_SERVER.ps1", "OWNER_RUN_SERVER_SMOKE.ps1", "Invoke-BoundedProcess.ps1")
    }
    server_path = output / SERVER_NAME
    write_zip(
        server_path,
        {
            "server-manifest.json": deterministic_json(server_manifest),
            "SERVER_README.txt": server_readme,
            **server_tool_bytes,
        },
        server_files,
    )

    core_output = output / CORE_NAME
    temporary_core = output / f".{CORE_NAME}.tmp"
    shutil.copyfile(core_jar, temporary_core)
    os.replace(temporary_core, core_output)
    checksums = {
        CLIENT_NAME: hash_file(client_path, "sha256"),
        SERVER_NAME: hash_file(server_path, "sha256"),
        CORE_NAME: hash_file(core_output, "sha256"),
    }
    checksum_bytes = "".join(f"{checksums[name]}  {name}\n" for name in sorted(checksums)).encode("utf-8")
    checksum_path = output / CHECKSUM_NAME
    with tempfile.NamedTemporaryFile("wb", dir=output, delete=False) as temporary_stream:
        temporary_stream.write(checksum_bytes)
        temporary_checksum = Path(temporary_stream.name)
    os.replace(temporary_checksum, checksum_path)
    return {
        "client": str(client_path),
        "server": str(server_path),
        "core": str(core_output),
        "checksums": checksums,
        "server_provider_mods": len(server_mods),
        "client_provider_mods": len(client_files),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--core-jar", type=Path, required=True)
    parser.add_argument("--output", type=Path, required=True)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    result = build(args.repo.resolve(), args.core_jar.resolve(), args.output.resolve())
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(result, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    print(json.dumps(result, indent=2, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
