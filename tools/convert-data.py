#!/usr/bin/env python3
"""Rewrites NeoForge ingredient JSON (neoforge:or/intersection/difference) to Fabric forms (fabric:any/all/difference)."""
import json, sys, pathlib

def conv(o):
    if isinstance(o, list):
        return [conv(x) for x in o]
    if not isinstance(o, dict):
        return o
    o = {k: conv(v) for k, v in o.items()}
    t = o.get("type") if o.get("type", "").startswith("neoforge:") and "values" in o else o.get("neoforge:ingredient_type")
    if t == "neoforge:or":
        return {"fabric:type": "fabric:any", "ingredients": o["values"]}
    if t == "neoforge:intersection":
        return {"fabric:type": "fabric:all", "ingredients": o["children"]}
    if t == "neoforge:difference":
        return {"fabric:type": "fabric:difference", "base": o["base"], "subtracted": o["subtracted"]}
    return o

n = 0
for p in pathlib.Path(sys.argv[1]).rglob("*.json"):
    s = p.read_text()
    if "neoforge:" not in s:
        continue
    d = json.loads(s)
    c = conv(d)
    if c != d:
        p.write_text(json.dumps(c, indent=2) + "\n"); n += 1
print("converted", n)
