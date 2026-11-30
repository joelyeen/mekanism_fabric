#!/usr/bin/env python3
"""Groups javac errors from a Gradle log by kind and missing symbol. Usage: python3 -I tools/summarize-errors.py ported-errors.txt"""
import collections, re, sys

text = open(sys.argv[1], encoding="utf-8", errors="replace").read()
errors = re.findall(r"^(?:e: )?(\S+?\.java):(\d+): error: (.+)$", text, re.M)
kinds = collections.Counter(msg.split(":")[0] for _, _, msg in errors)
print(f"{len(errors)} errors")
for kind, count in kinds.most_common(15):
    print(f"{count:6}  {kind}")
symbols = collections.Counter()
for m in re.finditer(r"error: cannot find symbol\n.*\n.*\n\s+symbol:\s+(.+)\n(?:\s+location:\s+(.+))?", text):
    symbols[(m.group(1).strip(), (m.group(2) or "").strip())] += 1
print("\nTop missing symbols:")
for (sym, loc), count in symbols.most_common(60):
    print(f"{count:6}  {sym}   [{loc}]")
pkgs = collections.Counter(re.sub(r"error: package (\S+) does not exist", r"\1", msg) for _, _, msg in errors if msg.startswith("package "))
print("\nMissing packages:")
for pkg, count in pkgs.most_common(40):
    print(f"{count:6}  {pkg}")
