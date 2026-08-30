from __future__ import annotations

import struct
import sys
import unittest
import zlib
from pathlib import Path


REPO = Path(__file__).resolve().parents[2]
sys.path.insert(0, str(REPO / "tools"))

from validate_provider_assets import AssetError, REQUIRED_ASSETS, inspect_png  # noqa: E402


def rgba_png(alpha: list[int]) -> bytes:
    width = len(alpha)
    ihdr = struct.pack(">IIBBBBB", width, 1, 8, 6, 0, 0, 0)
    pixels = b"\x00" + b"".join(bytes((80, 120, 40, value)) for value in alpha)

    def chunk(kind: bytes, data: bytes) -> bytes:
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data))

    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", ihdr) + chunk(b"IDAT", zlib.compress(pixels)) + chunk(b"IEND", b"")


class ProviderAssetTests(unittest.TestCase):
    def test_exact_opening_asset_contract_is_bounded(self) -> None:
        self.assertEqual(
            {
                "primitivestart": (
                    "primitivestart",
                    ("flint_hatchet", "flint_knife", "plant_fiber", "twine"),
                ),
                "simple-knapping": (
                    "simpleknapping",
                    ("flint_axe_head", "flint_knife_blade"),
                ),
            },
            REQUIRED_ASSETS,
        )

    def test_binary_alpha_scan_counts_item_silhouette(self) -> None:
        result = inspect_png(rgba_png([0, 255, 255]), "binary")
        self.assertEqual(0, result["partial_alpha_pixels"])
        self.assertEqual(1, result["transparent_pixels"])
        self.assertEqual(2, result["opaque_pixels"])

    def test_partial_alpha_is_detected(self) -> None:
        result = inspect_png(rgba_png([0, 127, 255]), "partial")
        self.assertEqual(1, result["partial_alpha_pixels"])

    def test_corrupt_png_is_rejected(self) -> None:
        with self.assertRaises(AssetError):
            inspect_png(b"not a png", "bad")


if __name__ == "__main__":
    unittest.main()
