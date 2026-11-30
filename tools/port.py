#!/usr/bin/env python3
"""
Port Mekanism (NeoForge) sources into Fabric-ready sources.

What it does
  1. Copies the upstream Java sources into an output folder (default: build/ported/java).
  2. Rewrites NeoForge imports to the compat-layer classes listed in tools/rewrites.json.
  3. Writes a gap report (build/port-report.md) listing every NeoForge class that is still imported,
     how often, and how many files are already free of NeoForge imports.

It never modifies the upstream checkout, and it is safe to re-run whenever upstream or the compat layer changes.

Usage
  python tools/port.py --upstream /path/to/Mekanism
  python tools/port.py --src /path/to/src/api/java --src /path/to/src/main/java --out build/ported/java
  python tools/port.py --upstream /path/to/Mekanism --report-only
  python tools/port.py --upstream /path/to/Mekanism --modules api --out /tmp/scratch/java --report /tmp/scratch/report.md

Modules (source roots below --upstream, both share the output tree; packages never collide):
  api         src/api/java         mekanism.api.*
  main        src/main/java        mekanism.common.*, mekanism.client.*
--modules selects a subset (default: both). Mekanism: Generators is a separate mod project (mekanism_generators_fabric_26_3).
"""
import argparse
import json
import re
import sys
from collections import Counter, defaultdict
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent

IMPORT_RE = re.compile(r'^(\s*import\s+(?:static\s+)?)([A-Za-z0-9_.*]+)(\s*;.*)$')


def load_rules(path):
    data = json.loads(Path(path).read_text(encoding="utf-8"))
    rules = [(r["from"], r["to"]) for r in data["rules"]]
    rules.sort(key=lambda r: len(r[0]), reverse=True)
    return rules


def load_excludes(path):
    """Path prefixes (relative to a source root) that are not ported, e.g. data generation code."""
    return json.loads(Path(path).read_text(encoding="utf-8")).get("exclude", [])


def load_patches(path):
    """Literal source patches: {"file": "mekanism/x/Y.java", "find": "...", "replace": "...", "why": "..."}."""
    data = json.loads(Path(path).read_text(encoding="utf-8"))
    return data.get("patches", [])


def apply_patches(rel, text, patches, missed):
    for patch in patches:
        if patch["file"] != rel:
            continue
        if patch["find"] not in text:
            missed.append(f"{rel}: {patch['find'][:60]!r}")
            continue
        text = text.replace(patch["find"], patch["replace"])
    return text


def rewrite_import(target, rules):
    for src, dst in rules:
        if target == src or target.startswith(src + "."):
            return dst + target[len(src):], src
    return target, None


def top_level_class(fqcn):
    """net.neoforged.x.Foo.Bar -> net.neoforged.x.Foo"""
    parts = fqcn.split(".")
    for i, part in enumerate(parts):
        if part[:1].isupper():
            return ".".join(parts[: i + 1])
    return fqcn


def process_file(src_path, rules):
    text = src_path.read_text(encoding="utf-8")
    out_lines = []
    remaining = set()
    rewritten = Counter()
    for line in text.splitlines(keepends=True):
        stripped = line.rstrip("\r\n")
        match = IMPORT_RE.match(stripped)
        if match:
            prefix, target, suffix = match.groups()
            new_target, rule = rewrite_import(target, rules)
            if rule:
                rewritten[rule] += 1
                line = prefix + new_target + suffix + line[len(stripped):]
                target = new_target
            if target.startswith("net.neoforged."):
                remaining.add(top_level_class(target))
        out_lines.append(line)
    return "".join(out_lines), remaining, rewritten


MODULE_DIRS = {
    "api": ("src", "api", "java"),
    "main": ("src", "main", "java"),
}

def collect_sources(args):
    roots = [Path(s) for s in args.src]
    if args.upstream:
        up = Path(args.upstream)
        wanted = [m.strip() for m in args.modules.split(",") if m.strip()]
        for module in wanted:
            if module not in MODULE_DIRS:
                sys.exit(f"Unknown module {module!r}; choose from {', '.join(MODULE_DIRS)}")
        for module in wanted:
            roots.append(up.joinpath(*MODULE_DIRS[module]))
    roots = [r for r in roots if r.is_dir()]
    if not roots:
        sys.exit("No source roots found. Pass --upstream <Mekanism checkout> or --src <dir> (repeatable).")
    return roots


def group_of(cls):
    parts = cls.split(".")
    if parts[:3] == ["net", "neoforged", "neoforge"] and len(parts) > 4:
        return ".".join(parts[:4])
    return ".".join(parts[:3] + parts[3:4]) if len(parts) > 3 else cls


def write_report(path, total, clean, per_file_remaining, class_imports, class_files, rewritten_total, roots, module_files=None):
    buckets = Counter()
    for remaining in per_file_remaining.values():
        n = len(remaining)
        buckets["0 (already clean)" if n == 0 else "1" if n == 1 else "2" if n == 2 else "3-5" if n <= 5 else "6+"] += 1
    order = ["0 (already clean)", "1", "2", "3-5", "6+"]

    groups = defaultdict(lambda: [0, 0])
    for cls, count in class_imports.items():
        groups[group_of(cls)][0] += count
        groups[group_of(cls)][1] += 1

    lines = []
    lines.append("# Port gap report\n")
    lines.append("Generated by `tools/port.py`. Re-run it after changing the compat layer or `tools/rewrites.json`.\n")
    lines.append("## Summary\n")
    lines.append(f"- Source roots: {', '.join(str(r) for r in roots)}")
    lines.append(f"- Java files processed: **{total}**")
    lines.append(f"- Files with no NeoForge imports left: **{clean}** ({100 * clean // max(total, 1)}%)")
    lines.append(f"- Imports rewritten to compat classes: **{sum(rewritten_total.values())}**")
    lines.append(f"- Distinct NeoForge classes still imported: **{len(class_imports)}** "
                 f"({sum(class_imports.values())} import lines)\n")
    lines.append("## Files by number of remaining NeoForge classes\n")
    lines.append("| Remaining classes | Files |\n|---|---|")
    for key in order:
        lines.append(f"| {key} | {buckets.get(key, 0)} |")
    lines.append("\n## Rewrites applied\n")
    lines.append("| From | Imports rewritten |\n|---|---|")
    for rule, count in sorted(rewritten_total.items(), key=lambda kv: -kv[1]):
        lines.append(f"| `{rule}` | {count} |")
    lines.append("\n## Remaining NeoForge packages\n")
    lines.append("| Package | Import lines | Distinct classes |\n|---|---|---|")
    for grp, (count, classes) in sorted(groups.items(), key=lambda kv: -kv[1][0]):
        lines.append(f"| `{grp}` | {count} | {classes} |")
    lines.append("\n## Remaining NeoForge classes (by import count)\n")
    lines.append("| Class | Import lines | Files |\n|---|---|---|")
    for cls, count in class_imports.most_common():
        lines.append(f"| `{cls}` | {count} | {len(class_files[cls])} |")
    Path(path).parent.mkdir(parents=True, exist_ok=True)
    Path(path).write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--upstream", help="Mekanism checkout root (uses src/api/java and src/main/java)")
    ap.add_argument("--modules", default="api,main", help="comma separated modules below --upstream (default: api,main)")
    ap.add_argument("--src", action="append", default=[], help="extra/explicit source root (repeatable)")
    ap.add_argument("--out", default=str(ROOT / "build" / "ported" / "java"))
    ap.add_argument("--rules", default=str(HERE / "rewrites.json"))
    ap.add_argument("--report", default=str(ROOT / "build" / "port-report.md"))
    ap.add_argument("--report-only", action="store_true", help="do not write ported sources, only the report")
    args = ap.parse_args()

    rules = load_rules(args.rules)
    patches = load_patches(args.rules)
    excludes = load_excludes(args.rules)
    missed_patches = []
    roots = collect_sources(args)
    out_root = Path(args.out)

    total = 0
    per_file_remaining = {}
    class_imports = Counter()
    class_files = defaultdict(set)
    rewritten_total = Counter()
    clean_files = []
    module_files = Counter()

    for root in roots:
        for src_path in sorted(root.rglob("*.java")):
            rel = src_path.relative_to(root)
            if any(str(rel).replace("\\", "/").startswith(prefix) for prefix in excludes):
                continue
            new_text, remaining, rewritten = process_file(src_path, rules)
            new_text = apply_patches(str(rel).replace("\\", "/"), new_text, patches, missed_patches)
            total += 1
            per_file_remaining[str(rel)] = remaining
            rewritten_total.update(rewritten)
            for cls in remaining:
                class_files[cls].add(str(rel))
            if not remaining:
                clean_files.append(str(rel))
            if not args.report_only:
                dest = out_root / rel
                dest.parent.mkdir(parents=True, exist_ok=True)
                dest.write_text(new_text, encoding="utf-8")

    # hand-written replacements (stubs etc.) win over generated files
    overrides = HERE / "overrides" / "java"
    if overrides.is_dir() and not args.report_only:
        for ov in sorted(overrides.rglob("*.java")):
            dest = out_root / ov.relative_to(overrides)
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_text(ov.read_text(encoding="utf-8"), encoding="utf-8")

    # import-line counts (not file counts) per class, for ranking
    for remaining in per_file_remaining.values():
        for cls in remaining:
            class_imports[cls] += 1

    write_report(args.report, total, len(clean_files), per_file_remaining, class_imports, class_files,
                 rewritten_total, roots, module_files)
    if not args.report_only:
        (out_root.parent / "clean-files.txt").write_text("\n".join(sorted(clean_files)) + "\n", encoding="utf-8")

    print(f"Processed {total} files from {len(roots)} root(s) .")
    print(f"Rewrote {sum(rewritten_total.values())} imports; {len(clean_files)} files have no NeoForge imports left.")
    for miss in missed_patches:
        print(f"WARNING: patch did not apply: {miss}")
    print(f"Report: {args.report}")
    if not args.report_only:
        print(f"Ported sources: {out_root}")


if __name__ == "__main__":
    main()
