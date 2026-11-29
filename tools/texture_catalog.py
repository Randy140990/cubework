#!/usr/bin/env python3
"""Every texture in a Retromon jar, catalogued (John, 29 Nov 05:02: "a zip folder with every single texture in, and
then ... an artifact with it in as well ... all the different textures you've used for dripstone").

  python3 tools/texture_catalog.py <Retromon jar> <out dir>

Writes into <out dir>:
  Retromon textures/          the zip's folder:
    All textures/<group>/...  every texture once, as it is in the mod
    By Minecraft block/<block>/<texture>.png
                              for each Minecraft block the mod draws differently somewhere, every texture it's drawn
                              with (the Look pack's, everywhere; and each place's own, from area_looks.tsv)
    Retromon textures index.csv
  site/index.json             for the gallery page: every texture, its group, size and uses
  site/data/<chunk>.json      the pictures themselves (base64 PNG), a few MB a file

Where a texture is used comes from the jar itself: area_looks.tsv (each look's blocks, swaps and place), the Look pack's
connected-texture rules (matchBlocks / matchTiles), and the rooms (rooms.json's blocks' models, for the rooms' own
pictures).
"""
import base64, collections, csv, io, json, os, re, shutil, struct, sys, zipfile

JAR, OUT = sys.argv[1], sys.argv[2]
z = zipfile.ZipFile(JAR)
names = z.namelist()
PNG = [n for n in names if n.endswith(".png")]


def size(data):
    if data[:8] == b"\x89PNG\r\n\x1a\n":
        return struct.unpack(">II", data[16:24])
    return (0, 0)


# ---------- groups: what each part of the jar's textures is ----------
GROUPS = [
    ("resourcepacks/retromon_look/assets/minecraft/textures/painting/", "Paintings (the Look pack)"),
    ("resourcepacks/retromon_look/assets/minecraft/textures/particle/", "Particles (the Look pack)"),
    ("resourcepacks/retromon_look/assets/minecraft/textures/entity/", "Entities (the Look pack)"),
    ("resourcepacks/retromon_look/", "Minecraft blocks (the Look pack, everywhere)"),
    ("assets/retromon/textures/block/area/", "Minecraft blocks (one place's own look)"),
    ("assets/retromon/textures/block/interior/", "Rooms (the insides' pictures)"),
    ("assets/retromon/textures/mons/", "Creatures (Retromon's own)"),
    ("assets/retromon/textures/pokemon/", "Pokemon models (Cobblemon's, CC BY-NC)"),
    ("assets/retromon/textures/moves/", "Moves"),
    ("assets/retromon/textures/entity/", "People"),
    ("assets/retromon/textures/outfit/", "People"),
    ("assets/retromon/textures/gear/", "People"),
    ("assets/retromon/textures/gui/", "Screens and UI"),
    ("assets/retromon/textures/light/", "Light"),
]


def group_of(n):
    for p, g in GROUPS:
        if n.startswith(p): return g
    return "Other"


def short(n):
    """A texture's path inside its group's folder."""
    for p, g in GROUPS:
        if n.startswith(p):
            rest = n[len(p):]
            if p == "resourcepacks/retromon_look/":
                rest = rest.replace("assets/minecraft/textures/", "").replace("assets/minecraft/optifine/ctm/retromon/", "connected/")
            if p.startswith("assets/retromon/textures/") and p.endswith(("entity/", "outfit/", "gear/")):
                rest = p.split("/")[-2] + "/" + rest
            return rest
    return n


TEX = {}  # jar path -> entry
for n in PNG:
    data = z.read(n)
    w, h = size(data)
    TEX[n] = {"id": len(TEX), "path": n, "group": group_of(n), "file": short(n), "w": w, "h": h, "bytes": len(data), "uses": []}

AREA = "assets/retromon/textures/block/area/"
LOOKTEX = "resourcepacks/retromon_look/assets/minecraft/textures/block/"
area_names = {n[len(AREA):-4]: n for n in TEX if n.startswith(AREA)}


def use(path, block, how, where):
    u = {"block": block, "how": how, "where": where}
    if path in TEX and u not in TEX[path]["uses"]: TEX[path]["uses"].append(u)


# ---------- the places' own looks (area_looks.tsv) ----------
LOOK_FAMILY = {
    "sign": lambda a: a.startswith("sign_") and not a.endswith(("_o", "_b")),
    "sign_o": lambda a: a.startswith("sign_") and a.endswith("_o"),
    "sign_b": lambda a: a.startswith("sign_") and a.endswith("_b"),
    "wood_sign": lambda a: a.startswith(("wood_sign_", "wood_post")),
    "wood_board": lambda a: a.startswith("wood_shelf"),
    "kerb": lambda a: a.startswith("kerb_"),
    "grass_edge": lambda a: a.startswith(("grass_on_drip_", "drip_shade_")),
    "moss_onto": lambda a: a.startswith("moss_on_cobble_"),
    "sand_edge": lambda a: a.startswith("sand_on_floor_"),
    "leafy": lambda a: a.startswith("leafy_"),
    "leafy_hedge": lambda a: a.startswith("leafy_"),
    "chain": lambda a: a.startswith("chain_"),
    "steam": lambda a: a == "steam",
    "mist": lambda a: a.startswith("mist_"),
    "whirlpool": lambda a: a.startswith("whirlpool"),
}
LOOK_HOW = {
    "swap": "its texture swapped", "panel": "as a panel", "cube": "as a solid block", "glass": "as glass", "hedge": "as a hedge",
    "boulder": "as a boulder", "sign": "as a sign", "sign_o": "as an orange sign", "sign_b": "as a blue sign", "wood_sign": "as a wooden sign",
    "wood_board": "as a wooden board", "kerb": "as a kerb", "grass_edge": "grass's edge onto it", "moss_onto": "moss onto it",
    "sand_edge": "sand's edge onto it", "leafy": "as leaves", "leafy_hedge": "as a leafy hedge", "chain": "as a chain", "steam": "as steam",
    "mist": "as mist", "whirlpool": "as a whirlpool", "prop": "as a prop", "wallboard": "as a wall board",
}
LOOK_ROWS = {}
looks = [l.rstrip("\n").split("\t") for l in z.read("retromon/data/area_looks.tsv").decode().splitlines() if l.strip() and not l.startswith("#")]
for r in looks:
    if len(r) < 9: continue
    look, blocks, swaps = r[0].strip(), [b.strip() for b in r[1].split(",") if b.strip()], r[8].strip()
    where = r[9].strip() if len(r) > 9 else ""
    if len(r) > 10 and r[10].strip() == "interiors": where += " (in the rooms)"
    how = LOOK_HOW.get(look, "as a roof" if look.startswith("roof") else look.replace("_", " "))
    got = []
    if look.startswith("roof"):
        got = [look + s for s in ("_tiles", "_edge", "_under")]
    elif swaps.startswith("prefix:"):
        got = [a for a in area_names if a.startswith(swaps[7:])]
    elif swaps != "-":
        for sw in swaps.split(","):
            new = sw.split("=", 1)[1] if "=" in sw else sw
            for t in new.split("@")[0].split("|"):
                # (Its name, less any mark after it: "!" a glowing one.)
                m = re.match(r"[a-z0-9_]+", t.strip())
                if m: got.append(m.group(0))
    if look in LOOK_FAMILY: got += [a for a in area_names if LOOK_FAMILY[look](a)]
    for b in blocks:
        for t in got:
            # (A glass or a hedge's look: its connected pictures, the name with _0 to _15 after it.)
            for a in ([t] if t in area_names else [a for a in area_names if re.fullmatch(re.escape(t) + r"_\d+", a)]):
                use(area_names[a], b, how, where)
    LOOK_ROWS.setdefault(look, []).append((blocks, how, where))

# ---------- the looks' own models (signs, boulders, leaves, props): their pictures go with the look's blocks ----------
MODEL_LOOK = [(r"osign_", "sign_o"), (r"bsign_", "sign_b"), (r"wsign_", "wood_board"), (r"sign_", "sign"), (r"wood_sign", "wood_sign"),
              (r"[a-z]?boulder", "boulder"), (r"leafy_", "leafy"), (r"prop_", "prop"), (r"chain", "chain")]
for n in names:
    if not (n.startswith("assets/retromon/models/block/") and n.endswith(".json")) or "/interior/" in n: continue
    m = os.path.basename(n)[:-5]
    refs = set(re.findall(r"block/area/([a-z0-9_]+)", z.read(n).decode("utf-8", "ignore")))
    if not refs: continue
    if n.startswith("assets/retromon/models/block/area/"):
        look = next((lk for p, lk in MODEL_LOOK if re.match(p, m)), None)
        for t in refs:
            if t not in area_names: continue
            for blocks, how, where in LOOK_ROWS.get(look, []):
                for b in blocks: use(area_names[t], b, how, where)
    else:
        # (One of the mod's own blocks: the mailbox.)
        for t in refs:
            if t in area_names: use(area_names[t], "retromon:" + m, "the mod's own block", "")

# ---------- the Look pack: its blocks' textures, everywhere, and its connected-texture sets ----------
def block_of_tex(t):
    t = re.sub(r"_(top|side|bottom|front|back|end|overlay|extra|still|flow|side_overlay)$", "", t)
    t = re.sub(r"_(top|side|bottom|front|back|end|overlay|extra)$", "", t)
    return {"grass_block_side": "grass_block", "dirt_path": "dirt_path", "large_fern": "large_fern", "lava": "lava",
            "pointed_dripstone_down_base": "pointed_dripstone", "short_dry_grass": "short_dry_grass"}.get(t, t)


for n in TEX:
    if n.startswith(LOOKTEX):
        t = n[len(LOOKTEX):-4].split("/")[-1]
        b = "pointed_dripstone" if t.startswith("pointed_dripstone") else block_of_tex(t)
        use(n, b, "the Look pack's, everywhere", "everywhere")
for pn in names:
    if not (pn.startswith("resourcepacks/retromon_look/") and pn.endswith(".properties")): continue
    pr = dict(l.split("=", 1) for l in z.read(pn).decode().splitlines() if "=" in l)
    d = pn.rsplit("/", 1)[0] + "/"
    tiles = [n for n in TEX if n.startswith(d)]
    blocks = pr.get("matchBlocks", "").split() or [block_of_tex(os.path.basename(pr.get("matchTiles", "")).replace(".png", ""))]
    how = {"overlay": "a connected edge over it", "repeat": "a repeating pattern over it", "random": "a random choice of"}.get(pr.get("method", ""), pr.get("method", ""))
    for t in tiles:
        for b in blocks:
            if b: use(t, b, "the Look pack: " + how, "everywhere")

# ---------- the rooms: which rooms use each of their pictures ----------
rooms = json.loads(z.read("retromon/interiors/rooms.json"))
rooms = rooms.get("rooms", rooms)
models_tex = {}
for n in names:
    if n.startswith("assets/retromon/models/block/interior/") and n.endswith(".json"):
        pass  # (read lazily below: there are many)
INT = "assets/retromon/textures/block/interior/"
int_names = {n[len(INT):-4]: n for n in TEX if n.startswith(INT)}
# Each room's own name for where its pictures are used comes from the Viewer's export, when there is one beside the jar.
EXPORT = os.environ.get("RETROMON_EXPORT")
if EXPORT and os.path.exists(EXPORT):
    E = json.load(open(EXPORT))

    def snake(k):
        return re.sub(r"[^a-z0-9_]", "_", re.sub(r"(?<!^)(?=[A-Z])", "_", k).lower())

    def safe(nm):
        return nm + "x" if nm.endswith(("_s", "_n")) else nm

    for rid, R in E["rooms"].items():
        label = R.get("name") or rid
        if R.get("floor") and R.get("floor") not in label: label += ", " + R["floor"]
        for k in {f["k"] for f in R.get("faces", []) if f.get("k")}:
            t = safe(snake(k))
            for cand in (t, t + "_dusk", t + "_night"):
                if cand in int_names: use(int_names[cand], "", "in a room", label)

# ---------- anything left: named in the mod's code, or made and not in use right now ----------
SRC = os.environ.get("RETROMON_SRC")
code = ""
if SRC:
    for dp, dn, fn in os.walk(SRC):
        for f in fn:
            if f.endswith(".java"): code += open(os.path.join(dp, f), encoding="utf-8").read()
for n, e in TEX.items():
    if e["uses"] or not e["group"].startswith("Minecraft blocks"): continue
    t = os.path.basename(n)[:-4]
    b = re.sub(r"_\d+$", "", t)
    if code and (('"' + t + '"') in code or ('"' + b + '"') in code or ('"' + b + '_"') in code):
        use(n, "", "drawn by the mod's own code", "")
    else:
        e["group"] = "Made, not in use right now"
        e["file"] = os.path.basename(n)

# ---------- write the zip's folder ----------
root = os.path.join(OUT, "Retromon textures")
if os.path.isdir(root): shutil.rmtree(root)
os.makedirs(root)
for n, e in TEX.items():
    p = os.path.join(root, "All textures", e["group"], e["file"])
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "wb").write(z.read(n))
by_block = collections.defaultdict(list)
for n, e in TEX.items():
    for u in e["uses"]:
        if u["block"]: by_block[u["block"]].append(n)
for b, L in by_block.items():
    d = os.path.join(root, "By Minecraft block", b)
    os.makedirs(d, exist_ok=True)
    seen = set()
    for n in L:
        nm = TEX[n]["file"].replace("/", "_")
        if nm in seen: continue
        seen.add(nm)
        open(os.path.join(d, nm), "wb").write(z.read(n))
open(os.path.join(root, "README.txt"), "w", encoding="utf-8").write(
    "Retromon's textures, from %s.\n\n"
    "All textures/  Every texture in the mod, once, in its group:\n"
    "  Minecraft blocks (the Look pack, everywhere): Retromon's own look for Minecraft's blocks, in every Retromon save.\n"
    "  Minecraft blocks (one place's own look): the looks only some places have (a town's roofs, its paths, its lamps).\n"
    "  Rooms: the insides' own pictures. Creatures: Retromon's own creature designs. Pokemon models: Cobblemon's (CC BY-NC).\n"
    "  Moves, People, Screens and UI, Light, Paintings, Particles.\n"
    "  Made, not in use right now: in the mod's files, but nothing draws them at the moment.\n\n"
    "By Minecraft block/<block>/  For each Minecraft block the mod draws differently somewhere, every texture it's drawn\n"
    "  with (a texture used for several blocks is in each of their folders).\n\n"
    "Retromon textures index.csv  Every texture, its size, the blocks it's used for, how, and where.\n" % os.path.basename(JAR))
with open(os.path.join(root, "Retromon textures index.csv"), "w", newline="", encoding="utf-8") as f:
    w = csv.writer(f)
    w.writerow(["Texture", "Group", "Width", "Height", "Minecraft block", "How it's used", "Where", "In the mod as"])
    for n, e in TEX.items():
        for u in e["uses"] or [{"block": "", "how": "", "where": ""}]:
            w.writerow([e["file"], e["group"], e["w"], e["h"], u["block"], u["how"], u["where"], n])

# ---------- the gallery's data ----------
site = os.path.join(OUT, "site")
if os.path.isdir(site): shutil.rmtree(site)
os.makedirs(os.path.join(site, "data"))
CHUNK = 7_000_000
chunks, cur, cur_size, gi = [], {}, 0, collections.Counter()
order = sorted(TEX.values(), key=lambda e: (e["group"], e["file"]))
for e in order:
    b64 = base64.b64encode(z.read(e["path"])).decode()
    key = re.sub(r"[^a-z]", "", e["group"].lower())[:12]
    if cur and (cur_size + len(b64) > CHUNK or cur.get("_g") != key):
        chunks.append(cur); cur, cur_size = {}, 0
    cur["_g"] = key
    cur[str(e["id"])] = b64
    cur_size += len(b64)
    e["chunk"] = len(chunks)
chunks.append(cur)
for i, c in enumerate(chunks):
    c.pop("_g", None)
    json.dump(c, open(os.path.join(site, "data", "c%02d.json" % i), "w"), separators=(",", ":"))
# (Compact: the groups, blocks, ways and places named once; each texture's uses by block and way, with their places.)
G, Bl, Hw, Wh = [], [], [], []


def ix(L, v):
    try:
        return L.index(v)
    except ValueError:
        L.append(v)
        return len(L) - 1


bix, hix, wix = {}, {}, {}


def fx(d, L, v):
    if v not in d: d[v] = len(L); L.append(v)
    return d[v]


T = []
for e in order:
    by = collections.OrderedDict()
    for u in e["uses"]:
        k = (fx(bix, Bl, u["block"]), fx(hix, Hw, u["how"]))
        by.setdefault(k, [])
        if u["where"]:
            w = fx(wix, Wh, u["where"])
            if w not in by[k]: by[k].append(w)
    T.append([e["id"], ix(G, e["group"]), e["file"], e["w"], e["h"], e["chunk"], [[b, h, ws] for (b, h), ws in by.items()]])
json.dump({"jar": os.path.basename(JAR), "chunks": len(chunks), "groups": G, "blocks": Bl, "hows": Hw, "wheres": Wh, "t": T},
          open(os.path.join(site, "index.json"), "w"), separators=(",", ":"))

# ---------- what it found ----------
print(len(TEX), "textures;", len(by_block), "Minecraft blocks;", len(chunks), "data files")
for g, c in sorted(collections.Counter(e["group"] for e in TEX.values()).items()): print(" ", c, g)
un = [e["file"] for e in TEX.values() if e["group"].startswith("Minecraft blocks") and not e["uses"]]
print(len(un), "block textures with no block found:", un[:60])
unr = [e["file"] for e in TEX.values() if e["group"].startswith("Rooms") and not e["uses"]]
print(len(unr), "room textures with no room found:", unr[:20])
