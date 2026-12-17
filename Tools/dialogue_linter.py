#!/usr/bin/env python3
"""
Static analysis of dialogue classes with automatic text wrapping fixes.

Usage (from Tools directory):
    py dialogue_linter.py ../Server/src/main
    py dialogue_linter.py ../Server/src/main --apply

Options:
    --apply     Apply automatic fixes.
    --limit N   Maximum line length (default: 54).

Output: dialogue-audit.csv
"""
import argparse
import bisect
import csv
import re
import os
import stat
import tempfile
from collections import Counter
from pathlib import Path
from typing import NamedTuple

TARGETS = {"npc": "npcl", "player": "playerl"}
LONG_HELPERS = set(TARGETS.values())
SKIP_DIRS = {".git", ".idea", ".gradle", "build", "target", "out", "node_modules"}
TAG = re.compile(r"<[^<>]*>")
BREAK = re.compile(r"<br\s*/?>|\r\n|\r|\n", re.I)
IDENT = re.compile(r"[A-Za-z_$][\w$]*")


class Token(NamedTuple):
    kind: str
    value: str
    pos: int
    dynamic: bool = False


def skip_comment(s, i, kotlin):
    if s.startswith("//", i):
        end = s.find("\n", i + 2)
        return len(s) if end < 0 else end
    depth = 1
    i += 2
    while i < len(s) and depth:
        if kotlin and s.startswith("/*", i):
            depth += 1
            i += 2
        elif s.startswith("*/", i):
            depth -= 1
            i += 2
        else:
            i += 1
    return i


def skip_template(s, i):
    """i points immediately after ${; skip nested braces, comments and strings."""
    depth = 1
    while i < len(s) and depth:
        if s.startswith(("//", "/*"), i):
            i = skip_comment(s, i, True)
        elif s[i] in ('"', "'"):
            i, _ = skip_string(s, i, True)
        elif s[i] == "{":
            depth += 1
            i += 1
        elif s[i] == "}":
            depth -= 1
            i += 1
        else:
            i += 1
    return i


def skip_string(s, i, kotlin):
    quote = '"""' if s.startswith('"""', i) else s[i]
    raw = quote == '"""'
    i += len(quote)
    dynamic = False
    while i < len(s):
        if s.startswith(quote, i):
            return i + len(quote), dynamic
        if (not raw or not kotlin) and s[i] == "\\":
            i += 2
        elif kotlin and quote != "'" and s.startswith("${", i):
            dynamic = True
            i = skip_template(s, i + 2)
        elif (
            kotlin
            and quote != "'"
            and s[i] == "$"
            and re.match(r"[A-Za-z_]", s[i + 1 : i + 2])
        ):
            dynamic = True
            i += 1
        else:
            i += 1
    return len(s), dynamic


def lex(s, kotlin):
    i = 0
    while i < len(s):
        c = s[i]
        if c.isspace():
            i += 1
        elif s.startswith(("//", "/*"), i):
            i = skip_comment(s, i, kotlin)
        elif kotlin and c == "`":
            end = s.find("`", i + 1)
            end = len(s) if end < 0 else end + 1
            yield Token("quoted_ident", s[i:end], i)
            i = end
        elif c in ('"', "'"):
            end, dynamic = skip_string(s, i, kotlin)
            yield Token("string" if c == '"' else "char", s[i:end], i, dynamic)
            i = end
        else:
            match = IDENT.match(s, i)
            if match:
                yield Token("ident", match.group(), i)
                i = match.end()
            else:
                yield Token("symbol", c, i)
                i += 1


def arguments(tokens, start):
    """Split top-level arguments, respecting nested parentheses/braces/brackets."""
    stack = ["("]
    args = [[]]
    pairs = {")": "(", "}": "{", "]": "["}
    for index in range(start + 1, len(tokens)):
        t = tokens[index]
        v = t.value
        if t.kind == "symbol":
            if v in ("(", "{", "["):
                stack.append(v)
            elif v in pairs:
                if not stack or stack[-1] != pairs[v]:
                    return None
                stack.pop()
                if not stack:
                    return [a for a in args if a]
            elif v == "," and len(stack) == 1:
                args.append([])
                continue
        args[-1].append(t)
    return None


ESCAPES = {
    "n": "\n",
    "r": "\r",
    "t": "\t",
    "b": "\b",
    "f": "\f",
    '"': '"',
    "'": "'",
    "\\": "\\",
    "$": "$",
}


def decode(t, kotlin):
    if t.value.startswith('"""'):
        return t.value[3:-3] if t.value.endswith('"""') else t.value[3:]
    body = t.value[1:-1] if t.value.endswith('"') else t.value[1:]

    def unescape(m):
        code = m.group()[1:]
        if code.startswith("u") and len(code) == 5:
            return chr(int(code[1:], 16))
        if not kotlin and code[0] in "01234567":
            return chr(int(code, 8))
        return ESCAPES.get(code, code)

    return re.sub(
        r"\\(?:u[0-9a-fA-F]{4}|[0-3][0-7]{0,2}|[4-7][0-7]?|.)", unescape, body
    )


def literal_expression(arg, kotlin):
    """Recognize literals and constant concatenations, optionally named arguments."""
    if len(arg) >= 3 and arg[0].kind == "ident" and arg[1].value == "=":
        arg = arg[2:]
    if not arg:
        return None
    if (
        all(
            t.kind == "string" if i % 2 == 0 else t.value == "+"
            for i, t in enumerate(arg)
        )
        and len(arg) % 2
    ):
        return "".join(decode(t, kotlin) for t in arg[::2]), any(
            t.dynamic for t in arg[::2]
        )
    return None


def lengths(text):
    # Match the character-count heuristic used by splitLines: ignore formatting tags.
    return [len(TAG.sub("", line)) for line in BREAK.split(text)]


def class_contexts(tokens):
    """Track the nearest class/object, not the filename or any other class in it.

    Resolve direct Dialogue/DialogueFile inheritance only. Unknown classes and
    anonymous objects form barriers; their overloads cannot be inferred safely.
    """
    bodies = {}
    for i, t in enumerate(tokens):
        if t.kind != "ident" or t.value not in ("class", "object", "interface"):
            continue
        if i and tokens[i - 1].value in (":", ".", "@") and t.value != "object":
            continue  # e.g. Foo::class
        depth = []
        in_super = False
        bases = []
        base_tokens = []
        collecting = False
        for k in range(i + 1, len(tokens)):
            n = tokens[k]
            v = n.value
            if not depth:
                if v == "{":
                    if base_tokens:
                        bases.append(base_tokens[-1])
                    known = set(bases) & {"Dialogue", "DialogueFile"}
                    bodies[k] = (
                        next(iter(known))
                        if len(known) == 1 and t.value == "class"
                        else None
                    )
                    break
                if v in (
                    "}",
                    ";",
                    "=",
                    "class",
                    "object",
                    "interface",
                    "fun",
                    "val",
                    "var",
                    "package",
                    "import",
                ):
                    break
                if v == ":" and not in_super:
                    in_super = True
                    collecting = True
                    continue
                if in_super and v == ",":
                    if base_tokens:
                        bases.append(base_tokens[-1])
                    base_tokens = []
                    collecting = True
                    continue
                if in_super and v == "where":
                    if base_tokens:
                        bases.append(base_tokens[-1])
                    base_tokens = []
                    collecting = False
                    in_super = False
                if collecting and n.kind == "ident":
                    base_tokens.append(v)
                if v in ("(", "<"):
                    if collecting and base_tokens:
                        bases.append(base_tokens[-1])
                        base_tokens = []
                    collecting = False
            if n.kind != "symbol":
                continue
            if v in ("(", "[", "<") and (v != "<" or not depth or depth[-1] == ">"):
                depth.append({"(": ")", "[": "]", "<": ">"}[v])
            elif depth and v == depth[-1]:
                depth.pop()
            elif depth and v == "{":
                depth.append("}")
    result = []
    stack = []
    context = None
    for i, t in enumerate(tokens):
        result.append(context)
        if t.kind == "symbol" and t.value == "{":
            stack.append(context)
            if i in bodies:
                context = bodies[i]
        elif t.kind == "symbol" and t.value == "}" and stack:
            context = stack.pop()
    return result


def face_argument(arg):
    return (
        len(arg) == 3
        and arg[0].value == "FaceAnim"
        and arg[1].value == "."
        and arg[2].kind == "ident"
    )


def face_import_state(source):
    """Return present, missing or conflict for the simple FaceAnim name."""
    if re.search(
        r"(?m)^\s*(?:class|enum\s+class|object|interface|typealias)\s+FaceAnim\b",
        source,
    ):
        return "conflict"
    imports = re.findall(r"(?m)^[ \t]*import[ \t]+([^\r\n;]+)", source)
    imports = [x.split("//", 1)[0].strip() for x in imports]
    for imp in imports:
        if re.search(r"\bas\s+FaceAnim$", imp) or (
            imp.endswith(".FaceAnim") and imp != "core.game.dialogue.FaceAnim"
        ):
            return "conflict"
    if (
        "core.game.dialogue.FaceAnim" in imports
        or "core.game.dialogue.*" in imports
        or re.search(r"(?m)^\s*package\s+core\.game\.dialogue\s*(?:$|;)", source)
    ):
        return "present"
    return "missing"


def add_face_import(source):
    newline = "\r\n" if "\r\n" in source else "\n"
    match = re.search(r"(?m)^[ \t]*import[ \t]+", source)
    if match:
        pos = match.start()
        return (
            source[:pos] + "import core.game.dialogue.FaceAnim" + newline + source[pos:]
        )
    match = re.search(r"(?m)^[ \t]*package[ \t]+[^\r\n]+", source)
    if match:
        pos = match.end()
        return (
            source[:pos]
            + newline
            + newline
            + "import core.game.dialogue.FaceAnim"
            + source[pos:]
        )
    return "import core.game.dialogue.FaceAnim" + newline + newline + source


def replacement_plan(
    path, tokens, i, args, context, shadowed, import_state, existing=False
):
    """Return (reason, add_animation). Never alter unknown or qualified calls."""
    if path.suffix != ".kt":
        return "Java overloads not verified", False
    if context not in ("Dialogue", "DialogueFile"):
        return "Direct Dialogue/DialogueFile class not recognized", False
    if shadowed:
        return "Potential helper declaration or import in this file", False
    if i and tokens[i - 1].value in (".", ":", "@", "fun", "`"):
        return "Qualified call, reference or declaration", False
    if len(args) == 2 and face_argument(args[0]):
        add_animation = False
    elif len(args) == 1:
        add_animation = context == "Dialogue"
    else:
        return "Helper overload not verified", False
    arg = args[-1]
    if len(arg) != 1 or arg[0].kind != "string" or (arg[0].dynamic and not existing):
        return "Not a single positional string literal", False
    if add_animation and import_state == "conflict":
        return "FaceAnim name conflict; check import manually", False
    return "", add_animation


def audit(path, root, limit, include_dynamic, source=None):
    if source is None:
        source = path.read_bytes().decode("utf-8-sig", errors="strict")
    kotlin = path.suffix == ".kt"
    tokens = list(lex(source, kotlin))
    contexts = class_contexts(tokens) if kotlin else [None] * len(tokens)
    import_state = face_import_state(source)
    helper_names = set(TARGETS) | set(TARGETS.values())
    # Conservative guard: explicit helper declarations/imports could shadow inherited methods.
    shadowed = bool(
        re.search(
            r"(?m)^[ \t]*import[ \t]+[^\r\n;]*\b(?:npc|npcl|player|playerl)\b[ \t]*;?[ \t]*$",
            source,
        )
    )
    for k, token in enumerate(tokens):
        if token.value == "fun":
            # Include extension/generic declarations; stop at the next syntactic boundary.
            for nxt in tokens[k + 1 : k + 24]:
                if nxt.value in ("(", "=", "{", "}", ";", ":"):
                    break
                if nxt.value.strip("`") in helper_names:
                    shadowed = True
                    break
    newlines = [-1] + [m.start() for m in re.finditer("\n", source)]
    rel = str(path.relative_to(root)) if root.is_dir() else path.name
    for i, t in enumerate(tokens[:-1]):
        if (
            t.kind != "ident"
            or t.value not in (set(TARGETS) | LONG_HELPERS)
            or tokens[i + 1].value != "("
        ):
            continue
        if i and tokens[i - 1].value in ("fun", "::", "@"):
            continue
        args = arguments(tokens, i + 1)
        if not args:
            continue
        # Repair calls already converted by the previous version, regardless of length.
        if t.value in LONG_HELPERS:
            if not kotlin or contexts[i] != "Dialogue" or len(args) != 1:
                continue
            reason, add_animation = replacement_plan(
                path,
                tokens,
                i,
                args,
                contexts[i],
                shadowed,
                import_state,
                existing=True,
            )
            line = bisect.bisect_left(newlines, t.pos)
            column = t.pos - newlines[line - 1]
            literal = literal_expression(args[0], kotlin)
            value = (
                literal[0]
                if literal is not None
                else " ".join(x.value for x in args[0])
            )
            lens = lengths(value)
            yield {
                "file": rel,
                "line": line,
                "column": column,
                "method": t.value,
                "status": "MISSING_FACE_ANIM",
                "longest_chars": max(lens, default=0),
                "over_limit_lines": sum(n > limit for n in lens),
                "limit": limit,
                "suggestion": f"{t.value}(FaceAnim.NEUTRAL, ...)",
                "text": value.replace("\r", "\\r").replace("\n", "\\n"),
                "auto_fix": "YES" if not reason and add_animation else "NO",
                "fix_note": reason,
                "applied": "NO",
                "_pos": t.pos,
                "_replacement": t.value,
                "_face_pos": args[0][0].pos if add_animation else None,
            }
            continue
        texts = []
        dynamic = False
        unknown = False
        # First argument may be a FaceAnim (or another overload's non-text parameter).
        for j, arg in enumerate(args):
            literal = literal_expression(arg, kotlin)
            if literal is not None:
                value, is_dynamic = literal
                texts.append(value)
                dynamic |= is_dynamic
                continue
            if j == 0 and not any(x.kind == "string" for x in arg):
                if any(x.value == "FaceAnim" for x in arg):
                    continue
                if len(args) > 1:
                    # Unknown leading parameter: do not propose an automatic replacement.
                    unknown = True
                    continue
            dynamic = True
            fragments = [decode(x, kotlin) for x in arg if x.kind == "string"]
            if fragments:
                texts.append("".join(fragments))
        if not texts and not (dynamic and include_dynamic):
            continue
        lens = [n for s in texts for n in lengths(s)]
        longest = max(lens, default=0)
        over = sum(n > limit for n in lens)
        if dynamic or unknown:
            if not over and not include_dynamic:
                continue
            status = "REVIEW_DYNAMIC" if dynamic else "REVIEW_SIGNATURE"
            suggestion = "Check text length and helper overload manually"
        elif not over:
            continue
        elif len(texts) == 1 and len(lens) == 1:
            status = "LONG_SINGLE"
            suggestion = f"{t.value}() -> {TARGETS[t.value]}()"
        else:
            status = "LONG_MANUAL_LINE"
            suggestion = (
                "Reflow manually; preserve existing dialogue page/line boundaries"
            )
        line = bisect.bisect_left(newlines, t.pos)
        column = t.pos - newlines[line - 1]
        reason, add_animation = (
            replacement_plan(path, tokens, i, args, contexts[i], shadowed, import_state)
            if status == "LONG_SINGLE"
            else ("Not LONG_SINGLE", False)
        )
        if not reason and add_animation:
            suggestion = f"{t.value}() -> {TARGETS[t.value]}(FaceAnim.NEUTRAL, ...)"
        yield {
            "file": rel,
            "line": line,
            "column": column,
            "method": t.value,
            "status": status,
            "longest_chars": longest,
            "over_limit_lines": over,
            "limit": limit,
            "suggestion": suggestion,
            "text": " | ".join(texts).replace("\r", "\\r").replace("\n", "\\n"),
            "auto_fix": "YES" if not reason else "NO",
            "fix_note": reason,
            "applied": "NO",
            "_pos": t.pos,
            "_replacement": TARGETS[t.value],
            "_face_pos": args[0][0].pos if add_animation else None,
        }


def apply_file(path, original, source, findings):
    eligible = [row for row in findings if row["auto_fix"] == "YES"]
    if not eligible:
        return 0
    if path.is_symlink():
        for row in eligible:
            row["fix_note"] = "Symbolic link skipped"
        return 0
    updated = source
    for row in sorted(eligible, key=lambda row: row["_pos"], reverse=True):
        pos, name = row["_pos"], row["method"]
        if updated[pos : pos + len(name)] != name:
            raise ValueError(f"Unexpected source at offset {pos}")
        face_pos = row["_face_pos"]
        if face_pos is not None:
            updated = updated[:face_pos] + "FaceAnim.NEUTRAL, " + updated[face_pos:]
        updated = updated[:pos] + row["_replacement"] + updated[pos + len(name) :]
    if (
        any(row["_face_pos"] is not None for row in eligible)
        and face_import_state(source) == "missing"
    ):
        updated = add_face_import(updated)
    result = (
        b"\xef\xbb\xbf" if original.startswith(b"\xef\xbb\xbf") else b""
    ) + updated.encode("utf-8")
    # Preserve CRLF/LF, BOM and permissions; do not overwrite a changed source.
    temp = None
    try:
        with tempfile.NamedTemporaryFile(
            dir=path.parent, prefix=".dialogue-audit-", delete=False
        ) as out:
            temp = Path(out.name)
            out.write(result)
        os.chmod(temp, stat.S_IMODE(path.stat().st_mode))
        if path.read_bytes() != original:
            raise OSError("File changed during scan; refusing to overwrite")
        os.replace(temp, path)
    finally:
        if temp is not None and temp.exists():
            temp.unlink()
    for row in eligible:
        row["applied"] = "YES"
    return len(eligible)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument(
        "path",
        type=Path,
        help="Source directory (e.g. Server/src/main) or one .kt/.java file",
    )
    p.add_argument(
        "--limit", type=int, default=54, help="Character threshold (default: 54)"
    )
    p.add_argument(
        "--output",
        type=Path,
        default=Path("dialogue-audit.csv"),
        help="CSV report path",
    )
    p.add_argument(
        "--include-dynamic",
        action="store_true",
        help="Also list dynamic/unknown calls even when known fragments are short",
    )
    p.add_argument(
        "--apply",
        action="store_true",
        help="Fix eligible Kotlin LONG_SINGLE and MISSING_FACE_ANIM calls; default is read-only",
    )
    p.add_argument(
        "--show",
        type=int,
        default=15,
        help="Number of findings printed to the terminal (default: 15)",
    )
    args = p.parse_args()
    root = args.path.resolve()
    if not root.exists():
        p.error(f"Path not found: {root}")
    if args.limit < 1 or args.show < 0:
        p.error("--limit must be positive and --show non-negative")
    if root.is_file() and root.suffix not in {".kt", ".java"}:
        p.error("Expected a .kt or .java file")
    paths = (
        [root]
        if root.is_file()
        else sorted(
            f
            for f in root.rglob("*")
            if f.is_file()
            and f.suffix in {".kt", ".java"}
            and not SKIP_DIRS.intersection(f.relative_to(root).parts[:-1])
        )
    )
    if args.output.suffix.lower() != ".csv":
        p.error("Report must have a .csv extension")
    if args.output.exists() and not args.output.is_file():
        p.error("Output path is not a regular file")
    findings = []
    errors = []
    changed_files = 0
    applied = 0
    for f in paths:
        try:
            original = f.read_bytes()
            source = original.decode("utf-8-sig", errors="strict")
            rows = list(audit(f, root, args.limit, args.include_dynamic, source))
            findings.extend(rows)
            if args.apply:
                count = apply_file(f, original, source, rows)
                applied += count
                changed_files += bool(count)
        except (OSError, UnicodeError, RecursionError, ValueError) as e:
            errors.append((f, str(e)))
    fields = [
        "file",
        "line",
        "column",
        "method",
        "status",
        "longest_chars",
        "over_limit_lines",
        "limit",
        "suggestion",
        "text",
        "auto_fix",
        "fix_note",
        "applied",
    ]
    if args.output.suffix.lower() != ".csv":
        p.error("Report must have a .csv extension")
    if args.output.exists() and not args.output.is_file():
        p.error("Output path is not a regular file")
    args.output.parent.mkdir(parents=True, exist_ok=True)
    with args.output.open("w", encoding="utf-8-sig", newline="") as out:
        writer = csv.DictWriter(
            out, fieldnames=fields, delimiter=";", extrasaction="ignore"
        )
        writer.writeheader()
        writer.writerows(findings)
    print(f"Scanned: {len(paths) - len(errors)}/{len(paths)} files")
    print(f'Findings: {len(findings)} in {len({x["file"] for x in findings})} files')
    for status, count in sorted(Counter(x["status"] for x in findings).items()):
        print(f"  {status}: {count}")
    for row in findings[: args.show]:
        print(
            f'{row["file"]}:{row["line"]}:{row["column"]} | {row["status"]} | {row["longest_chars"]} chars | {row["suggestion"]}'
        )
    for f, err in errors:
        print(f"ERROR: {f}: {err}")
    print(f"Report: {args.output.resolve()}")
    eligible = sum(row["auto_fix"] == "YES" for row in findings)
    print(f"Eligible automatic fixes: {eligible}")
    print(
        f'MISSING_FACE_ANIM requiring manual review: {sum(row["status"] == "MISSING_FACE_ANIM" and row["auto_fix"] == "NO" for row in findings)}'
    )
    print(
        f'LONG_SINGLE requiring manual review: {sum(row["status"] == "LONG_SINGLE" and row["auto_fix"] == "NO" for row in findings)}'
    )
    if args.apply:
        print(f"Applied: {applied} replacements in {changed_files} files")
        print("Report locations refer to the source before applying changes.")
    else:
        print(
            "Dry run. Source files were not modified. Use --apply to write eligible changes."
        )
    return 1 if errors else 0


if __name__ == "__main__":
    raise SystemExit(main())
