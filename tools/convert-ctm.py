#!/usr/bin/env python3
"""Connected textures for the multiblock / casing blocks (replacement for the Connected Textures Mod upstream Mekanism relies on).

Upstream marks the block textures with a CTM section in their .png.mcmeta (type CTM = 2x2 compact sheet in textures/ctm, or a 12x4 "full" 47 tile sheet when a
proxy is given, plus a connect_to list). Vanilla ignores that, so the blocks only show the unconnected texture. Here the blocks get six boolean block state
properties (ctm_down, ctm_up, ctm_north, ctm_south, ctm_west, ctm_east; see io.github.joelyeen.mekanismfabric.ctm.CtmConnections) that say if the neighbour in that
direction is in the same connection group, and this script generates, for every block state variant and each of the 64 connection masks, a model whose faces pick the
right tile / tile quarters of the CTM sheet. The blockstate files are rewritten to select the model by mask.

The per-mask models (diagonals unknown: both edges of a corner connected counts as the diagonal being connected too) are only the fallback / item / particle
model. The in-world rendering of these blocks is done by the dynamic model io.github.joelyeen.mekanismfabric.ctm.client.CtmBlockStateModel, which reads the 3x3x3
neighbourhood of the block from the world (8 neighbours per face incl. diagonals and CTM's "obscured neighbour" rule) and picks the tile from the data this script
writes to ctm_specs.json (per block variant: layers of per face texture descriptors, the face view geometry, the 256 entry mask -> 47 tile table).

Idempotent: the generated models live in models/block/ctm (wiped on each run) and the blockstates are always rewritten from the table below. Must run after
convert-assets.py / convert-models.py. Usage: convert-ctm.py <assets/mekanism dir>
"""
import json, pathlib, shutil, sys

root = pathlib.Path(sys.argv[1])
models = root / "models" / "block"
textures = root / "textures"

DIRS = ["down", "up", "north", "south", "west", "east"]  # Direction.get3DDataValue() order, mirrored by CtmConnections.PROPERTIES
PROP = {d: "ctm_" + d for d in DIRS}

# (blockstate name) -> list of (state properties, model(s)); a model is a path below models/block, or a list of (path, weight)
S = "induction/cell/"
BLOCKS = {
    "dynamic_tank": [({}, "dynamic_tank")],
    "dynamic_valve": [({}, "dynamic_valve")],
    "induction_casing": [({}, "induction/casing")],
    "induction_port": [({"active": "false"}, "induction/port"), ({"active": "true"}, "induction/port_output")],
    "boiler_casing": [({}, "boiler_casing")],
    "boiler_valve": [({"mode": "input"}, "boiler_valve_input"), ({"mode": "output_steam"}, "boiler_valve_output_steam"),
                     ({"mode": "output_coolant"}, "boiler_valve_output_coolant")],
    "sps_casing": [({}, "sps_casing")],
    "sps_port": [({"active": "false"}, "sps_port"), ({"active": "true"}, "sps_port_output")],
    "thermal_evaporation_block": [({}, [("thermal_evaporation/block", 10), ("thermal_evaporation/block_1", 8),
                                        ("thermal_evaporation/block_2", 3), ("thermal_evaporation/block_3", 1)])],
    "thermal_evaporation_valve": [({}, "thermal_evaporation/valve")],
    "thermal_evaporation_controller": [({"facing": f, "active": a}, ("controller", f, a == "true"))
                                       for a in ("false", "true") for f in ("north", "south", "east", "west")],
    "teleporter_frame": [({}, "teleporter_frame")],
    "teleporter": [({}, "teleporter")],
    "steel_casing": [({}, "steel_casing")],
    "structural_glass": [({}, "structural_glass")],
    "pressure_disperser": [({}, "pressure_disperser")],
    "superheating_element": [({"active": "false"}, "superheating_element"), ({"active": "true"}, "superheating_element_active")],
}
for tier in ("basic", "advanced", "elite", "ultimate"):
    BLOCKS[tier + "_induction_cell"] = [({}, "induction/cell/" + tier)]
    BLOCKS[tier + "_induction_provider"] = [({}, "induction/provider/" + tier)]

# 47 tile ("optifine_full", 12x4 tiles of 16px) lookup, key = (top, right, bottom, left, notch top-left, notch top-right, notch bottom-right, notch bottom-left) where
# the edge flags say if the neighbour at that edge of the face is connected and a notch flag is set when both adjacent edges are connected but the diagonal neighbour in
# between is not (the sheet then shows the little inside corner mark). Derived from the pixels of textures/ctm/thermal_evaporation_block*_full.png (border line next
# to a not connected edge, dark L shaped mark at the corner of a notch). NOTE: tiles 4/5/16/17 are the *notched* variants of the bottom-right / bottom-left / top-right /
# top-left outer corners (mark at the corner), the plain outer corner tiles are 13/15/37/39; the boiler casing sheet draws no mark in either so it looks the same there.
# Tile 47 duplicates 26 and is unused.
FULL47 = {
    (0,0,0,0,0,0,0,0): 0,
    (0,0,0,1,0,0,0,0): 3,
    (0,0,1,0,0,0,0,0): 12,
    (0,0,1,1,0,0,0,0): 15,
    (0,0,1,1,0,0,0,1): 5,
    (0,1,0,0,0,0,0,0): 1,
    (0,1,0,1,0,0,0,0): 2,
    (0,1,1,0,0,0,0,0): 13,
    (0,1,1,0,0,0,1,0): 4,
    (0,1,1,1,0,0,0,0): 14,
    (0,1,1,1,0,0,0,1): 31,
    (0,1,1,1,0,0,1,0): 29,
    (0,1,1,1,0,0,1,1): 7,
    (1,0,0,0,0,0,0,0): 36,
    (1,0,0,1,0,0,0,0): 39,
    (1,0,0,1,1,0,0,0): 17,
    (1,0,1,0,0,0,0,0): 24,
    (1,0,1,1,0,0,0,0): 27,
    (1,0,1,1,0,0,0,1): 41,
    (1,0,1,1,1,0,0,0): 43,
    (1,0,1,1,1,0,0,1): 19,
    (1,1,0,0,0,0,0,0): 37,
    (1,1,0,0,0,1,0,0): 16,
    (1,1,0,1,0,0,0,0): 38,
    (1,1,0,1,0,1,0,0): 42,
    (1,1,0,1,1,0,0,0): 40,
    (1,1,0,1,1,1,0,0): 18,
    (1,1,1,0,0,0,0,0): 25,
    (1,1,1,0,0,0,1,0): 30,
    (1,1,1,0,0,1,0,0): 28,
    (1,1,1,0,0,1,1,0): 6,
    (1,1,1,1,0,0,0,0): 26,
    (1,1,1,1,0,0,0,1): 33,
    (1,1,1,1,0,0,1,0): 32,
    (1,1,1,1,0,0,1,1): 11,
    (1,1,1,1,0,1,0,0): 44,
    (1,1,1,1,0,1,0,1): 35,
    (1,1,1,1,0,1,1,0): 10,
    (1,1,1,1,0,1,1,1): 20,
    (1,1,1,1,1,0,0,0): 45,
    (1,1,1,1,1,0,0,1): 23,
    (1,1,1,1,1,0,1,0): 34,
    (1,1,1,1,1,0,1,1): 8,
    (1,1,1,1,1,1,0,0): 22,
    (1,1,1,1,1,1,0,1): 9,
    (1,1,1,1,1,1,1,0): 21,
    (1,1,1,1,1,1,1,1): 46,
}
assert len(FULL47) == 47 and len(set(FULL47.values())) == 47


def full_tile(t, r, b, l, dtl=1, dtr=1, dbr=1, dbl=1):
    """Tile index for the connection flags of the four edges and the four diagonals (a diagonal only matters when both adjacent edges are connected)."""
    return FULL47[(t, r, b, l, int(t and l and not dtl), int(t and r and not dtr), int(b and r and not dbr), int(b and l and not dbl))]


# view (u right, v down) coordinates in 0..16 of a face -> block coordinates; matches the default uv of vanilla model faces
W = {
    "north": lambda u, v: (16 - u, 16 - v, 0),
    "south": lambda u, v: (u, 16 - v, 16),
    "west": lambda u, v: (0, 16 - v, u),
    "east": lambda u, v: (16, 16 - v, 16 - u),
    "up": lambda u, v: (u, 16, v),
    "down": lambda u, v: (u, 0, 16 - v),
}
VEC = {(1, 0, 0): "east", (-1, 0, 0): "west", (0, 1, 0): "up", (0, -1, 0): "down", (0, 0, 1): "south", (0, 0, -1): "north"}
OUT = {"north": (0, 0, -1), "south": (0, 0, 1), "west": (-1, 0, 0), "east": (1, 0, 0), "up": (0, 1, 0), "down": (0, -1, 0)}


def neighbour_dirs(face):
    """Directions of the neighbours at the top/right/bottom/left edge of the face as seen when looking at it."""
    o = W[face](0, 0)
    ur = tuple(a - b for a, b in zip(W[face](1, 0), o))
    vd = tuple(a - b for a, b in zip(W[face](0, 1), o))
    neg = lambda t: tuple(-x for x in t)
    return {"t": VEC[neg(vd)], "r": VEC[ur], "b": VEC[vd], "l": VEC[neg(ur)]}


EDGES = {f: neighbour_dirs(f) for f in W}


def num(x):
    x = round(x, 5)
    return int(x) if x == int(x) else x


def load(path):
    return json.loads(path.read_text(encoding="utf-8"))


def model_file(mid):
    assert mid.startswith("mekanism:block/") or not mid.startswith("mekanism:"), mid
    return models / (mid[len("mekanism:block/"):] + ".json")


def resolve_model(path):
    """Flattens the parent chain: -> (textures, elements or None, vanilla parent or None)."""
    data = load(models / (path + ".json"))
    parent = data.get("parent")
    tex, elements, vanilla = {}, None, None
    if parent:
        if parent.startswith("mekanism:block/"):
            tex, elements, vanilla = resolve_model(parent[len("mekanism:block/"):])
        else:
            vanilla = parent.replace("minecraft:", "")
    tex = dict(tex)
    tex.update(data.get("textures", {}))
    return tex, data.get("elements", elements), vanilla


def tex_ref(tex, ref):
    seen = 0
    while ref.startswith("#"):
        ref = tex[ref[1:]]
        seen += 1
        assert seen < 20
    return ref


def layers_of(path):
    """-> (particle texture, [(faces {dir: texture id}, light emission)])."""
    tex, elements, vanilla = resolve_model(path)
    layers = []
    if elements:
        for el in elements:
            assert el["from"] == [0, 0, 0] and el["to"] == [16, 16, 16], (path, el.get("name"))
            layers.append(({d: tex_ref(tex, f["texture"]) for d, f in el["faces"].items()}, el.get("light_emission", 0)))
    elif vanilla == "block/cube_all":
        layers.append(({d: tex_ref(tex, "#all") for d in DIRS}, 0))
    elif vanilla == "block/cube_bottom_top":
        faces = {d: tex_ref(tex, "#side") for d in DIRS}
        faces["up"], faces["down"] = tex_ref(tex, "#top"), tex_ref(tex, "#bottom")
        layers.append((faces, 0))
    else:
        raise SystemExit("unsupported model " + path + " " + str(vanilla))
    particle = tex_ref(tex, "#particle") if "particle" in tex else layers[0][0].get("north") or next(iter(layers[0][0].values()))
    return particle, layers


def ctm_desc(tid):
    """Texture id -> ('plain', id) | ('compact', sheet, base) | ('full', sheet)."""
    if tid.startswith("mekanism:block/"):
        meta = textures / "block" / (tid[len("mekanism:block/"):] + ".png.mcmeta")
        if meta.exists():
            ctm = load(meta).get("ctm")
            if ctm:
                if ctm.get("proxy"):
                    return ("full", ctm["proxy"])
                return ("compact", ctm["textures"][0], tid)
    return ("plain", tid)


class Model:
    def __init__(self, particle):
        self.tex = {"particle": particle}
        self.elements = []

    def var(self, tid):
        for k, v in self.tex.items():
            if v == tid and k != "particle":
                return "#" + k
        k = "t%d" % len(self.tex)
        self.tex[k] = tid
        return "#" + k

    def quad(self, face, u0, v0, u1, v1, tid, suv, emission=0, offset=0.0):
        a, b = W[face](u0, v0), W[face](u1, v1)
        lo = [min(x, y) for x, y in zip(a, b)]
        hi = [min(max(x, y), 16) for x, y in zip(a, b)]
        if offset:
            lo = [x + o * offset for x, o in zip(lo, OUT[face])]
            hi = [x + o * offset for x, o in zip(hi, OUT[face])]
        el = {"from": [num(x) for x in lo], "to": [num(x) for x in hi],
              "faces": {face: {"uv": [num(x) for x in suv], "texture": self.var(tid), "cullface": face}}}
        if emission:
            el["light_emission"] = emission
        self.elements.append(el)

    def face(self, face, desc, mask, emission=0, offset=0.0):
        conn = {e: bool(mask >> DIRS.index(d) & 1) for e, d in EDGES[face].items()}
        kind = desc[0]
        if kind == "plain":
            self.quad(face, 0, 0, 16, 16, desc[1], (0, 0, 16, 16), emission, offset)
        elif kind == "full":
            #Diagonals are unknown here (fallback models): assume them connected, so only plain outer corners and edges are used
            idx = full_tile(int(conn["t"]), int(conn["r"]), int(conn["b"]), int(conn["l"]))
            col, row = idx % 12, idx // 12
            self.quad(face, 0, 0, 16, 16, desc[1], (col * 16 / 12, row * 4, (col + 1) * 16 / 12, (row + 1) * 4), emission, offset)
        else:
            sheet, base = desc[1], desc[2]
            #Source of each corner quarter: (texture, tile column, tile row); tile None = the unconnected base texture
            src = {}
            for qy in (0, 1):
                for qx in (0, 1):
                    h = conn["l" if qx == 0 else "r"]
                    v = conn["t" if qy == 0 else "b"]
                    if not h and not v:
                        src[qx, qy] = (base, None)
                    else:
                        src[qx, qy] = (sheet, (0, 0) if h and v else ((1, 0) if v else (0, 1)))

            def region(x0, y0, x1, y1):
                """uv of the face region covering quarters x0..x1, y0..y1 (inclusive) that all come from the same tile."""
                tid, tile = src[x0, y0]
                if tile is None:
                    return (8 * x0, 8 * y0, 8 * x1 + 8, 8 * y1 + 8)
                return (8 * tile[0] + 4 * x0, 8 * tile[1] + 4 * y0, 8 * tile[0] + 4 * x1 + 4, 8 * tile[1] + 4 * y1 + 4)

            def emit(x0, y0, x1, y1):
                self.quad(face, 8 * x0, 8 * y0, 8 * x1 + 8, 8 * y1 + 8, src[x0, y0][0], region(x0, y0, x1, y1), emission, offset)

            if len(set(src.values())) == 1:
                emit(0, 0, 1, 1)
            else:
                for qy in (0, 1):
                    if src[0, qy] == src[1, qy]:
                        emit(0, qy, 1, qy)
                    else:
                        emit(0, qy, 0, qy)
                        emit(1, qy, 1, qy)

    def json(self):
        return {"textures": self.tex, "elements": self.elements}


def build(layers, particle, mask):
    m = Model(particle)
    for faces, emission in layers:
        for face, tid in faces.items():
            m.face(face, ctm_desc(tid), mask, emission)
    return m


def controller_layers(front, active):
    sides = "mekanism:block/thermal_evaporation_block"
    faces = {d: sides for d in DIRS}
    faces[front] = "mekanism:block/thermal_evaporation_controller"
    return faces


def write_model(mid, data):
    f = models / "ctm" / (mid + ".json")
    f.parent.mkdir(parents=True, exist_ok=True)
    f.write_text(json.dumps(data, separators=(",", ":")) + "\n", encoding="utf-8")


def generate(path, kind=None):
    """Writes the 64 mask models of one original model; returns the model id function (mask -> id)."""
    if kind is None:
        particle, layers = layers_of(path)
        name = path
        build_fn = lambda mask: build(layers, particle, mask)
    else:
        _, front, active = kind
        name = "thermal_evaporation/controller_%s_%s" % ("active" if active else "off", front)
        particle = "mekanism:block/thermal_evaporation_block"
        led = "mekanism:block/thermal_evaporation_controller_on_led"

        def build_fn(mask):
            m = Model(particle)
            for face, tid in controller_layers(front, active).items():
                m.face(face, ctm_desc(tid), mask)
            if active:
                #Front LED sits just in front of the block like the machine_front_led model
                m.face(front, ("plain", led), mask, 15, 0.02)
            return m
    for mask in range(64):
        write_model("%s_m%d" % (name, mask), build_fn(mask).json())
    return lambda mask: "mekanism:block/ctm/%s_m%d" % (name, mask)


def desc_json(desc):
    if desc[0] == "plain":
        return {"k": "plain", "tex": desc[1]}
    if desc[0] == "full":
        return {"k": "full", "sheet": desc[1]}
    return {"k": "compact", "sheet": desc[1], "base": desc[2]}


def layers_json(layers):
    """layers: [(faces {dir: texture id}, light emission, offset)] -> json layers of ctm_specs.json."""
    return [{"emission": emission, "offset": offset, "faces": {d: desc_json(ctm_desc(tid)) for d, tid in faces.items()}} for faces, emission, offset in layers]


def spec_alt(item, weight):
    """One (weighted) alternative of a variant: the layers of the original model for the dynamic model."""
    if isinstance(item, tuple):
        _, front, active = item
        layers = [(controller_layers(front, active), 0, 0)]
        if active:
            layers.append(({front: "mekanism:block/thermal_evaporation_controller_on_led"}, 15, 0.02))
    else:
        _, raw = layers_of(item)
        layers = [(faces, emission, 0) for faces, emission in raw]
    return {"weight": weight if weight is not None else 1, "layers": layers_json(layers)}


def views_json():
    """Geometry of the face views: block point (0..16) of a view point (u right, v down; 0..16) = o + u / 16 * u_axis + v / 16 * v_axis, and the directions of the
    neighbours at the top / right / bottom / left edge of the face as seen when looking at it."""
    out = {}
    for face, w in W.items():
        o = w(0, 0)
        out[face] = {"o": list(o), "u": [a - b for a, b in zip(w(16, 0), o)], "v": [a - b for a, b in zip(w(0, 16), o)],
                     "edges": [EDGES[face][e] for e in "trbl"]}
    return out


def mask_table():
    """256 entries: bit 0..7 = top, right, bottom, left, top-left, top-right, bottom-right, bottom-left neighbour connected -> tile of the 47 tile sheets."""
    out = []
    for m in range(256):
        t, r, b, l, dtl, dtr, dbr, dbl = [m >> i & 1 for i in range(8)]
        out.append(full_tile(t, r, b, l, dtl, dtr, dbr, dbl))
    return out


def main():
    shutil.rmtree(models / "ctm", ignore_errors=True)
    cache = {}
    total = 0
    specs = {}
    for block, variants in BLOCKS.items():
        out = {}
        specs[block] = []
        for props, spec in variants:
            if isinstance(spec, str) or (isinstance(spec, tuple) and spec[0] == "controller"):
                weighted = [(spec, None)]
            else:
                weighted = spec
            specs[block].append({"props": props, "alts": [spec_alt(item, weight) for item, weight in weighted]})
            fns = []
            for item, weight in weighted:
                if item not in cache:
                    cache[item] = generate(item, item if isinstance(item, tuple) else None)
                fns.append((cache[item], weight))
            for mask in range(64):
                key = ",".join(["%s=%s" % kv for kv in props.items()] + ["%s=%s" % (PROP[d], "true" if mask >> i & 1 else "false") for i, d in enumerate(DIRS)])
                if len(fns) == 1 and fns[0][1] is None:
                    out[key] = {"model": fns[0][0](mask)}
                else:
                    out[key] = [{"model": fn(mask), "weight": w} for fn, w in fns]
        (root / "blockstates" / (block + ".json")).write_text(json.dumps({"variants": out}, separators=(",", ":")) + "\n", encoding="utf-8")
        total += len(out)
    (root / "ctm_specs.json").write_text(json.dumps({"version": 1, "views": views_json(), "mask_tiles": mask_table(), "blocks": specs}, separators=(",", ":")) + "\n",
                                         encoding="utf-8")
    print("convert-ctm: %d blocks, %d models, %d blockstate variants" % (len(BLOCKS), sum(1 for _ in (models / "ctm").rglob("*.json")), total))


main()
