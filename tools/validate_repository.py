#!/usr/bin/env python3
"""Read-only repository hygiene, site, link, secret, path, and wrapper checks."""

from __future__ import annotations

import argparse
import hashlib
import json
import re
import shutil
import subprocess
import sys
from pathlib import Path
from urllib.parse import unquote, urlsplit

from validate_kubejs_scripts import GRAMMAR_NAME, validate_paths as validate_kubejs_paths


EXPECTED_WRAPPER_SHA256 = "423cb469ccc0ecc31f0e4e1c309976198ccb734cdcbb7029d4bda0f18f57e8d9"
EXPECTED_DISTRIBUTION_SHA256 = "72f44c9f8ebcb1af43838f45ee5c4aa9c5444898b3468ab3f4af7b6076c5bc3f"
EXPECTED_DISTRIBUTION_URL = "https://services.gradle.org/distributions/gradle-9.2.1-bin.zip"
TEXT_SUFFIXES = {
    ".bat", ".css", ".gradle", ".html", ".java", ".js", ".json", ".md",
    ".properties", ".ps1", ".py", ".svg", ".toml", ".txt", ".yaml", ".yml",
}
SECRET_PATTERNS = {
    "private_key": re.compile(r"-----BEGIN (?:RSA |EC |OPENSSH |DSA )?PRIVATE KEY-----"),
    "github_token": re.compile(r"\bgh[pousr]_[A-Za-z0-9]{30,}\b"),
    "openai_key": re.compile(r"\bsk-[A-Za-z0-9_-]{24,}\b"),
    "aws_access_key": re.compile(r"\b(?:AKIA|ASIA)[A-Z0-9]{16}\b"),
    "slack_token": re.compile(r"\bxox[baprs]-[A-Za-z0-9-]{20,}\b"),
}
WINDOWS_ABSOLUTE = re.compile(
    r"(?<![A-Za-z0-9_])[A-Za-z]:[\\/](?:Users|Program Files(?: \(x86\))?|Windows|ProgramData|AppData|Documents|Desktop|Downloads|Temp)[\\/]",
    re.IGNORECASE,
)
MARKDOWN_LINK = re.compile(r"!?\[[^\]]*\]\(([^)]+)\)")
LOCAL_OWNER_ONLY_PATHS = {
    "Codex-SevTech-But-Better-v0.0.3-Live-Polish-Prompt.md",
    "START_HERE.md",
}


def source_paths(repo: Path) -> tuple[list[Path], list[str]]:
    protected = subprocess.run(
        ["git", "ls-files", "--cached", "-z", "--", *sorted(LOCAL_OWNER_ONLY_PATHS)],
        cwd=repo,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=False,
    )
    if protected.returncode != 0:
        return [], ["git protected-owner-file check failed"]
    if protected.stdout:
        tracked = sorted(
            raw.decode("utf-8", errors="strict")
            for raw in protected.stdout.split(b"\0")
            if raw
        )
        return [], [f"protected local owner file is tracked: {', '.join(tracked)}"]

    result = subprocess.run(
        ["git", "ls-files", "--cached", "--others", "--exclude-standard", "-z"],
        cwd=repo,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        check=False,
    )
    if result.returncode != 0:
        return [], ["git source enumeration failed"]
    paths = []
    for raw in result.stdout.split(b"\0"):
        if not raw:
            continue
        relative = raw.decode("utf-8", errors="strict")
        if relative in LOCAL_OWNER_ONLY_PATHS:
            continue
        path = (repo / relative).resolve()
        try:
            path.relative_to(repo)
        except ValueError:
            return [], ["git source enumeration returned a path outside the repository"]
        if path.is_file():
            paths.append(path)
    return sorted(set(paths)), []


def read_source_text(path: Path) -> str | None:
    if path.suffix.lower() not in TEXT_SUFFIXES or path.stat().st_size > 2 * 1024 * 1024:
        return None
    try:
        return path.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        return None


def heading_ids(markdown: str) -> set[str]:
    result: set[str] = set()
    for line in markdown.splitlines():
        match = re.match(r"^#{1,6}\s+(.+?)\s*#*\s*$", line)
        if not match:
            continue
        slug = match.group(1).strip().lower()
        slug = re.sub(r"[^a-z0-9 _-]", "", slug)
        slug = re.sub(r"[ _]+", "-", slug).strip("-")
        if slug:
            result.add(slug)
    return result


def check_markdown_links(repo: Path, path: Path, text: str) -> list[str]:
    errors: list[str] = []
    in_fence = False
    filtered_lines: list[str] = []
    for line in text.splitlines():
        if line.lstrip().startswith("```"):
            in_fence = not in_fence
            continue
        if not in_fence:
            filtered_lines.append(line)
    filtered = "\n".join(filtered_lines)
    for raw_target in MARKDOWN_LINK.findall(filtered):
        target = raw_target.strip().strip("<>").split(maxsplit=1)[0]
        parsed = urlsplit(target)
        if parsed.scheme or target.startswith("//"):
            continue
        target_path = path if not parsed.path else (path.parent / unquote(parsed.path)).resolve()
        try:
            target_path.relative_to(repo)
        except ValueError:
            errors.append(f"{path.relative_to(repo).as_posix()}: local Markdown link escapes repository")
            continue
        if not target_path.exists():
            errors.append(f"{path.relative_to(repo).as_posix()}: missing local Markdown target {parsed.path}")
            continue
        if parsed.fragment and target_path.suffix.lower() == ".md":
            try:
                ids = heading_ids(target_path.read_text(encoding="utf-8"))
            except UnicodeDecodeError:
                ids = set()
            if unquote(parsed.fragment).lower() not in ids:
                errors.append(f"{path.relative_to(repo).as_posix()}: missing Markdown fragment in {target_path.relative_to(repo).as_posix()}")
    return errors


def basic_js_check(text: str) -> list[str]:
    """Conservative fallback: detect unclosed strings/comments and delimiters."""
    pairs = {")": "(", "]": "[", "}": "{"}
    stack: list[str] = []
    quote: str | None = None
    escaped = False
    line_comment = False
    block_comment = False
    index = 0
    while index < len(text):
        char = text[index]
        nxt = text[index + 1] if index + 1 < len(text) else ""
        if line_comment:
            if char == "\n":
                line_comment = False
        elif block_comment:
            if char == "*" and nxt == "/":
                block_comment = False
                index += 1
        elif quote:
            if escaped:
                escaped = False
            elif char == "\\":
                escaped = True
            elif char == quote:
                quote = None
        elif char == "/" and nxt == "/":
            line_comment = True
            index += 1
        elif char == "/" and nxt == "*":
            block_comment = True
            index += 1
        elif char in {"'", '"', "`"}:
            quote = char
        elif char in "([{":
            stack.append(char)
        elif char in ")]}":
            if not stack or stack.pop() != pairs[char]:
                return ["site/app.js: unbalanced JavaScript delimiter"]
        index += 1
    errors = []
    if quote or block_comment:
        errors.append("site/app.js: unterminated JavaScript string or comment")
    if stack:
        errors.append("site/app.js: unclosed JavaScript delimiter")
    return errors


def validate(repo: Path) -> tuple[list[str], list[str], dict[str, object]]:
    errors: list[str] = []
    warnings: list[str] = []
    paths, enumeration_errors = source_paths(repo)
    errors.extend(enumeration_errors)
    texts: dict[Path, str] = {}
    for path in paths:
        text = read_source_text(path)
        if text is None:
            continue
        texts[path] = text
        for kind, pattern in SECRET_PATTERNS.items():
            if pattern.search(text):
                errors.append(f"{path.relative_to(repo).as_posix()}: high-confidence {kind} pattern detected (value suppressed)")
        if WINDOWS_ABSOLUTE.search(text):
            errors.append(f"{path.relative_to(repo).as_posix()}: machine-specific absolute Windows path detected (value suppressed)")
        if path.suffix.lower() == ".md":
            errors.extend(check_markdown_links(repo, path, text))

    allowed_jars = {repo / "core/sbb_core/gradle/wrapper/gradle-wrapper.jar"}
    source_jars = {path for path in paths if path.suffix.lower() == ".jar"}
    if source_jars != allowed_jars:
        errors.append(f"source JAR boundary mismatch: unexpected={len(source_jars-allowed_jars)}, missing_wrapper={bool(allowed_jars-source_jars)}")

    wrapper = repo / "core/sbb_core/gradle/wrapper/gradle-wrapper.jar"
    if wrapper.is_file() and hashlib.sha256(wrapper.read_bytes()).hexdigest() != EXPECTED_WRAPPER_SHA256:
        errors.append("Gradle wrapper JAR SHA-256 mismatch")
    properties = repo / "core/sbb_core/gradle/wrapper/gradle-wrapper.properties"
    properties_text = properties.read_text(encoding="utf-8") if properties.is_file() else ""
    normalized_properties = properties_text.replace("https\\://", "https://")
    if f"distributionSha256Sum={EXPECTED_DISTRIBUTION_SHA256}" not in properties_text:
        errors.append("Gradle distribution SHA-256 pin mismatch")
    if f"distributionUrl={EXPECTED_DISTRIBUTION_URL}" not in normalized_properties:
        errors.append("Gradle distribution URL pin mismatch")

    kubejs_diagnostics, kubejs_script_count = validate_kubejs_paths([repo / "pack/kubejs"], display_root=repo)
    if kubejs_script_count == 0:
        errors.append("pack contains no KubeJS/LootJS scripts to validate")
    errors.extend(f"KubeJS {GRAMMAR_NAME}: {diagnostic.render()}" for diagnostic in kubejs_diagnostics)

    site_validation = subprocess.run(
        [sys.executable, str(repo / "site/validate_site.py")],
        cwd=repo,
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
        check=False,
    )
    if site_validation.returncode != 0:
        errors.append("site/validate_site.py failed; run it directly for structural details")

    app_js = repo / "site/app.js"
    node = shutil.which("node")
    if node:
        node_check = subprocess.run([node, "--check", str(app_js)], cwd=repo, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, check=False)
        if node_check.returncode != 0:
            errors.append("site/app.js failed Node syntax validation (diagnostic output suppressed)")
        node_status = "node_syntax_pass" if node_check.returncode == 0 else "node_syntax_fail"
    else:
        fallback_errors = basic_js_check(app_js.read_text(encoding="utf-8"))
        errors.extend(fallback_errors)
        node_status = "node_missing_fallback_pass" if not fallback_errors else "node_missing_fallback_fail"
        if not fallback_errors:
            warnings.append("Node is unavailable; dependency-free JavaScript delimiter/string fallback passed")

    summary = {
        "status": "PASS" if not errors else "FAIL",
        "source_files_scanned": len(paths),
        "text_files_scanned": len(texts),
        "node_status": node_status,
        "kubejs_grammar": GRAMMAR_NAME,
        "kubejs_script_files": kubejs_script_count,
        "site_validator": "PASS" if site_validation.returncode == 0 else "FAIL",
        "gradle_wrapper_sha256": EXPECTED_WRAPPER_SHA256,
        "gradle_distribution_sha256": EXPECTED_DISTRIBUTION_SHA256,
    }
    return errors, warnings, summary


def main() -> int:
    if sys.version_info < (3, 11):
        print("ERROR: Python 3.11 or newer is required.", file=sys.stderr)
        return 2
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    errors, warnings, summary = validate(args.repo.resolve())
    report = {**summary, "errors": errors, "warnings": warnings}
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    for warning in warnings:
        print(f"WARNING: {warning}")
    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1
    print(
        f"Repository validation PASS: {summary['source_files_scanned']} source files, "
        f"site={summary['site_validator']}, node={summary['node_status']}, wrapper hashes pinned"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
