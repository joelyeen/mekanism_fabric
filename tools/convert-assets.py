#!/usr/bin/env python3
"""Rewrites NeoForge/Mekanism-only blockstate and item-model types to plain vanilla ones (placeholders until real model support exists)."""
import json, shutil, sys, pathlib

def variant(v):
    if not isinstance(v, dict) or "type" not in v:
        return v
    t = v["type"]
    x, y = v.get("x"), v.get("y")
    if t == "mekanism:energy_cube_sided":
        out = dict(v["tier_model"])
    elif t == "mekanism:special/qio_redstone_adapter":
        out = {"model": v["unlit"]}
    elif t in ("mekanism:qio_drive", "mekanism:holiday_selector", "mekanism:special/transmitter"):
        out = {"model": v["model"]}
    else:
        return v
    for k, val in (("x", x), ("y", y)):
        if val is not None:
            out[k] = val
    return out

def blockstate(d):
    if "variants" in d:
        d["variants"] = {k: variant(v) if not isinstance(v, list) else [variant(i) for i in v] for k, v in d["variants"].items()}
    return d

def item(o):
    if isinstance(o, list):
        return [item(i) for i in o]
    if not isinstance(o, dict):
        return o
    o = {k: item(v) for k, v in o.items()}
    t = o.get("type")
    if t == "neoforge:fluid_container":
        return {"type": "minecraft:model", "model": "minecraft:item/bucket"}
    if t == "minecraft:special" and o.get("model", {}).get("type") == "mekanism:robit":
        #TODO: real robit item rendering needs RobitSkinManager's baked skins, which are not loaded yet
        return {"type": "minecraft:model", "model": "mekanism:item/robit_placeholder"}
    if t == "mekanism:component_item":
        return {"type": "minecraft:model", "model": o["model"]}
    if t == "mekanism:qio_drive_item":
        out = {"type": "minecraft:model", "model": o["model"]}
        if "tints" in o:
            out["tints"] = o["tints"]
        return out
    return o

root = pathlib.Path(sys.argv[1])
NS = root.name  # "mekanism" or "mekanismgenerators": the script is run once per namespace (see sync-resources.sh)
n = 0
def robit_item_model(root):
    """Block-like item model built from the robit json model (elements) with the item display transforms."""
    models = root / "models"
    src = models / "robit" / "robit.json"
    tex = root / "textures" / "entity" / "robit" / "robit.png"
    out = models / "item" / "robit_placeholder.json"
    if not src.exists() or not tex.exists():
        out.write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "mekanism:item/robit_particle"}}, indent=2) + "\n")
        return
    #Entity textures are not in the items atlas, so copy the skin next to the item textures
    (root / "textures" / "item").mkdir(parents=True, exist_ok=True)
    shutil.copyfile(tex, root / "textures" / "item" / "robit_model.png")
    model = json.loads(src.read_text())
    display = {}
    tr = models / "item" / "robit_transforms.json"
    if tr.exists():
        display = json.loads(tr.read_text()).get("display", {})
    out.write_text(json.dumps({
        "textures": {"robit": "mekanism:item/robit_model", "particle": "mekanism:item/robit_particle"},
        "elements": model["elements"],
        "display": display,
    }, indent=2) + "\n")

if NS == "mekanism":
    robit_item_model(root)
for sub, fn in (("blockstates", blockstate), ("items", item)):
    for p in (root / sub).rglob("*.json"):
        d = json.loads(p.read_text())
        c = fn(json.loads(json.dumps(d)))
        if c != d:
            p.write_text(json.dumps(c, indent=2) + "\n"); n += 1
print("converted", n)

# Component items (module/upgrade): one model per data component value, chosen by a vanilla select on the component
def component_items(root):
    for item, component, texdir in (("upgrade", "mekanism:upgrade_type", "upgrade"), ("module", "mekanism:module_type", "module")):
        tex = root / "textures" / "item" / texdir
        names = sorted(p.stem for p in tex.glob("*.png"))
        modeldir = root / "models" / "item" / texdir
        modeldir.mkdir(parents=True, exist_ok=True)
        cases = []
        if item == "module":
            (modeldir / "generic_unit.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "mekanism:item/module/generic_unit"}}, indent=2) + "\n")
        for n in names:
            if n == "generic_unit":
                continue  # texture only (fallback), not a registered key
            (modeldir / (n + ".json")).write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"mekanism:item/{texdir}/{n}"}}, indent=2) + "\n")
            cases.append({"when": f"mekanism:{n}", "model": {"type": "minecraft:model", "model": f"mekanism:item/{texdir}/{n}"}})
        (root / "items" / (item + ".json")).write_text(json.dumps({"model": {
            "type": "minecraft:select", "property": "minecraft:component", "component": component, "cases": cases,
            "fallback": {"type": "minecraft:model", "model": f"mekanism:item/{texdir}/generic_unit" if item == "module" else f"mekanism:item/{item}"}}}, indent=2) + "\n")

if NS == "mekanism":
    component_items(root)

# Fluid buckets: neoforge:fluid_container (dynamic: bucket base + fluid mask + tint) has no vanilla equivalent, so one 16x16 texture is
# baked per fluid bucket (textures/item/<fluid>_bucket.png) and used by a plain minecraft:item/generated model, no tinting at runtime.
# The shape is vanilla's water_bucket.png (embedded below): the liquid is exactly the pixels where water_bucket differs from bucket
# (rows 3-5, never the rim), recoloured with the fluid colour keeping vanilla's liquid shading. Colours mirror ChemicalConstants /
# MekanismFluids (RGB); keep in sync when fluids are added. Emissive fluids (light level 15 upstream) are not darkened.
import base64, io
BUCKET_COLORS = {
    "hydrogen": 0xFFFFFF, "oxygen": 0x6CE2FF, "chlorine": 0xCFE800, "sulfur_dioxide": 0xA99D90, "sulfur_trioxide": 0xCE6C6C,
    "sulfuric_acid": 0x82802B, "hydrogen_chloride": 0xA8F1E9, "ethene": 0xEACCF9, "sodium": 0xE9FEF4, "superheated_sodium": 0xD19469,
    "lithium": 0xEBA400, "hydrofluoric_acid": 0xC6C7BD, "uranium_oxide": 0xE1F573, "uranium_hexafluoride": 0x809960,
    "brine": 0xFEEF9C, "steam": 0xFFFFFF, "heavy_water": 0x0D1455, "nutritional_paste": 0xEB6CA3,
    # mekanismgenerators (GeneratorsFluids / GeneratorsChemicalConstants); namespaces never share fluid names
    "bioethanol": 0xCEEB3D, "deuterium": 0xFF3232, "fusion_fuel": 0x7E007D, "tritium": 0x64FF70,
}
BUCKET_EMISSIVE = {"superheated_sodium", "uranium_oxide", "bioethanol"}
# vanilla water_bucket.png (16x16)
WATER_BUCKET_B64 = ("iVBORw0KGgoAAAANSUhEUgAAABAAAAAQCAMAAAAoLQ9TAAAAKlBMVEUAAAD////Y2NioqKiYmJiWlpZagvN4eHhycnJEb+k0X9ouWNMjT8w1NTVOyVFYAAAAAXRSTlMAQObYZgAAAFtJREFUeNptz0sOwCAIBNBWqvzvf90aKKkxzo4XhoTrHI8sI+IzU+RoyiKqhp5gPAbLEDavAybMYnXGG3iEesEMQKcF7gT4AHaggKxUJyDn7DToAb/Ewv7c+fEXrL0ElZIZxT0AAAAASUVORK5CYII=")
# liquid pixels of the vanilla bucket (diff water_bucket vs bucket, minus the lightened rim pixels in row 2 and at x=3/12 of row 3)
BUCKET_LIQUID = {3: range(4, 12), 4: range(3, 13), 5: range(5, 11)}

def bake_bucket(color, emissive):
    from PIL import Image
    img = Image.open(io.BytesIO(base64.b64decode(WATER_BUCKET_B64))).convert("RGBA")
    lo = 0.9 if emissive else 0.78
    for y, xs in BUCKET_LIQUID.items():
        for x in xs:
            b = img.getpixel((x, y))[2]  # vanilla water ramp: blue 204 (darkest) .. 243 (lightest)
            f = lo + (1 - lo) * max(0.0, min(1.0, (b - 204) / (243 - 204)))
            img.putpixel((x, y), tuple(min(255, round(((color >> s) & 255) * f)) for s in (16, 8, 0)) + (255,))
    return img

def bucket_items(root):
    texdir = root / "textures" / "item"
    modeldir = root / "models" / "item"
    texdir.mkdir(parents=True, exist_ok=True)
    modeldir.mkdir(parents=True, exist_ok=True)
    # obsolete mask approach
    for old in (texdir / "bucket_fluid_mask.png", modeldir / "bucket_fluid.json"):
        if old.exists():
            old.unlink()
    done = 0
    for p in sorted((root / "items").glob("*_bucket.json")):
        name = p.stem[:-len("_bucket")]
        color = BUCKET_COLORS.get(name)
        if color is None:
            continue
        d = json.loads(p.read_text())
        if not d.get("model", {}).get("model", "").endswith(("item/bucket", "item/bucket_fluid", f"item/{p.stem}")):
            continue
        bake_bucket(color, name in BUCKET_EMISSIVE).save(texdir / f"{p.stem}.png")
        (modeldir / f"{p.stem}.json").write_text(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{p.stem}"}}, indent=2) + "\n")
        p.write_text(json.dumps({"model": {"type": "minecraft:model", "model": f"{NS}:item/{p.stem}"}}, indent=2) + "\n")
        done += 1
    print("buckets", done)

bucket_items(root)

# Modules of other namespaces (mekanismgenerators: geothermal_generator_unit, solar_recharging_unit): upstream's mekanism:component_item picks the
# texture from the module's own namespace. They must NOT be listed in this base mod's items/module.json: the `when` values are resolved against the
# module registry while the item definition is parsed, and an unknown key (Generators not installed) makes the whole mekanism:module item definition
# fail to parse, which shows as missing textures on every module. Mekanism Generators ships its own copy of items/module.json (with these cases, added
# by its own tools) that overrides this one when it is installed. Idempotent: removes the cases (and the placeholder models) if they are present.
FOREIGN_MODULES = ["mekanismgenerators:geothermal_generator_unit", "mekanismgenerators:solar_recharging_unit"]


def foreign_module_cases(root):
    module_item = root / "items" / "module.json"
    if NS != "mekanism" or not module_item.exists():
        return
    model = json.loads(module_item.read_text())
    cases = [c for c in model["model"]["cases"] if c["when"] not in FOREIGN_MODULES]
    model["model"]["cases"] = cases
    module_item.write_text(json.dumps(model, indent=2) + "\n")
    print("module cases", NS, len(cases))

foreign_module_cases(root)
