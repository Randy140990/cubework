#!/usr/bin/env python3
"""
(0.80, John's 28 Nov 17:24: "do all the interiors ... purely building interiors") Johto's buildings, from Crystal's maps
(pret/pokecrystal: each town's and route's warp_events into a building) and where each one's door is on John's map.

Each Crystal building's door: its spot on the town's map, onto HeartGold's whole-region map (the town's own offset, from
the doors both games have), onto John's map by tools/johto_signs79.py's fit (HeartGold's map to his, from the doors both
have), then the nearest of John's doors there (a door block of his, the lower half; the nearest not already a door the
mod has).

Writes tools/johto_buildings79.json: each building's Crystal map, its town, its door on John's map (or none found), how
far from where the fit put it.

    python3 -I tools/johto_inventory79.py <pokeheartgold/files> <bake dir> <John's world folder>
"""
import json, math, os, re, sys, collections

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import spotworld  # noqa: E402
import numpy as np  # noqa: E402

P = "/home/claude/pret/pokecrystal"
R, BAKE, WORLD = sys.argv[1], sys.argv[2], sys.argv[3]
ZE = R + "/fielddata/eventdata/zone_event"

OUTDOOR = {"NewBarkTown": "T20", "CherrygroveCity": "T21", "VioletCity": "T22", "AzaleaTown": "T23", "CianwoodCity": "T24", "GoldenrodCity": "T25",
           "OlivineCity": "T26", "EcruteakCity": "T27", "MahoganyTown": "T28", "LakeOfRage": "T29", "BlackthornCity": "T30", "SilverCaveOutside": "T31",
           "Route40": "W40", "Route41": "W41"}
for n in range(26, 49): OUTDOOR["Route%d" % n] = "R%d" % n
PLACE = {"T20": "new_bark_town", "T21": "cherrygrove_city", "T22": "violet_city", "T23": "azalea_town", "T24": "cianwood_city", "T25": "goldenrod_city",
         "T26": "olivine_city", "T27": "ecruteak_city", "T28": "mahogany_town", "T29": "lake_of_rage", "T30": "blackthorn_city", "T31": "silver_cave_outside",
         "W40": "route_40", "W41": "route_41"}
for n in range(26, 49): PLACE["R%d" % n] = "route_%d" % n


def maps():
    out = {}
    for line in open(os.path.join(P, "data/maps/maps.asm")):
        m = re.match(r"\s*map (\w+), (TILESET_\w+), (\w+), LANDMARK_(\w+)", line)
        if m: out[m.group(1)] = dict(tileset=m.group(2), env=m.group(3), landmark=m.group(4))
    return out


def const_to_map(M):
    # Crystal's warp destinations are constants (VIOLET_GYM); its maps are named in CamelCase (VioletGym).
    def snake(s):
        s = re.sub(r"(?<!^)(?=[A-Z])", "_", s).upper()
        return re.sub(r"([A-Z])(\d)", r"\1_\2", s).replace("_F", "F") if False else re.sub(r"([A-Z])(\d)", r"\1_\2", s)
    out = {}
    for name in M:
        c = re.sub(r"(?<!^)(?=[A-Z])", "_", name).upper()
        c = re.sub(r"([A-Z])(\d)", r"\1_\2", c)
        c = re.sub(r"(\d)_F\b", r"\1F", c)
        out[c] = name
        out[c.replace("__", "_")] = name
    return out


CAVE_TILESETS = {"TILESET_CAVE", "TILESET_DARK_CAVE", "TILESET_ICE_PATH", "TILESET_FOREST", "TILESET_PARK", "TILESET_RUINS_OF_ALPH", "TILESET_JOHTO",
                 "TILESET_JOHTO_MODERN", "TILESET_KANTO", "TILESET_HO_OH_WORD_ROOM", "TILESET_KABUTO_WORD_ROOM", "TILESET_OMANYTE_WORD_ROOM",
                 "TILESET_AERODACTYL_WORD_ROOM", "TILESET_BATTLE_TOWER_OUTSIDE"}


def warps_of(m):
    txt = open(os.path.join(P, "maps", m + ".asm")).read()
    return [dict(x=int(a), z=int(b), to=c, n=int(d)) for a, b, c, d in re.findall(r"warp_event\s+(\d+),\s*(\d+),\s*(\w+),\s*(\d+)", txt)]


def hgss_warps(code):
    for f in os.listdir(ZE):
        if re.match(r"\d+_%s\.json$" % code, f):
            return json.load(open(os.path.join(ZE, f))).get("warps", [])
    return []


def main():
    M = maps()
    C2M = const_to_map(M)
    # The fit of HeartGold's region to John's map (tools/johto_signs79.py's).
    sys.argv = [sys.argv[0], R, BAKE, WORLD]
    import johto_signs79 as JS
    D = JS.doors()
    anchors = []
    for f in sorted(os.listdir(ZE)):
        mm = re.match(r"\d+_([A-Z0-9]+)\.json$", f)
        if not mm or mm.group(1) not in JS.PLACE: continue
        code = mm.group(1)
        for w in json.load(open(os.path.join(ZE, f))).get("warps", []):
            k = JS.WARP_DOOR.get((code, w["header"]))
            if not k or k not in D: continue
            bl = D[k]["door"]
            anchors.append((w["x"] + 0.5, w["z"] + 0.5, sum(b[0] for b in bl) / len(bl) + 0.5, sum(b[2] for b in bl) / len(bl) + 0.5, k))
    seen, A = set(), []
    for a in anchors:
        if a[4] not in seen:
            seen.add(a[4]); A.append(a)
    H = np.array([[a[0], a[1]] for a in A]); Wd = np.array([[a[2], a[3]] for a in A])
    fx, fz = np.polyfit(H[:, 0], Wd[:, 0], 1), np.polyfit(H[:, 1], Wd[:, 1], 1)
    res = Wd - np.stack([np.polyval(fx, H[:, 0]), np.polyval(fz, H[:, 1])], 1)

    def to_world(hx, hz):
        x, z = np.polyval(fx, hx), np.polyval(fz, hz)
        d = np.hypot(H[:, 0] - hx, H[:, 1] - hz)
        w = np.where(d < 40, 1 / (d + 3) ** 2, 0)
        if w.sum() > 0:
            k = min(1, w.sum() / (1 / 9 ** 2))
            x += (w * res[:, 0]).sum() / w.sum() * k
            z += (w * res[:, 1]).sum() / w.sum() * k
        return float(x), float(z)

    used = []
    for k, v in D.items():
        bl = v.get("door") or []
        if bl: used.append((sum(b[0] for b in bl) / len(bl), sum(b[2] for b in bl) / len(bl)))
    Wo = spotworld.World(WORLD)
    out = []
    # HeartGold's own doors out in Johto (its warps from each town and route into a building), each onto John's map.
    skip = ("CAVE", "FOREST", "WELL", "FALLS", "DEN_ENTRANCE", "ICE_PATH", "MOUNT_MORTAR", "WHIRL", "RUINS_OF_ALPH_", "EMBEDDED", "CLIFF_CAVE", "SILVER_CAVE",
            "MOUNT_SILVER_CAVE", "UNION_CAVE", "DARK_CAVE", "TOHJO")
    seen_h = set()
    for code, place in PLACE.items():
        for h in hgss_warps(code):
            hd = h["header"]
            if any(k in hd for k in skip) or (code, hd) in seen_h: continue
            seen_h.add((code, hd))
            hx, hz = h["x"], h["z"]
            wx, wz = to_world(hx + 0.5, hz + 0.5)
            gx, gz = int(math.floor(wx)), int(math.floor(wz))
            # (The ground round about: low in what's there, so a roof isn't taken for it.)
            tops = sorted(JS.col(gx + dx, gz + dz)[1] for dx in range(-12, 13, 2) for dz in range(-12, 13, 2))
            gy = tops[len(tops) // 6]
            names, ids = Wo.box(gx - 16, gx + 16, gy - 3, gy + 6, gz - 16, gz + 16)
            def base(i): return names[i].replace("minecraft:", "").split("[")[0]
            DOORISH = [i for i, nm in enumerate(names) if (base(i).endswith("_door") and "half=lower" in nm)]
            GLASS = [i for i, nm in enumerate(names) if base(i) in ("cyan_stained_glass", "light_blue_stained_glass")]
            DARK = [i for i, nm in enumerate(names) if base(i) in ("black_concrete", "black_wool")]
            SOLID_SKIP = set(DOORISH + GLASS + DARK)
            cands = []
            for yy, zz, xx in zip(*np.nonzero(np.isin(ids, DOORISH + GLASS + DARK))):
                i = ids[yy, zz, xx]
                bx, by, bz = gx - 16 + int(xx), gy - 3 + int(yy), gz - 16 + int(zz)
                if yy == 0 or yy + 1 >= ids.shape[0]: continue
                below, above = ids[yy - 1, zz, xx], ids[yy + 1, zz, xx]
                kind = "door" if i in DOORISH else "glass" if i in GLASS else "dark"
                # A glass or dark doorway: two high, standing on the ground (not a window over a sill).
                if kind != "door":
                    if above != i or below == i or base(below) == "air" or names[below].endswith("glass") or abs(by - (gy + 1)) > 2: continue
                if any(abs(bx + 0.5 - ux) < 2.5 and abs(bz + 0.5 - uz) < 2.5 for ux, uz in used): continue
                nm = names[i]
                facing = re.search(r"facing=(\w+)", nm)
                pen = {"door": 0, "glass": 7, "dark": 9}[kind]
                cands.append((math.hypot(bx + 0.5 - wx, bz + 0.5 - wz) + pen, bx, by, bz, base(i), facing.group(1) if facing else "?"))
            cands.sort()
            best = cands[0] if cands else None
            out.append(dict(code=code, place=place, hgss=hd, hx=hx, hz=hz, fit=[round(wx, 1), round(wz, 1)],
                            door=None if best is None else dict(x=best[1], y=best[2], z=best[3], block=best[4], facing=best[5], dist=round(best[0], 1)),
                            others=[[c[1], c[2], c[3], round(c[0], 1)] for c in cands[1:4]]))
    json.dump(out, open(os.path.join(HERE, "johto_buildings79.json"), "w"), indent=1)
    found = sum(1 for o in out if o["door"])
    print("buildings", len(out), "doors found", found)
    for o in out:
        d = o["door"]
        print("%-16s %-46s %s" % (o["place"], o["hgss"], "(%d,%d,%d) %s %s d=%.1f" % (d["x"], d["y"], d["z"], d["block"], d["facing"], d["dist"]) if d else "NO DOOR"))


if __name__ == "__main__":
    main()
