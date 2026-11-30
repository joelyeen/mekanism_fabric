#!/usr/bin/env python3
"""Flattens NeoForge-only model loaders into vanilla JSON models (placeholders until real model code exists).
 - neoforge:composite -> one model whose elements are the children's elements (texture keys prefixed per child)
 - mekanism:energy_cube -> frame-only base model plus per-side/per-state part models (see energy_cube_models), used by multipart
   blockstates driven by the side_<relative side> properties of BlockEnergyCube (synced from the tile's energy side config).
 - neoforge:obj (transmitters) -> a plain cube at the centre
 - meka tool items: elements rebuilt from the .bbmodel (see bbmodel_to_item)
"""
import json, sys, pathlib, copy, math

root = pathlib.Path(sys.argv[1])  # assets/mekanism or assets/mekanismgenerators
NS = root.name
MODELS = root / "models"
# model roots by namespace: the generators models inherit from mekanism ones (parent mekanism:block/machine), so both are searched
NS_MODELS = {"mekanism": root.parent / "mekanism" / "models", NS: MODELS}
cache = {}

def path_of(ref):
    ns, _, p = ref.rpartition(":")
    if ns == "":
        ns = NS
    if ns not in NS_MODELS:
        return None
    return NS_MODELS[ns] / (p + ".json")

def cube(lo, hi):
    face = {"uv": [0, 0, 16, 16], "texture": "#center_down"}
    return [{"from": [lo] * 3, "to": [hi] * 3, "faces": {f: dict(face) for f in ("north", "south", "east", "west", "up", "down")}}]

def simplify(d, ref):
    loader = d.get("loader")
    if loader == "neoforge:obj" and ref.startswith("mekanism:block/transmitter/"):
        d = {k: v for k, v in d.items() if k not in ("loader", "model", "flip_v")}
        if "glass" not in ref:
            d["elements"] = cube(5, 11) if "/small/" in ref else cube(4, 12)
    return d

def load(ref):
    if ref in cache:
        return cache[ref]
    p = path_of(ref)
    d = json.load(open(p)) if p and p.exists() else {}
    d = simplify(d, ref)
    if d.get("loader") == "neoforge:composite":
        d = flatten(d, ref)
    cache[ref] = d
    return d

def resolve(ref):
    """(elements, textures) of a model with its parents applied."""
    d = load(ref)
    parent = d.get("parent")
    pe, pt = ([], {})
    if parent and path_of(parent) and path_of(parent).exists():
        pe, pt = resolve(parent)
    textures = dict(pt); textures.update(d.get("textures", {}))
    return (copy.deepcopy(d["elements"]) if "elements" in d else pe), textures

def child_model(c):
    # a composite child is either a parent reference or an inline model
    elements, textures = [], {}
    if "parent" in c and path_of(c["parent"]) and path_of(c["parent"]).exists():
        elements, textures = resolve(c["parent"])
    textures = dict(textures); textures.update(c.get("textures", {}))
    if "elements" in c:
        elements = copy.deepcopy(c["elements"])
    return elements, textures

def flatten(d, ref):
    out = {k: v for k, v in d.items() if k not in ("loader", "children", "gui_light", "item_render_order", "visibility")}
    elements = list(out.get("elements", []))
    textures = dict(out.get("textures", {}))
    for i, (name, child) in enumerate(d.get("children", {}).items()):
        els, tex = child_model(child)
        prefix = f"c{i}_"
        for els_i in els:
            for face in els_i.get("faces", {}).values():
                t = face.get("texture", "")
                if t.startswith("#") and t[1:] in tex:
                    face["texture"] = "#" + prefix + t[1:]
        for k, v in tex.items():
            textures[prefix + k] = ("#" + prefix + v[1:]) if v.startswith("#") and v[1:] in tex else v
        elements += els
    out["elements"] = elements
    out["textures"] = textures
    return out

if NS != "mekanism":
    #Other namespaces (mekanismgenerators) only need the neoforge:composite models flattened. neoforge:obj children (the wind generator mast,
    #which does not fit vanilla's -16..32 element range) are dropped from the vanilla model and written to a side json (OBJ_CHILD_OUT)
    n = 0
    OBJ_CHILD_OUT = {"mekanismgenerators:block/wind_generator": "block/wind_generator_mast"}
    for p in sorted(MODELS.rglob("*.json")):
        ref = NS + ":" + p.relative_to(MODELS).with_suffix("").as_posix()
        raw = json.load(open(p))
        if raw.get("loader") == "neoforge:composite":
            #Keep the OBJ children as standalone "neoforge:obj style" json files, read at runtime by ObjArmorModels.getBlock (the wind generator mast is
            #drawn by RenderWindGenerator/RenderWindGeneratorItem as custom geometry, see docs/PORTING.md)
            for cname, child in raw.get("children", {}).items():
                if child.get("loader") == "neoforge:obj" and ref in OBJ_CHILD_OUT:
                    out = {k: v for k, v in child.items() if not k.startswith("__")}
                    (MODELS / (OBJ_CHILD_OUT[ref] + ".json")).write_text(json.dumps(out, indent=2) + "\n")
            p.write_text(json.dumps(load(ref), indent=2) + "\n"); n += 1
    print("converted", n)
    sys.exit(0)

# Component items pick their texture from a data component at runtime; use a fixed texture until that exists
FIXED = {
    "item/module.json": {"layer0": "mekanism:item/module_base"},
    "item/upgrade.json": {"layer0": "mekanism:item/upgrade/speed"},
}
for rel, tex in FIXED.items():
    (MODELS / rel).write_text(json.dumps({"parent": "minecraft:item/generated", "textures": tex}, indent=2) + "\n")
# The meka tool is an OBJ model upstream (models/entity/mekatool_{right,left}.obj, exported from the .bbmodel next to it).
# The .bbmodel holds the same cuboids, so build a vanilla elements model from it: bbmodel units == vanilla units (OBJ is bb/16),
# uv px / (resolution / 16), per-cube euler rotation about its origin (26.3 supports arbitrary x/y/z angles), and the material of
# each cube is taken from the OBJ (`o` name + `usemtl`). Display transforms are the upstream ones (they were tuned for this geometry).
MEKATOOL_TEXTURES = {
    "body": "mekanism:entity/armor/mekasuit_armor_body",
    "exoskeleton": "mekanism:entity/armor/mekasuit_armor_exoskeleton",
    "mekatool": "mekanism:entity/armor/mekatool",
    "led": "mekanism:item/leds",
}
MEKATOOL_DISPLAY = {
    "right": {
        "firstperson_righthand": {"rotation": [90, 0, -10], "translation": [0, -3, 0]},
        "thirdperson_righthand": {"rotation": [90, 0, 0], "translation": [1, -10, -4]},
        "gui": {"rotation": [90, 40, 90], "translation": [6.5, -3.5, 0]},
        "ground": {"translation": [1, 2, 7]},
        "head": {"rotation": [270, 220, 90], "translation": [0, 2, 0]},
        "fixed": {"rotation": [270, 220, 90], "translation": [-6, -4, -1]},
    },
    "left": {
        "firstperson_lefthand": {"rotation": [90, 0, 0], "translation": [-15, -3, 0]},
        "thirdperson_lefthand": {"rotation": [90, 0, 0], "translation": [-15.5, -10, -4]},
    },
}

def obj_materials(path):
    mats, cur = {}, None
    for line in open(path):
        if line.startswith("o "):
            cur = line[2:].strip()
        elif line.startswith("usemtl ") and cur:
            mats[cur] = line.split()[1]
    return mats

def num(v):
    v = round(float(v), 5)
    return int(v) if v == int(v) else v

def bbmodel_to_item(side):
    ent = MODELS / "entity"
    bb = json.load(open(ent / f"mekatool_{side}.bbmodel"))
    mats = obj_materials(ent / f"mekatool_{side}.obj")
    k = 16.0 / bb["resolution"]["width"]
    elements = []
    for e in bb["elements"]:
        mat = mats.get(e["name"], "mekatool")
        faces = {}
        for d, f in e["faces"].items():
            if f.get("texture") is None:
                continue
            face = {"uv": [num(u * k) for u in f["uv"]], "texture": "#" + mat}
            if f.get("rotation"):
                face["rotation"] = f["rotation"]
            faces[d] = face
        el = {"name": e["name"], "from": [num(v) for v in e["from"]], "to": [num(v) for v in e["to"]]}
        rot = e.get("rotation")
        if rot and any(rot):
            r = {a: num(v) for a, v in zip("xyz", rot) if v}
            r["origin"] = [num(v) for v in e["origin"]]
            el["rotation"] = r
        if mat == "led":
            el["light_emission"] = 15
        el["faces"] = faces
        elements.append(el)
    textures = dict(MEKATOOL_TEXTURES, particle="mekanism:block/block_steel")
    return {"gui_light": "front", "textures": textures, "elements": elements, "display": MEKATOOL_DISPLAY[side]}

for side, rel in (("right", "item/meka_tool_default.json"), ("left", "item/meka_tool_left.json")):
    (MODELS / rel).write_text(json.dumps(bbmodel_to_item(side), indent=2) + "\n")

n = 0
for p in MODELS.rglob("*.json"):
    ref = "mekanism:" + p.relative_to(MODELS).with_suffix("").as_posix()
    raw = json.load(open(p))
    if raw.get("loader") == "neoforge:composite" or (raw.get("loader") == "neoforge:obj" and "/transmitter/" in ref):
        p.write_text(json.dumps(load(ref), indent=2) + "\n"); n += 1
print("converted", n)

# ---------------------------------------------------------------------------------------------------------------------
# Transmitter arms: upstream renders connections through a custom block state model that reads tile model data. Vanilla
# multipart blockstates need real block state properties instead, so BlockTransmitter gets six EnumProperty<ConnectionType>
# (down/up/north/south/west/east = normal|push|pull|none; see docs/PORTING.md) and the blockstates become multipart:
#   centre (the tier model) + one arm model per (side, non-none connection type).
# Arm geometry mirrors BlockSmallTransmitter / BlockLargeTransmitter VoxelShapes (down frame, 16 units, listed top first).
# ---------------------------------------------------------------------------------------------------------------------
DIRS = ("down", "up", "north", "south", "west", "east")
ARMS = {  # size -> type -> boxes (x1, y1, z1, x2, y2, z2) of the DOWN arm, from the centre outwards
    "small": {
        "normal": [(5, 0, 5, 11, 5, 11)],
        "pull": [(5, 4, 5, 11, 5, 11), (6, 2, 6, 10, 4, 10), (4, 0, 4, 12, 2, 12)],
        "push": [(5, 3, 5, 11, 5, 11), (6, 1, 6, 10, 3, 10), (7, 0, 7, 9, 1, 9)],
    },
    "large": {
        "normal": [(4, 0, 4, 12, 4, 12)],
        "pull": [(4, 3, 4, 12, 4, 12), (5, 2, 5, 11, 3, 11), (3, 0, 3, 13, 2, 13)],
        "push": [(4, 3, 4, 12, 4, 12), (5, 1, 5, 11, 3, 11), (6, 0, 6, 10, 1, 10)],
    },
}
OBJ_NAME = {"small": "transmitter_small.obj.mek"}
AXIS = {"down": "y", "up": "y", "north": "z", "south": "z", "west": "x", "east": "x"}
# default vanilla uv direction of each face: (u axis, v axis)
FACE_UV_AXES = {"north": ("x", "y"), "south": ("x", "y"), "east": ("z", "y"), "west": ("z", "y"), "up": ("x", "z"), "down": ("x", "z")}
FACE_AXIS = {"north": "z", "south": "z", "east": "x", "west": "x", "up": "y", "down": "y"}

def orient(box, d):
    x1, y1, z1, x2, y2, z2 = box
    return {
        "down": (x1, y1, z1, x2, y2, z2),
        "up": (x1, 16 - y2, z1, x2, 16 - y1, z2),
        "north": (x1, z1, y1, x2, z2, y2),
        "south": (x1, z1, 16 - y2, x2, z2, 16 - y1),
        "west": (y1, x1, z1, y2, x2, z2),
        "east": (16 - y2, x1, z1, 16 - y1, x2, z2),
    }[d]

# Position based texture mapping of the "side" (stripe) texture. The side textures are full-block-length strips (the arm
# windows/frames sit at the arm's x/z position), so every face that shows them must sample them by its world position:
# tu = coordinate across the strip, tv = coordinate along the run axis. That keeps the pattern seamless along a run of
# transmitters (arms of neighbouring blocks, the centre cube of a straight run) whatever the run axis is.
AXES = "xyz"
# corners (top-left, bottom-left, bottom-right, top-right) of a face as the vanilla baker orders them, given the box
def face_corners(f, b):
    x1, y1, z1, x2, y2, z2 = b
    return {
        "north": [(x2, y2, z1), (x2, y1, z1), (x1, y1, z1), (x1, y2, z1)],
        "south": [(x1, y2, z2), (x1, y1, z2), (x2, y1, z2), (x2, y2, z2)],
        "east": [(x2, y2, z2), (x2, y1, z2), (x2, y1, z1), (x2, y2, z1)],
        "west": [(x1, y2, z1), (x1, y1, z1), (x1, y1, z2), (x1, y2, z2)],
        "up": [(x1, y2, z1), (x1, y2, z2), (x2, y2, z2), (x2, y2, z1)],
        "down": [(x1, y1, z2), (x1, y1, z1), (x2, y1, z1), (x2, y1, z2)],
    }[f]

def side_tex_coords(pt, face, run_axis, size="small"):
    third = next(a for a in AXES if a != run_axis and a != FACE_AXIS[face])
    tu = pt[AXES.index(third)]
    c = pt[AXES.index(run_axis)]
    if size == "large":
        # large transmitter side textures are 16px for the 8 unit wide centre (4..12): 2 texels per unit, the whole texture across the
        # pipe and one texture period (8 units) along the run, so arm + centre + arm of neighbouring blocks tile seamlessly.
        return ((tu - 4) * 2, (12 - c if run_axis == "y" else c - 4) * 2)
    return (tu, 16 - c if run_axis == "y" else c)

def _fit_large(vals, wrap):
    """moves a face's texture range into 0..16 (along the run by whole periods, else stretched over the face)."""
    lo_, hi_ = min(vals), max(vals)
    if wrap:
        k = math.ceil((-lo_ - 1e-6) / 16)
        lo_, hi_ = lo_ + 16 * k, hi_ + 16 * k
        vals = [x + 16 * k for x in vals]
    if lo_ < -1e-6 or hi_ > 16 + 1e-6:
        vals = [(x - lo_) / (hi_ - lo_) * 16 for x in vals]
    return [round(x, 4) for x in vals]

def side_face(face, box, run_axis, texture="#side", size="small"):
    """uv + rotation so that the face samples the side texture by world position with the stripe running along run_axis."""
    want = [side_tex_coords(pt, face, run_axis, size) for pt in face_corners(face, box)]
    if size == "large":
        us = _fit_large([w[0] for w in want], False)
        vs = _fit_large([w[1] for w in want], True)
        want = list(zip(us, vs))
    return solve_uv(want, texture, f"{face} {box} {run_axis}")

def solve_uv(want, texture, what=""):
    """uv + rotation so that the 4 face corners (vanilla baker order) get the uv points in `want` (None when impossible)."""
    want = [(round(a, 4) + 0.0, round(b, 4) + 0.0) for a, b in want]
    num = lambda x: int(x) if float(x).is_integer() else x
    for k in range(4):  # vanilla: vertex i uses uv index (i + rotation/90) % 4; u = uv[0|2], v = uv[1|3]
        u = [None, None]; v = [None, None]; ok = True
        for i, (tu, tv) in enumerate(want):
            idx = (i + k) % 4
            ui = 0 if idx in (0, 1) else 1
            vi = 0 if idx in (0, 3) else 1
            for arr, i2, val in ((u, ui, tu), (v, vi, tv)):
                if arr[i2] is None:
                    arr[i2] = val
                elif arr[i2] != val:
                    ok = False
        if ok and None not in u and None not in v:
            out = {"uv": [num(u[0]), num(v[0]), num(u[1]), num(v[1])], "texture": texture}
            if k:
                out["rotation"] = 90 * k
            return out
    raise ValueError(f"no uv for {what}")

# Small transmitters (pressurized tube, thermodynamic conductor, universal cable): the 32x32 textures are NOT sampled by world position.
# Upstream's transmitter_small.obj.mek maps every arm wall (and each exposed ring trapezoid) with its own uv (flip_v: true, 32px
# texture stretched over the 6 unit wide wall: u across the wall, v from 2.7px at the centre joint side... see PORTING.md), and the centre
# faces with the full texture. These helpers read that OBJ and reproduce the per-face uv (with rotation/flip) in vanilla elements.
_OBJ_CACHE = {}
_DIR_VEC = {"north": (0, 0, -1), "south": (0, 0, 1), "east": (1, 0, 0), "west": (-1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}

def obj_groups(name):
    """transmitter_<size>.obj.mek -> {group: [quad]}, quad = {"p": [4 positions in 16 units], "t": [4 (u, v) as written], "n": normal}."""
    if name in _OBJ_CACHE:
        return _OBJ_CACHE[name]
    v, vt, vn, groups, g = [], [], [], {}, None
    for line in (MODELS / "block" / name).read_text().splitlines():
        t = line.split()
        if not t:
            continue
        if t[0] == "v": v.append(tuple(round(float(x) * 16, 4) for x in t[1:4]))
        elif t[0] == "vt": vt.append((float(t[1]), float(t[2])))
        elif t[0] == "vn": vn.append(tuple(float(x) for x in t[1:4]))
        elif t[0] in ("g", "o"): g = t[1]; groups.setdefault(g, [])
        elif t[0] == "f":
            idx = [tuple(int(i) for i in x.split("/")) for x in t[1:]]
            groups[g].append({"p": [v[a - 1] for a, _, _ in idx], "t": [vt[b - 1] for _, b, _ in idx], "n": vn[idx[0][2] - 1]})
    _OBJ_CACHE[name] = groups
    return groups

def _fit(quad, val_i, axis):
    """(c0, c1) with value = c0 + c1 * coord(axis) over the 4 vertices, or None."""
    xs = [pt[axis] for pt in quad["p"]]; ys = [tt[val_i] for tt in quad["t"]]
    if max(xs) - min(xs) < 1e-6:
        return None
    i0 = xs.index(min(xs)); i1 = xs.index(max(xs))
    c1 = (ys[i1] - ys[i0]) / (xs[i1] - xs[i0]); c0 = ys[i0] - c1 * xs[i0]
    if abs(c1) > 1e-9 and all(abs(c0 + c1 * x - y) < 2e-3 for x, y in zip(xs, ys)):
        return c0, c1
    return None

def _in_quad(quad, axes, pt2):
    pts = [(p[axes[0]], p[axes[1]]) for p in quad["p"]]
    signs = []
    for i in range(4):
        (ax, ay), (bx, by) = pts[i], pts[(i + 1) % 4]
        signs.append((bx - ax) * (pt2[1] - ay) - (by - ay) * (pt2[0] - ax))
    return all(x >= -1e-6 for x in signs) or all(x <= 1e-6 for x in signs)

def obj_piece_uv(name, group, face, piece, texture):
    """uv element of `face` of the axis aligned rect `piece` (x1,y1,z1,x2,y2,z2 flat on that face's plane), taken from the OBJ quad of
    `group` that lies on the same plane, looks the same way and contains the piece centre (linear in one axis per uv component)."""
    fa = AXES.index(FACE_AXIS[face])
    plane = piece[fa] if face in ("down", "north", "west") else piece[3 + fa]
    axes = [i for i in range(3) if i != fa]
    centre = tuple((piece[i] + piece[3 + i]) / 2 for i in axes)
    nv = _DIR_VEC[face]
    for q in obj_groups(name)[group]:
        if sum(a * b for a, b in zip(q["n"], nv)) < 0.9 or any(abs(p[fa] - plane) > 1e-3 for p in q["p"]) or not _in_quad(q, axes, centre):
            continue
        fv_axis = next((a for a in axes if _fit(q, 1, a)), None)
        fu_axis = next((a for a in axes if _fit(q, 0, a)), None)
        if fu_axis is None or fv_axis is None:
            continue
        cu, cv = _fit(q, 0, fu_axis), _fit(q, 1, fv_axis)
        want = []
        for pt in face_corners(face, piece):
            u = cu[0] + cu[1] * pt[fu_axis]
            v = cv[0] + cv[1] * pt[fv_axis]
            want.append((u * 16, (1 - v) * 16))  # flip_v
        return solve_uv(want, texture, f"{group} {face} {piece}")
    raise ValueError(f"no OBJ quad for {group} {face} {piece}")

def _rect_sub(r, h):
    """r minus h, both (a1, b1, a2, b2) -> list of rects (the ring of strips around h; [] when h covers r)."""
    ia1, ib1, ia2, ib2 = max(r[0], h[0]), max(r[1], h[1]), min(r[2], h[2]), min(r[3], h[3])
    if ia1 >= ia2 or ib1 >= ib2:
        return [r]
    out = []
    if r[0] < ia1: out.append((r[0], r[1], ia1, r[3]))
    if ia2 < r[2]: out.append((ia2, r[1], r[2], r[3]))
    if r[1] < ib1: out.append((ia1, r[1], ia2, ib1))
    if ib2 < r[3]: out.append((ia1, ib2, ia2, r[3]))
    return out

def _piece_uv(face, full, piece):
    """uv (0..16 stretched over the full face) of a sub-rectangle of a face."""
    tl, bl, br, tr = face_corners(face, full)
    ua = next(i for i in range(3) if tl[i] != tr[i]); va = next(i for i in range(3) if tl[i] != bl[i])
    p_tl, _, p_br, _ = face_corners(face, piece)
    f = lambda a, v: round((v - tl[a]) / ((tr[a] if a == ua else bl[a]) - tl[a]) * 16, 4) + 0.0
    return [f(ua, p_tl[ua]), f(va, p_tl[va]), f(ua, p_br[ua]), f(va, p_br[va])]

def arm_elements(size, ctype, d):
    """Mirrors the upstream OBJ arms: only the outer side walls, plus the exposed rings where the next box is narrower
    (the outward face of the wider box / the inward face of a wider outer box). Nothing at the centre joint (the centre cube
    face is absent when connected), nothing at the open outer end, nothing between touching boxes: every such face would show
    up (duplicated, opaque) through the transparent windows of the glass-like textures."""
    boxes = ARMS[size][ctype]
    arm_axis = AXIS[d]
    ai = AXES.index(arm_axis)
    cross = [i for i in range(3) if i != ai]
    outward = d  # face looking away from the centre
    inward = {"down": "up", "up": "down", "north": "south", "south": "north", "west": "east", "east": "west"}[d]
    o_boxes = [orient(b, d) for b in boxes]
    def section(b):
        return (b[cross[0]], b[cross[1]], b[3 + cross[0]], b[3 + cross[1]])
    elements = []
    for i, o in enumerate(o_boxes):
        faces = {}
        for f in ("north", "south", "east", "west", "up", "down"):
            if FACE_AXIS[f] != arm_axis:
                faces[f] = obj_piece_uv(OBJ_NAME[size], d + ctype.upper(), f, o, "#side") if size == "small" else side_face(f, o, arm_axis, size=size)
        elements.append({"from": list(o[:3]), "to": list(o[3:]), "faces": faces})
        # axis faces: (face, neighbour box it touches or None)
        for f, nb in ((outward, o_boxes[i + 1] if i + 1 < len(o_boxes) else None), (inward, o_boxes[i - 1] if i else None)):
            if nb is None:
                continue  # open outer end / the joint with the centre
            sec = section(o)
            pieces = _rect_sub(sec, section(nb))
            # plane of the face: min coordinate for down/north/west faces, max for up/south/east
            plane = o[ai] if f in ("down", "north", "west") else o[3 + ai]
            for pc in pieces:
                lo = [0, 0, 0]; hi = [0, 0, 0]
                lo[ai] = hi[ai] = plane
                lo[cross[0]], lo[cross[1]], hi[cross[0]], hi[cross[1]] = pc
                piece = tuple(lo) + tuple(hi)
                if size == "small":
                    ring = obj_piece_uv(OBJ_NAME[size], d + ctype.upper(), f, piece, "#side")
                else:
                    ring = {"uv": _piece_uv(f, o, piece), "texture": "#center_down"}
                elements.append({"from": lo, "to": hi, "faces": {f: ring}})
    return elements

# Centre cube. Upstream (TransmitterModelData.getVisualStatus) shows the "side" texture instead of the end cap on a cube face
# whose own connection is none when exactly one pair of opposite perpendicular connections exists (a straight run through
# the block). The centre is therefore split into one single-face model per face and variant, selected with `when` conditions.
OPPOSITE_PAIR = {"x": ("west", "east"), "y": ("down", "up"), "z": ("north", "south")}
FACE_NAME_AXIS = {"down": "y", "up": "y", "north": "z", "south": "z", "west": "x", "east": "x"}
ON = "normal|push|pull"

# upstream: NONE_CONTIGUOUS keeps the OBJ face (texture swapped to #side), NONE_CONTIGUOUS_ROTATED turns the model by 270 deg around
# -direction (= +90 deg around the face normal; geometry stays, uv do not follow). Straight run axis of the unrotated variant per face:
CONTIGUOUS_AXIS = {"down": "z", "up": "z", "north": "y", "south": "y", "west": "y", "east": "y"}

def small_centre_face(face, run_axis=None):
    group = obj_groups(OBJ_NAME["small"])[face + "NONE"]
    nv = _DIR_VEC[face]
    quad = next(q for q in group if sum(a * b for a, b in zip(q["n"], nv)) > 0.9)
    texture = "#center_down" if run_axis is None else "#side"
    rotated = run_axis is not None and run_axis != CONTIGUOUS_AXIS[face]
    want = []
    for q in face_corners(face, (5, 5, 5, 11, 11, 11)):
        pt = tuple(float(c) for c in q)
        if rotated:  # position that ends up at q after the +90 deg turn about the normal: turn q by -90 deg about it
            r = [pt[i] - 8 for i in range(3)]
            n = nv
            cross = (n[1] * r[2] - n[2] * r[1], n[2] * r[0] - n[0] * r[2], n[0] * r[1] - n[1] * r[0])
            dot = sum(a * b for a, b in zip(n, r))
            pt = tuple(-cross[i] + n[i] * dot + 8 for i in range(3))
        i = next(i for i, p in enumerate(quad["p"]) if all(abs(p[k] - pt[k]) < 1e-3 for k in range(3)))
        u, v = quad["t"][i]
        want.append((u * 16, (1 - v) * 16))  # flip_v
    return solve_uv(want, texture, f"centre {face} {run_axis}")

def centre_face_model(size, face, run_axis=None):
    lo, hi = (5, 11) if size == "small" else (4, 12)
    box = (lo, lo, lo, hi, hi, hi)
    if size == "small":
        return {"textures": {"particle": "#center_down"},
                "elements": [{"from": [lo] * 3, "to": [hi] * 3, "faces": {face: small_centre_face(face, run_axis)}}]}
    if run_axis is None:
        fd = {"uv": [0, 0, 16, 16], "texture": "#center_down"}
    else:
        fd = side_face(face, box, run_axis, size=size)
    return {"textures": {"particle": "#center_down"}, "elements": [{"from": [lo] * 3, "to": [hi] * 3, "faces": {face: fd}}]}

def centre_conditions(face):
    """-> {run_axis: when-condition for 'straight run along run_axis'}, plus the 'cap' condition (complement, as OR list)."""
    own = FACE_NAME_AXIS[face]
    ra, rb = [a for a in AXES if a != own]
    out = {}
    for r, o in ((ra, rb), (rb, ra)):
        c = {face: "none"}
        for dname in OPPOSITE_PAIR[r]:
            c[dname] = ON
        for dname in OPPOSITE_PAIR[o]:
            c[dname] = "none"
        out[r] = c
    # complement of both straight-run states as a DNF of two-literal terms over (A,B,C,D) = (ra pair, rb pair) on/off
    lits = [(d, on) for ax in (ra, rb) for d in OPPOSITE_PAIR[ax] for on in (True, False)]
    a, b = OPPOSITE_PAIR[ra]; c_, d_ = OPPOSITE_PAIR[rb]
    names = [a, b, c_, d_]
    def holds(state, term):
        return all(state[n] == on for n, on in term)
    states = [dict(zip(names, bits)) for bits in __import__("itertools").product([False, True], repeat=4)]
    run1 = lambda s: s[a] and s[b] and not s[c_] and not s[d_]
    run2 = lambda s: not s[a] and not s[b] and s[c_] and s[d_]
    want = {tuple(s.items()) for s in states if not run1(s) and not run2(s)}
    terms = []
    for x in names:
        for y in names:
            if x < y:
                for ox in (True, False):
                    for oy in (True, False):
                        t = ((x, ox), (y, oy))
                        if all((not holds(s, t)) or (tuple(s.items()) in want) for s in states):
                            terms.append(t)
    # greedy cover, fewest terms
    covered, chosen = set(), []
    while covered != want:
        best = max(terms, key=lambda t: len({tuple(s.items()) for s in states if holds(s, t)} - covered))
        chosen.append(best)
        covered |= {tuple(s.items()) for s in states if holds(s, best)}
    assert covered == want
    cap = []
    for t in chosen:
        cond = {face: "none"}
        for n, on in t:
            cond[n] = ON if on else "none"
        cap.append(cond)
    return out, {"OR": cap}

def write_json(path, data):
    text = json.dumps(data, indent=2) + "\n"
    if not path.exists() or path.read_text() != text:
        path.write_text(text)

def tier_model_for(stem):
    """tier model of an already converted transmitter blockstate (basic_universal_cable -> small/universal_cable/basic)."""
    base = MODELS / "block" / "transmitter"
    for size in ("small", "large"):
        if (base / size / (stem + ".json")).exists():
            return f"mekanism:block/transmitter/{size}/{stem}"
        for sub in sorted((base / size).iterdir()):
            if sub.is_dir() and stem.endswith("_" + sub.name):
                cand = base / size / sub.name / (stem[: -len(sub.name) - 1] + ".json")
                if cand.exists():
                    return f"mekanism:block/transmitter/{size}/{sub.name}/{stem[: -len(sub.name) - 1]}"
    return None

def transmitter_blockstates():
    arm_dir = MODELS / "block" / "transmitter" / "arm"
    part_root = MODELS / "block" / "transmitter" / "part"
    arm_dir.mkdir(parents=True, exist_ok=True)
    for size in ARMS:
        for ctype in ARMS[size]:
            for d in DIRS:
                write_json(arm_dir / f"{size}_{ctype}_{d}.json",
                           {"textures": {"particle": "#center_down"}, "elements": arm_elements(size, ctype, d)})
    centre_dir = MODELS / "block" / "transmitter" / "centre"
    centre_dir.mkdir(parents=True, exist_ok=True)
    for size in ARMS:
        for f in DIRS:
            write_json(centre_dir / f"{size}_cap_{f}.json", centre_face_model(size, f))
            for r in AXES:
                if r != FACE_NAME_AXIS[f]:
                    write_json(centre_dir / f"{size}_side_{f}_{r}.json", centre_face_model(size, f, r))
    n = 0
    for p in sorted((root / "blockstates").glob("*.json")):
        d = json.loads(p.read_text())
        tier = None
        if "variants" in d and isinstance(d["variants"].get("", None), dict):
            m = d["variants"][""].get("model", "")
            if m.startswith("mekanism:block/transmitter/"):
                tier = m
        elif "multipart" in d and d["multipart"]:
            first = d["multipart"][0]
            m = first["apply"]["model"]
            if "when" not in first and m.startswith("mekanism:block/transmitter/") and "/arm/" not in m and "/part/" not in m:
                tier = m
            elif m.startswith(f"mekanism:block/transmitter/part/{p.stem}/"):
                tier = tier_model_for(p.stem)
        if tier is None:
            continue
        size = "small" if tier.startswith("mekanism:block/transmitter/small/") else "large"
        name = p.stem
        # textures come from the tier model (parent chain only adds the placeholder cube)
        tex = {}
        ref = tier
        while ref and path_of(ref) and path_of(ref).exists():
            m = json.load(open(path_of(ref)))
            for k, v in m.get("textures", {}).items():
                tex.setdefault(k, v)
            ref = m.get("parent")
        arm_tex = {k: tex[k] for k in ("side", "center_down", "side_opaque", "center_opaque") if k in tex}
        # the diversion transporter never shows the contiguous texture (upstream: Diversion model data / hideContiguousJoin=false)
        contiguous = "diversion" not in name
        multipart = []
        (part_root / name).mkdir(parents=True, exist_ok=True)
        for f in DIRS:
            def part(file, parent):
                write_json(part_root / name / (file + ".json"), {"parent": parent, "textures": arm_tex})
                return f"mekanism:block/transmitter/part/{name}/{file}"
            if not contiguous:
                # centre cube face only where there is no connection (upstream: the <side>NONE groups); a connected face would sit inside the arm
                multipart.append({"when": {f: "none"}, "apply": {"model": part(f"cap_{f}", f"mekanism:block/transmitter/centre/{size}_cap_{f}")}})
                continue
            if True:
                runs, cap = centre_conditions(f)
                multipart.append({"when": cap, "apply": {"model": part(f"cap_{f}", f"mekanism:block/transmitter/centre/{size}_cap_{f}")}})
                for r, cond in runs.items():
                    multipart.append({"when": cond, "apply": {"model": part(f"side_{f}_{r}", f"mekanism:block/transmitter/centre/{size}_side_{f}_{r}")}})
        for ctype in ARMS[size]:
            for dr in DIRS:
                model = f"mekanism:block/transmitter/part/{name}/{ctype}_{dr}"
                write_json(part_root / name / f"{ctype}_{dr}.json",
                           {"parent": f"mekanism:block/transmitter/arm/{size}_{ctype}_{dr}", "textures": arm_tex})
                multipart.append({"when": {dr: ctype}, "apply": {"model": model}})
        new = {"multipart": multipart}
        if new != d:
            p.write_text(json.dumps(new, indent=2) + "\n"); n += 1
    print("transmitter blockstates", n)

transmitter_blockstates()

# Flamethrower: the model's barrel points north (-z) after its element rotations. With upstream's display values it ends up drooping
# (75 deg in third person leaves it ~15 deg below horizontal, -15 deg in first person tilts it down too), which in 26.x reads as "pointing down".
# Level it out so it points where the flames are spawned.
def flamethrower_display():
    p = MODELS / "item" / "flamethrower.json"
    if not p.exists():
        return
    d = json.loads(p.read_text())
    disp = d.setdefault("display", {})
    want = {"thirdperson_righthand": [90, 0, 0], "thirdperson_lefthand": [90, 0, 0],
            "firstperson_righthand": [5, 5, 0], "firstperson_lefthand": [5, 5, 0]}
    changed = False
    for k, rot in want.items():
        if k in disp and disp[k].get("rotation") != rot:
            disp[k]["rotation"] = rot
            changed = True
    if changed:
        p.write_text(json.dumps(d, indent=4) + "\n")

flamethrower_display()

# ---------------------------------------------------------------------------------------------------------------------
# Energy cube. Upstream: base.json uses the `mekanism:energy_cube` loader (frame / leds / ports element lists) and
# `energy_cube_sided` blockstates pick the led / port elements per RelativeSide from tile model data. Vanilla has neither, so:
#   energy_cube/base.json            frame elements only (tier models add the `corner` texture)
#   energy_cube/part/<side>_<state>  leds (+ ports when not none) of one side; state none/input = unlit leds, output = lit leds
#                                    (uv shifted by leds.lit_uv_shift, light_emission 15) - same as EnergyCubeBaseGeometry.bake
#   blockstates                      multipart: tier model + one part per facing/side_<side> value (BlockEnergyCube.SIDE_PROPERTIES)
# Idempotent: base.json is only rebuilt while it still carries the loader, blockstates only while they still use `variants`.
ENERGY_SIDES = ("front", "left", "right", "back", "top", "bottom")
ENERGY_FACINGS = ("down", "east", "north", "south", "up", "west")

def energy_cube_models():
    base_path = MODELS / "block" / "energy_cube" / "base.json"
    if not base_path.exists():
        return
    base = json.loads(base_path.read_text())
    if base.get("loader") == "mekanism:energy_cube":
        textures = base["textures"]
        part_dir = base_path.parent / "part"
        part_dir.mkdir(exist_ok=True)
        leds = base["leds"]
        shift_u, shift_v = leds["lit_uv_shift"]
        for side in ENERGY_SIDES:
            for state in ("none", "input", "output"):
                elements = []
                for e in copy.deepcopy(leds[side]):
                    if state == "output":
                        for f in e["faces"].values():
                            if "uv" in f:
                                u0, v0, u1, v1 = f["uv"]
                                f["uv"] = [round(c, 4) for c in (u0 + shift_u, v0 + shift_v, u1 + shift_u, v1 + shift_v)]
                        e["light_emission"] = 15
                    elements.append(e)
                if state != "none":
                    elements += copy.deepcopy(base["ports"][side])
                write_json(part_dir / f"{side}_{state}.json", {"textures": textures, "elements": elements})
        write_json(base_path, {"parent": "block/block", "textures": textures, "elements": base["frame"]})
    for p in sorted((root / "blockstates").glob("*_energy_cube.json")):
        d = json.loads(p.read_text())
        if "variants" not in d:
            continue
        multipart = []
        for key, v in d["variants"].items():
            if isinstance(v, list):
                v = v[0]
            multipart.append((key.split("=", 1)[1], v))
        out = []
        for facing, v in multipart:
            out.append({"when": {"facing": facing}, "apply": dict(v)})
        for facing, v in multipart:
            rot = {k: v[k] for k in ("x", "y") if k in v}
            for side in ENERGY_SIDES:
                for state in ("none", "input", "output"):
                    out.append({"when": {"facing": facing, f"side_{side}": state},
                                "apply": {"model": f"mekanism:block/energy_cube/part/{side}_{state}", **rot}})
        p.write_text(json.dumps({"multipart": out}, indent=2) + "\n")
        print("energy cube blockstate", p.name)

energy_cube_models()
