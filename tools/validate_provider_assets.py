#!/usr/bin/env python3
"""Validate the effective first-hour provider item art without image libraries."""

from __future__ import annotations

import argparse
import hashlib
import json
import struct
import tempfile
import urllib.request
import zipfile
import zlib
from pathlib import Path
from typing import Any


PNG_SIGNATURE = b"\x89PNG\r\n\x1a\n"
REQUIRED_ASSETS: dict[str, tuple[str, tuple[str, ...]]] = {
    "primitivestart": (
        "primitivestart",
        ("flint_hatchet", "flint_knife", "plant_fiber", "twine"),
    ),
    "simple-knapping": (
        "simpleknapping",
        ("flint_axe_head", "flint_knife_blade"),
    ),
}
HANDHELD_ITEMS = frozenset({"primitivestart:flint_hatchet", "primitivestart:flint_knife"})


class AssetError(ValueError):
    pass


def _paeth(left: int, up: int, upper_left: int) -> int:
    estimate = left + up - upper_left
    left_distance = abs(estimate - left)
    up_distance = abs(estimate - up)
    upper_left_distance = abs(estimate - upper_left)
    if left_distance <= up_distance and left_distance <= upper_left_distance:
        return left
    return up if up_distance <= upper_left_distance else upper_left


def inspect_png(data: bytes, label: str = "image") -> dict[str, int]:
    if not data.startswith(PNG_SIGNATURE):
        raise AssetError(f"{label}: invalid PNG signature")
    offset = len(PNG_SIGNATURE)
    ihdr: bytes | None = None
    idat = bytearray()
    transparency = b""
    while offset < len(data):
        if offset + 12 > len(data):
            raise AssetError(f"{label}: truncated PNG chunk")
        length = struct.unpack(">I", data[offset : offset + 4])[0]
        chunk_type = data[offset + 4 : offset + 8]
        chunk_data = data[offset + 8 : offset + 8 + length]
        if offset + 12 + length > len(data):
            raise AssetError(f"{label}: truncated {chunk_type.decode('ascii', 'replace')} chunk")
        expected_crc = struct.unpack(">I", data[offset + 8 + length : offset + 12 + length])[0]
        actual_crc = zlib.crc32(chunk_type + chunk_data) & 0xFFFF_FFFF
        if actual_crc != expected_crc:
            raise AssetError(f"{label}: corrupt {chunk_type.decode('ascii', 'replace')} chunk")
        if chunk_type == b"IHDR":
            ihdr = chunk_data
        elif chunk_type == b"IDAT":
            idat.extend(chunk_data)
        elif chunk_type == b"tRNS":
            transparency = chunk_data
        elif chunk_type == b"IEND":
            break
        offset += length + 12

    if ihdr is None or len(ihdr) != 13:
        raise AssetError(f"{label}: missing or invalid IHDR")
    width, height, bit_depth, color_type, compression, filtering, interlace = struct.unpack(
        ">IIBBBBB", ihdr
    )
    if width < 1 or height < 1:
        raise AssetError(f"{label}: empty image")
    if bit_depth != 8 or compression != 0 or filtering != 0 or interlace != 0:
        raise AssetError(
            f"{label}: only non-interlaced 8-bit PNG is supported "
            f"(bit_depth={bit_depth}, interlace={interlace})"
        )
    channels_by_color_type = {0: 1, 2: 3, 3: 1, 4: 2, 6: 4}
    if color_type not in channels_by_color_type:
        raise AssetError(f"{label}: unsupported PNG color type {color_type}")
    channels = channels_by_color_type[color_type]
    stride = width * channels
    try:
        filtered = zlib.decompress(bytes(idat))
    except zlib.error as exc:
        raise AssetError(f"{label}: invalid compressed pixels: {exc}") from exc
    if len(filtered) != height * (stride + 1):
        raise AssetError(f"{label}: unexpected decompressed pixel length")

    rows: list[bytes] = []
    previous = bytearray(stride)
    cursor = 0
    for _ in range(height):
        filter_type = filtered[cursor]
        source = filtered[cursor + 1 : cursor + 1 + stride]
        cursor += stride + 1
        row = bytearray(stride)
        for index, raw in enumerate(source):
            left = row[index - channels] if index >= channels else 0
            up = previous[index]
            upper_left = previous[index - channels] if index >= channels else 0
            if filter_type == 0:
                value = raw
            elif filter_type == 1:
                value = raw + left
            elif filter_type == 2:
                value = raw + up
            elif filter_type == 3:
                value = raw + ((left + up) // 2)
            elif filter_type == 4:
                value = raw + _paeth(left, up, upper_left)
            else:
                raise AssetError(f"{label}: unsupported row filter {filter_type}")
            row[index] = value & 0xFF
        rows.append(bytes(row))
        previous = row

    alpha: list[int]
    if color_type == 6:
        alpha = [row[index] for row in rows for index in range(3, stride, 4)]
    elif color_type == 4:
        alpha = [row[index] for row in rows for index in range(1, stride, 2)]
    elif color_type == 3:
        alpha = [
            transparency[index] if index < len(transparency) else 255
            for row in rows
            for index in row
        ]
    else:
        # True-colour/grayscale tRNS represents a single fully transparent key;
        # it cannot create partial alpha.
        alpha = [255] * (width * height)

    return {
        "width": width,
        "height": height,
        "opaque_pixels": sum(value == 255 for value in alpha),
        "transparent_pixels": sum(value == 0 for value in alpha),
        "partial_alpha_pixels": sum(0 < value < 255 for value in alpha),
    }


def _download(url: str, target: Path) -> None:
    request = urllib.request.Request(url, headers={"User-Agent": "sevtech-but-better-asset-audit/0.0.4"})
    with urllib.request.urlopen(request, timeout=60) as response, target.open("wb") as stream:
        while chunk := response.read(1024 * 1024):
            stream.write(chunk)


def validate_provider_assets(
    repo: Path,
    mods_dir: Path | None = None,
    download: bool = False,
) -> tuple[list[str], dict[str, Any]]:
    lock_path = repo / "pack/runtime-mods.lock.json"
    lock = json.loads(lock_path.read_text(encoding="utf-8"))
    locked = {entry["slug"]: entry for entry in lock["mods"]}
    errors: list[str] = []
    audited: list[dict[str, Any]] = []

    temporary: tempfile.TemporaryDirectory[str] | None = None
    if download:
        temporary = tempfile.TemporaryDirectory(prefix="sbb-provider-assets-")
        mods_dir = Path(temporary.name)
    if mods_dir is None:
        raise AssetError("provide --mods-dir or --download")

    try:
        for slug, (namespace, item_names) in REQUIRED_ASSETS.items():
            entry = locked.get(slug)
            if entry is None:
                errors.append(f"{slug}: missing from exact runtime lock")
                continue
            jar_path = mods_dir / entry["filename"]
            if download:
                try:
                    _download(entry["url"], jar_path)
                except OSError as exc:
                    errors.append(f"{slug}: download failed: {exc}")
                    continue
            if not jar_path.is_file():
                errors.append(f"{slug}: missing exact JAR {jar_path}")
                continue
            digest = hashlib.sha512(jar_path.read_bytes()).hexdigest()
            if digest != entry["sha512"]:
                errors.append(f"{slug}: SHA-512 differs for {entry['filename']}")
                continue
            try:
                archive = zipfile.ZipFile(jar_path)
            except (OSError, zipfile.BadZipFile) as exc:
                errors.append(f"{slug}: unreadable JAR: {exc}")
                continue
            with archive:
                for item_name in item_names:
                    texture_member = f"assets/{namespace}/textures/item/{item_name}.png"
                    model_member = f"assets/{namespace}/models/item/{item_name}.json"
                    override_texture = repo / "pack/kubejs" / texture_member
                    override_model = repo / "pack/kubejs" / model_member
                    try:
                        texture = (
                            override_texture.read_bytes()
                            if override_texture.is_file()
                            else archive.read(texture_member)
                        )
                        model = json.loads(
                            (
                                override_model.read_text(encoding="utf-8")
                                if override_model.is_file()
                                else archive.read(model_member).decode("utf-8")
                            )
                        )
                        image = inspect_png(texture, f"{slug}:{item_name}")
                    except (OSError, KeyError, UnicodeDecodeError, json.JSONDecodeError, AssetError) as exc:
                        errors.append(f"{slug}:{item_name}: {exc}")
                        continue
                    expected_texture = f"{namespace}:item/{item_name}"
                    item_id = f"{namespace}:{item_name}"
                    expected_parent = (
                        "minecraft:item/handheld" if item_id in HANDHELD_ITEMS else "minecraft:item/generated"
                    )
                    if model.get("parent") != expected_parent:
                        errors.append(f"{slug}:{item_name}: model parent is not {expected_parent}")
                    if model.get("textures", {}).get("layer0") != expected_texture:
                        errors.append(f"{slug}:{item_name}: layer0 does not reference {expected_texture}")
                    if (image["width"], image["height"]) != (16, 16):
                        errors.append(f"{slug}:{item_name}: texture is not 16x16")
                    if image["partial_alpha_pixels"]:
                        errors.append(
                            f"{slug}:{item_name}: {image['partial_alpha_pixels']} unintended partial-alpha pixels"
                        )
                    if not image["opaque_pixels"] or not image["transparent_pixels"]:
                        errors.append(f"{slug}:{item_name}: item silhouette lacks opaque or transparent pixels")
                    audited.append(
                        {
                            "item": item_id,
                            "jar": entry["filename"],
                            "jar_sha512": digest,
                            "model_source": "pack_override" if override_model.is_file() else "provider",
                            "texture_source": "pack_override" if override_texture.is_file() else "provider",
                            **image,
                        }
                    )
    finally:
        if temporary is not None:
            temporary.cleanup()

    return errors, {
        "status": "PASS" if not errors else "FAIL",
        "audited_asset_count": len(audited),
        "assets": audited,
        "rule": "16x16 generated or handheld item model with binary alpha only",
        "runtime_boundary": "provider_bytes_and_model_references_only_live_render_still_required",
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    source = parser.add_mutually_exclusive_group(required=True)
    source.add_argument("--mods-dir", type=Path)
    source.add_argument("--download", action="store_true")
    parser.add_argument("--report", type=Path)
    args = parser.parse_args(argv)
    try:
        errors, summary = validate_provider_assets(
            args.repo.resolve(),
            args.mods_dir.resolve() if args.mods_dir else None,
            args.download,
        )
    except (OSError, ValueError, KeyError, TypeError, json.JSONDecodeError) as exc:
        errors, summary = [str(exc)], {"status": "FAIL"}
    result = {"summary": summary, "errors": errors}
    rendered = json.dumps(result, indent=2, sort_keys=True) + "\n"
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(rendered, encoding="utf-8")
    print(rendered, end="")
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
