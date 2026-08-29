#!/usr/bin/env python3
"""Dependency-free structural checks for the static GitHub Pages site."""

from __future__ import annotations

import sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import unquote, urlsplit


ROOT = Path(__file__).resolve().parent
HTML_FILES = (ROOT / "index.html", ROOT / "404.html")


class SiteParser(HTMLParser):
    def __init__(self) -> None:
        super().__init__(convert_charrefs=True)
        self.ids: set[str] = set()
        self.refs: list[tuple[str, str]] = []
        self.tags: list[str] = []
        self.text: list[str] = []

    def handle_starttag(self, tag: str, attrs: list[tuple[str, str | None]]) -> None:
        self.tags.append(tag)
        values = dict(attrs)
        if values.get("id"):
            self.ids.add(values["id"] or "")
        for name in ("href", "src"):
            if values.get(name):
                self.refs.append((name, values[name] or ""))

    def handle_data(self, data: str) -> None:
        self.text.append(data)


def check_html(path: Path) -> list[str]:
    errors: list[str] = []
    parser = SiteParser()
    raw = path.read_text(encoding="utf-8")
    parser.feed(raw)

    if path.name == "index.html":
        for required_tag in ("header", "nav", "main", "section", "footer"):
            if required_tag not in parser.tags:
                errors.append(f"{path.name}: missing semantic <{required_tag}> landmark")
        normalized_text = " ".join(" ".join(parser.text).split()).lower()
        for phrase in (
            "awaiting owner gameplay acceptance",
            "not affiliated",
            "the hungry night",
            "continuance engine",
            "no stolen-item provenance",
            "generated multi-age ruin",
            "live emi refresh",
        ):
            if phrase not in normalized_text:
                errors.append(f"{path.name}: required truth/design phrase is absent: {phrase!r}")
        if 'name="viewport"' not in raw:
            errors.append(f"{path.name}: viewport metadata missing")

    for kind, ref in parser.refs:
        parsed = urlsplit(ref)
        if parsed.scheme in {"http", "https", "mailto"} or ref.startswith("//"):
            if kind == "src":
                errors.append(f"{path.name}: remote runtime asset is forbidden: {ref}")
            continue
        if parsed.scheme or not parsed.path:
            if parsed.fragment and parsed.fragment not in parser.ids:
                errors.append(f"{path.name}: missing local fragment #{parsed.fragment}")
            continue
        target = (path.parent / unquote(parsed.path)).resolve()
        try:
            target.relative_to(ROOT)
        except ValueError:
            errors.append(f"{path.name}: local reference escapes site root: {ref}")
            continue
        if not target.exists():
            errors.append(f"{path.name}: missing local {kind} target: {ref}")

    return errors


def main() -> int:
    errors: list[str] = []
    for path in HTML_FILES:
        if not path.is_file():
            errors.append(f"missing required page: {path.name}")
        else:
            errors.extend(check_html(path))

    css = ROOT / "styles.css"
    script = ROOT / "app.js"
    mark = ROOT / "assets" / "civilization-mark.svg"
    for required in (css, script, mark, ROOT / ".nojekyll"):
        if not required.exists():
            errors.append(f"missing required asset: {required.relative_to(ROOT)}")
    if css.is_file() and "prefers-reduced-motion" not in css.read_text(encoding="utf-8"):
        errors.append("styles.css: reduced-motion handling missing")
    if script.is_file() and ("fetch(" in script.read_text(encoding="utf-8") or "XMLHttpRequest" in script.read_text(encoding="utf-8")):
        errors.append("app.js: network calls are not allowed")

    if errors:
        print("Site validation failed:", file=sys.stderr)
        for error in errors:
            print(f"- {error}", file=sys.stderr)
        return 1
    print(f"Site validation passed: {len(HTML_FILES)} pages, local assets, required truth labels, and reduced-motion coverage.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
