#!/usr/bin/env python3
"""Parse pack KubeJS sources with the conservative SBB Rhino grammar."""

from __future__ import annotations

import argparse
import json
import re
import sys
from dataclasses import asdict, dataclass
from pathlib import Path
from typing import Iterable, Sequence


GRAMMAR_NAME = "sbb-rhino-es5-subset-v1"
IDENTIFIER = re.compile(r"[A-Za-z_$][A-Za-z0-9_$]*")
NUMBER = re.compile(r"(?:0[xX][0-9A-Fa-f]+|(?:\d+\.\d*|\.\d+|\d+)(?:[eE][+-]?\d+)?)")
MULTI_CHAR_TOKENS = (
    ">>>=", "<<=", ">>=", "===", "!==", "**=", ">>>", "=>", "...", "?.", "??",
    "==", "!=", "<=", ">=", "++", "--", "&&", "||", "+=", "-=",
    "*=", "/=", "%=", "<<", ">>", "&=", "|=", "^=", "**",
)
SINGLE_CHAR_TOKENS = set("{}[]().,;:?~+-*/%<>=!&|^")
DISALLOWED_KEYWORDS = {
    "async": "async functions",
    "await": "await expressions",
    "class": "class syntax",
    "const": "const declarations",
    "export": "module exports",
    "import": "module imports",
    "let": "let declarations",
    "with": "with statements",
    "yield": "generator expressions",
}
DISALLOWED_OPERATORS = {
    "=>": "arrow functions",
    "...": "spread/rest syntax",
    "?.": "optional chaining",
    "??": "nullish coalescing",
    "**": "exponentiation",
    "**=": "exponentiation assignment",
}
ASSIGNMENT_OPERATORS = {"=", "+=", "-=", "*=", "/=", "%=", "&=", "|=", "^=", "<<=", ">>="}
BINARY_PRECEDENCE = {
    "||": 1,
    "&&": 2,
    "|": 3,
    "^": 4,
    "&": 5,
    "==": 6,
    "!=": 6,
    "===": 6,
    "!==": 6,
    "<": 7,
    ">": 7,
    "<=": 7,
    ">=": 7,
    "in": 7,
    "instanceof": 7,
    "<<": 8,
    ">>": 8,
    ">>>": 8,
    "+": 9,
    "-": 9,
    "*": 10,
    "/": 10,
    "%": 10,
}


@dataclass(frozen=True)
class Token:
    kind: str
    value: str
    line: int
    column: int


@dataclass(frozen=True)
class Diagnostic:
    path: str
    line: int
    column: int
    code: str
    message: str

    def render(self) -> str:
        return f"{self.path}:{self.line}:{self.column}: {self.code}: {self.message}"


class SourceFailure(Exception):
    def __init__(self, token: Token, code: str, message: str):
        super().__init__(message)
        self.token = token
        self.code = code
        self.message = message


class Lexer:
    def __init__(self, source: str):
        self.source = source
        self.offset = 0
        self.line = 1
        self.column = 1
        self.tokens: list[Token] = []

    def _advance(self, count: int = 1) -> str:
        value = self.source[self.offset:self.offset + count]
        for character in value:
            if character == "\n":
                self.line += 1
                self.column = 1
            else:
                self.column += 1
        self.offset += count
        return value

    def _token(self, kind: str, value: str, line: int, column: int) -> None:
        self.tokens.append(Token(kind, value, line, column))

    def _fail(self, code: str, message: str, line: int | None = None, column: int | None = None) -> None:
        raise SourceFailure(Token("ERROR", "", line or self.line, column or self.column), code, message)

    @staticmethod
    def _regex_can_start(previous: Token | None) -> bool:
        if previous is None:
            return True
        return previous.value in {"(", "[", "{", ",", ":", ";", "=", "!", "&&", "||", "?", "return", "case"}

    def _read_string(self, quote: str, start_line: int, start_column: int) -> None:
        value = self._advance()
        escaped = False
        while self.offset < len(self.source):
            character = self.source[self.offset]
            if character in "\r\n":
                self._fail("UNTERMINATED_STRING", "string literals may not cross a line", start_line, start_column)
            value += self._advance()
            if escaped:
                escaped = False
            elif character == "\\":
                escaped = True
            elif character == quote:
                self._token("STRING", value, start_line, start_column)
                return
        self._fail("UNTERMINATED_STRING", "unterminated string literal", start_line, start_column)

    def _read_regex(self, start_line: int, start_column: int) -> None:
        value = self._advance()
        escaped = False
        in_class = False
        while self.offset < len(self.source):
            character = self.source[self.offset]
            if character in "\r\n":
                self._fail("UNTERMINATED_REGEX", "regular-expression literals may not cross a line", start_line, start_column)
            value += self._advance()
            if escaped:
                escaped = False
            elif character == "\\":
                escaped = True
            elif character == "[":
                in_class = True
            elif character == "]":
                in_class = False
            elif character == "/" and not in_class:
                while self.offset < len(self.source) and self.source[self.offset].isalpha():
                    value += self._advance()
                self._token("REGEX", value, start_line, start_column)
                return
        self._fail("UNTERMINATED_REGEX", "unterminated regular-expression literal", start_line, start_column)

    def lex(self) -> list[Token]:
        while self.offset < len(self.source):
            character = self.source[self.offset]
            if character.isspace():
                self._advance()
                continue
            start_line, start_column = self.line, self.column
            if self.source.startswith("//", self.offset):
                while self.offset < len(self.source) and self.source[self.offset] not in "\r\n":
                    self._advance()
                continue
            if self.source.startswith("/*", self.offset):
                self._advance(2)
                while self.offset < len(self.source) and not self.source.startswith("*/", self.offset):
                    self._advance()
                if self.offset >= len(self.source):
                    self._fail("UNTERMINATED_COMMENT", "unterminated block comment", start_line, start_column)
                self._advance(2)
                continue
            if character in "'\"":
                self._read_string(character, start_line, start_column)
                continue
            if character == "`":
                self._fail("UNSUPPORTED_TEMPLATE", "template literals are outside the conservative Rhino grammar")
            identifier = IDENTIFIER.match(self.source, self.offset)
            if identifier:
                value = identifier.group(0)
                self._advance(len(value))
                self._token("IDENT", value, start_line, start_column)
                continue
            number = NUMBER.match(self.source, self.offset)
            if number:
                value = number.group(0)
                self._advance(len(value))
                self._token("NUMBER", value, start_line, start_column)
                continue
            previous = self.tokens[-1] if self.tokens else None
            if character == "/" and self._regex_can_start(previous):
                self._read_regex(start_line, start_column)
                continue
            matched = next((item for item in MULTI_CHAR_TOKENS if self.source.startswith(item, self.offset)), None)
            if matched:
                self._advance(len(matched))
                self._token("PUNCT", matched, start_line, start_column)
                continue
            if character in SINGLE_CHAR_TOKENS:
                self._advance()
                self._token("PUNCT", character, start_line, start_column)
                continue
            self._fail("UNKNOWN_TOKEN", f"unsupported character U+{ord(character):04X}")
        self.tokens.append(Token("EOF", "<eof>", self.line, self.column))
        return self.tokens


class Parser:
    """Recursive-descent parser for the intentionally small ES5-style pack grammar."""

    def __init__(self, tokens: Sequence[Token]):
        self.tokens = tokens
        self.position = 0

    @property
    def current(self) -> Token:
        return self.tokens[self.position]

    def lookahead(self, distance: int = 1) -> Token:
        return self.tokens[min(self.position + distance, len(self.tokens) - 1)]

    def match(self, value: str) -> bool:
        if self.current.value == value:
            self.position += 1
            return True
        return False

    def expect(self, value: str, code: str = "SYNTAX_ERROR") -> Token:
        token = self.current
        if token.value != value:
            raise SourceFailure(token, code, f"expected {value!r}, found {token.value!r}")
        self.position += 1
        return token

    def expect_identifier(self, context: str) -> Token:
        token = self.current
        if token.kind != "IDENT" or token.value in DISALLOWED_KEYWORDS:
            raise SourceFailure(token, "SYNTAX_ERROR", f"expected identifier for {context}, found {token.value!r}")
        self.position += 1
        return token

    def parse(self) -> None:
        while self.current.kind != "EOF":
            self.parse_statement()

    def parse_statement(self) -> None:
        if self.match(";"):
            return
        if self.current.value == "{":
            self.parse_block()
            return
        if self.current.value == "var":
            self.parse_var_statement(require_semicolon=True)
            return
        if self.current.value == "function" and self.lookahead().kind == "IDENT":
            self.parse_function(declaration=True)
            return
        if self.current.value == "if":
            self.parse_if()
            return
        if self.current.value == "while":
            self.parse_while()
            return
        if self.current.value == "for":
            self.parse_for()
            return
        if self.current.value in {"return", "throw"}:
            self.position += 1
            if self.current.value != ";":
                self.parse_expression()
            self.expect(";", "MISSING_SEMICOLON")
            return
        if self.current.value in {"break", "continue"}:
            self.position += 1
            self.expect(";", "MISSING_SEMICOLON")
            return
        self.parse_expression()
        self.expect(";", "MISSING_SEMICOLON")

    def parse_block(self) -> None:
        self.expect("{")
        while self.current.value != "}":
            if self.current.kind == "EOF":
                raise SourceFailure(self.current, "UNBALANCED_DELIMITER", "unterminated block")
            self.parse_statement()
        self.expect("}")

    def parse_var_statement(self, *, require_semicolon: bool) -> None:
        self.expect("var")
        while True:
            self.expect_identifier("variable declaration")
            if self.match("="):
                self.parse_expression()
            if not self.match(","):
                break
        if require_semicolon:
            self.expect(";", "MISSING_SEMICOLON")

    def parse_function(self, *, declaration: bool) -> None:
        self.expect("function")
        if declaration:
            self.expect_identifier("function declaration")
        elif self.current.kind == "IDENT":
            self.position += 1
        self.expect("(")
        if self.current.value != ")":
            while True:
                self.expect_identifier("function parameter")
                if not self.match(","):
                    break
        self.expect(")")
        self.parse_block()

    def parse_if(self) -> None:
        self.expect("if")
        self.expect("(")
        self.parse_expression()
        self.expect(")")
        self.parse_statement()
        if self.match("else"):
            self.parse_statement()

    def parse_while(self) -> None:
        self.expect("while")
        self.expect("(")
        self.parse_expression()
        self.expect(")")
        self.parse_statement()

    def parse_for(self) -> None:
        self.expect("for")
        self.expect("(")
        if self.current.value == "var":
            self.parse_var_statement(require_semicolon=False)
        elif self.current.value != ";":
            self.parse_expression()
        self.expect(";")
        if self.current.value != ";":
            self.parse_expression()
        self.expect(";")
        if self.current.value != ")":
            self.parse_expression()
        self.expect(")")
        self.parse_statement()

    def parse_expression(self) -> None:
        self.parse_assignment()
        while self.match(","):
            self.parse_assignment()

    def parse_assignment(self) -> None:
        self.parse_conditional()
        if self.current.value in ASSIGNMENT_OPERATORS:
            self.position += 1
            self.parse_assignment()

    def parse_conditional(self) -> None:
        self.parse_binary(1)
        if self.match("?"):
            self.parse_assignment()
            self.expect(":")
            self.parse_assignment()

    def parse_binary(self, minimum_precedence: int) -> None:
        self.parse_unary()
        while BINARY_PRECEDENCE.get(self.current.value, 0) >= minimum_precedence:
            precedence = BINARY_PRECEDENCE[self.current.value]
            self.position += 1
            self.parse_binary(precedence + 1)

    def parse_unary(self) -> None:
        if self.current.value in {"!", "~", "+", "-", "typeof", "void", "delete", "new"}:
            self.position += 1
            self.parse_unary()
            return
        self.parse_postfix()

    def parse_postfix(self) -> None:
        self.parse_primary()
        while True:
            if self.match("."):
                self.expect_identifier("member access")
            elif self.match("["):
                self.parse_expression()
                self.expect("]")
            elif self.match("("):
                if self.current.value != ")":
                    while True:
                        self.parse_assignment()
                        if not self.match(","):
                            break
                self.expect(")")
            elif self.current.value in {"++", "--"}:
                self.position += 1
            else:
                return

    def parse_primary(self) -> None:
        token = self.current
        if token.kind in {"STRING", "NUMBER", "REGEX"}:
            self.position += 1
            return
        if token.kind == "IDENT" and token.value not in DISALLOWED_KEYWORDS:
            if token.value == "function":
                self.parse_function(declaration=False)
            else:
                self.position += 1
            return
        if self.match("("):
            self.parse_expression()
            self.expect(")")
            return
        if self.match("["):
            if self.current.value != "]":
                while True:
                    self.parse_assignment()
                    if not self.match(","):
                        break
                    if self.current.value == "]":
                        raise SourceFailure(self.current, "TRAILING_COMMA", "trailing array commas are outside the conservative grammar")
            self.expect("]")
            return
        if self.match("{"):
            self.parse_object_literal()
            return
        raise SourceFailure(token, "SYNTAX_ERROR", f"expected expression, found {token.value!r}")

    def parse_object_literal(self) -> None:
        if self.current.value != "}":
            while True:
                key = self.current
                if key.kind not in {"IDENT", "STRING", "NUMBER"}:
                    raise SourceFailure(key, "SYNTAX_ERROR", f"invalid object property key {key.value!r}")
                self.position += 1
                if self.current.value == "(":
                    raise SourceFailure(key, "OBJECT_METHOD_SHORTHAND", "object method shorthand is outside the conservative Rhino grammar")
                if self.current.value != ":":
                    raise SourceFailure(key, "OBJECT_PROPERTY_SHORTHAND", "object properties must use explicit 'key: value' syntax")
                self.expect(":")
                self.parse_assignment()
                if not self.match(","):
                    break
                if self.current.value == "}":
                    raise SourceFailure(self.current, "TRAILING_COMMA", "trailing object commas are outside the conservative grammar")
        self.expect("}")


def validate_source(source: str, path: str = "<memory>") -> list[Diagnostic]:
    try:
        tokens = Lexer(source).lex()
    except SourceFailure as failure:
        return [Diagnostic(path, failure.token.line, failure.token.column, failure.code, failure.message)]

    diagnostics: list[Diagnostic] = []
    for token in tokens:
        if token.value in DISALLOWED_KEYWORDS:
            diagnostics.append(Diagnostic(
                path, token.line, token.column, "UNSUPPORTED_KEYWORD",
                f"{DISALLOWED_KEYWORDS[token.value]} are outside {GRAMMAR_NAME}; use classic functions and var",
            ))
        if token.value in DISALLOWED_OPERATORS:
            diagnostics.append(Diagnostic(
                path, token.line, token.column, "UNSUPPORTED_OPERATOR",
                f"{DISALLOWED_OPERATORS[token.value]} are outside {GRAMMAR_NAME}",
            ))
    delimiter_stack: list[tuple[int, Token]] = []
    delimiter_pairs = {")": "(", "]": "[", "}": "{"}
    for index, token in enumerate(tokens[:-1]):
        if token.value in {"(", "[", "{"}:
            delimiter_stack.append((index, token))
        elif token.value in delimiter_pairs:
            if not delimiter_stack or delimiter_stack[-1][1].value != delimiter_pairs[token.value]:
                diagnostics.append(Diagnostic(path, token.line, token.column, "UNBALANCED_DELIMITER", f"unexpected {token.value!r}"))
                break
            open_index, opening = delimiter_stack.pop()
            if opening.value in {"[", "{"} and tokens[index + 1].value in ASSIGNMENT_OPERATORS:
                diagnostics.append(Diagnostic(
                    path, opening.line, opening.column, "DESTRUCTURING_ASSIGNMENT",
                    "array/object destructuring assignments are outside the conservative Rhino grammar",
                ))
    if not diagnostics and delimiter_stack:
        opening = delimiter_stack[-1][1]
        diagnostics.append(Diagnostic(path, opening.line, opening.column, "UNBALANCED_DELIMITER", f"unclosed {opening.value!r}"))
    if diagnostics:
        return diagnostics

    try:
        Parser(tokens).parse()
    except SourceFailure as failure:
        diagnostics.append(Diagnostic(path, failure.token.line, failure.token.column, failure.code, failure.message))
    return diagnostics


def discover_scripts(paths: Iterable[Path]) -> list[Path]:
    discovered: set[Path] = set()
    for path in paths:
        resolved = path.resolve()
        if resolved.is_dir():
            discovered.update(item.resolve() for item in resolved.rglob("*.js") if item.is_file())
        elif resolved.is_file() and resolved.suffix.lower() == ".js":
            discovered.add(resolved)
    return sorted(discovered)


def validate_paths(paths: Iterable[Path], *, display_root: Path | None = None) -> tuple[list[Diagnostic], int]:
    scripts = discover_scripts(paths)
    diagnostics: list[Diagnostic] = []
    root = display_root.resolve() if display_root else None
    for script in scripts:
        try:
            display = script.relative_to(root).as_posix() if root else script.as_posix()
        except ValueError:
            display = script.as_posix()
        try:
            source = script.read_text(encoding="utf-8")
        except (OSError, UnicodeError) as failure:
            diagnostics.append(Diagnostic(display, 1, 1, "READ_ERROR", str(failure)))
            continue
        diagnostics.extend(validate_source(source, display))
    return diagnostics, len(scripts)


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("paths", nargs="*", type=Path, help="JavaScript files or directories (default: pack/kubejs)")
    parser.add_argument("--repo", type=Path, default=Path(__file__).resolve().parents[1])
    parser.add_argument("--report", type=Path)
    args = parser.parse_args(argv)
    repo = args.repo.resolve()
    roots = args.paths or [repo / "pack" / "kubejs"]
    diagnostics, script_count = validate_paths(roots, display_root=repo)
    if script_count == 0:
        diagnostics.append(Diagnostic("pack/kubejs", 1, 1, "NO_SCRIPTS", "no KubeJS JavaScript files were found"))
    report = {
        "diagnostics": [asdict(item) for item in diagnostics],
        "grammar": GRAMMAR_NAME,
        "script_count": script_count,
        "status": "PASS" if not diagnostics else "FAIL",
    }
    if args.report:
        args.report.parent.mkdir(parents=True, exist_ok=True)
        args.report.write_text(json.dumps(report, indent=2, sort_keys=True) + "\n", encoding="utf-8")
    if diagnostics:
        for diagnostic in diagnostics:
            print(diagnostic.render(), file=sys.stderr)
        return 1
    print(f"Validated {script_count} KubeJS/LootJS scripts with {GRAMMAR_NAME}: PASS")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
