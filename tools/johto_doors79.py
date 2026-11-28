#!/usr/bin/env python3
"""
(0.80, John's 28 Nov 17:24: "do all the interiors") Each of Johto's buildings (HeartGold's doors from its towns and routes)
matched to its door on John's map, town by town.

For each town (and route): HeartGold's doors there, the mod's doors already there (its Center's, its Mart's, its gates':
known pairs), and every door of John's round about (a door block's lower half; or a doorway of glass or of black, two
high, standing on the ground, as his GYMs' and his dark doorways are). A fit of the town's HeartGold map onto his (a
scale and an offset each way) from the known pairs and the fit over all Johto (tools/johto_signs79.py), then each
building to the nearest of his doors not taken (door blocks first), the fit made again from those, three times over.

Writes tools/johto_doors79.json.

    python3 -I tools/johto_doors79.py <pokeheartgold/files> <bake dir> <John's world folder>
"""
import json, math, os, re, sys

import numpy as np

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import spotworld  # noqa: E402

R, BAKE, WORLD = sys.argv[1], sys.argv[2], sys.argv[3]
sys.argv = [sys.argv[0], R, BAKE, WORLD]
import johto_signs79 as JS  # noqa: E402
import johto_inventory79 as JI  # noqa: E402

SKIP = ("CAVE", "FOREST", "WELL", "FALLS", "DEN_ENTRANCE", "ICE_PATH", "MOUNT_MORTAR", "WHIRL", "EMBEDDED", "UNION", "TOHJO", "BATTLE_FRONTIER")


def main():
    D = JS.doors()
    W = spotworld.World(WORLD)
    # Known pairs: HeartGold's warp and the mod's door for it.
    known = {}
    for code in JI.PLACE:
        for h in JI.hgss_warps(code):
            k = JS.WARP_DOOR.get((code, h["header"]))
            if k and k in D:
                bl = D[k]["door"]
                known[(code, h["header"])] = (h["x"] + 0.5, h["z"] + 0.5, sum(b[0] for b in bl) / len(bl) + 0.5, sum(b[2] for b in bl) / len(bl) + 0.5, k)
    used = []
    for k, v in D.items():
        bl = v.get("door") or []
        if bl: used.append((sum(b[0] for b in bl) / len(bl) + 0.5, sum(b[2] for b in bl) / len(bl) + 0.5))
    # The fit over all Johto, for a start.
    A = list({v[4]: v for v in known.values()}.values())
    H = np.array([[a[0], a[1]] for a in A]); Wd = np.array([[a[2], a[3]] for a in A])
    gfx, gfz = np.polyfit(H[:, 0], Wd[:, 0], 1), np.polyfit(H[:, 1], Wd[:, 1], 1)
    out = []
    for code, place in JI.PLACE.items():
        warps = [h for h in JI.hgss_warps(code) if not any(s in h["header"] for s in SKIP)]
        # (One per building: a building's two warps, side by side, are one door.)
        blds, seen = [], {}
        for h in warps:
            key = h["header"]
            if key in seen and abs(seen[key]["x"] - h["x"]) + abs(seen[key]["z"] - h["z"]) <= 2: continue
            seen[key] = h
            blds.append(h)
        if not blds: continue
        pairs = [(v[0], v[1], v[2], v[3]) for (c, hd), v in known.items() if c == code]
        sx, ox, sz, oz = gfx[0], gfx[1], gfz[0], gfz[1]
        if pairs:
            # Keep the scale, shift to the town's own known doors.
            ox = np.mean([p[2] - sx * p[0] for p in pairs])
            oz = np.mean([p[3] - sz * p[1] for p in pairs])
        pred = lambda h: (sx * (h["x"] + 0.5) + ox, sz * (h["z"] + 0.5) + oz)
        pts = [pred(h) for h in blds]
        x0, x1 = int(min(p[0] for p in pts)) - 30, int(max(p[0] for p in pts)) + 30
        z0, z1 = int(min(p[1] for p in pts)) - 30, int(max(p[1] for p in pts)) + 30
        tops = sorted(JS.col(x, z)[1] for x in range(x0, x1, 4) for z in range(z0, z1, 4))
        gy = tops[len(tops) // 6]
        names, ids = W.box(x0, x1, gy - 4, gy + 10, z0, z1)
        base = [n.replace("minecraft:", "").split("[")[0] for n in names]
        DOOR = [i for i, n in enumerate(names) if base[i].endswith("_door") and "half=lower" in n]
        GLASS = [i for i, n in enumerate(names) if base[i] in ("cyan_stained_glass", "light_blue_stained_glass")]
        DARK = [i for i, n in enumerate(names) if base[i] in ("black_concrete", "black_wool")]
        cands = []
        for yy, zz, xx in zip(*np.nonzero(np.isin(ids, DOOR + GLASS + DARK))):
            if yy == 0 or yy + 1 >= ids.shape[0]: continue
            i = ids[yy, zz, xx]
            kind = "door" if i in DOOR else "glass" if i in GLASS else "dark"
            below, above = ids[yy - 1, zz, xx], ids[yy + 1, zz, xx]
            if kind != "door" and (above != i or below == i or base[below] == "air" or base[below].endswith("glass")): continue
            bx, by, bz = x0 + int(xx), gy - 4 + int(yy), z0 + int(zz)
            if any(abs(bx + 0.5 - ux) < 2.5 and abs(bz + 0.5 - uz) < 2.5 for ux, uz in used): continue
            # A way in from outside: on one side of it, open ground at its foot (the step outside), clear over it (not
            # a window up a wall, not a door inside a building).
            front = False
            for dx, dz in ((0, 1), (0, -1), (1, 0), (-1, 0)):
                fx, fz = int(xx) + dx, int(zz) + dz
                if not (0 <= fx < ids.shape[2] and 0 <= fz < ids.shape[1]): continue
                if base[ids[yy, fz, fx]] in ("air", "short_grass", "tall_grass", "fern") and base[ids[yy + 1, fz, fx]] == "air" and base[ids[yy - 1, fz, fx]] != "air":
                    front = True
                    break
            if not front and kind != "door": continue
            # (A glass or dark doorway at the ground round about, not up a wall over a porch's roof.)
            if kind != "door":
                lt = sorted(JS.col(bx + ddx, bz + ddz)[1] for ddx in range(-10, 11, 2) for ddz in range(-10, 11, 2))
                if abs(by - (lt[len(lt) // 6] + 1)) > 1: continue
            fm = re.search(r"facing=(\w+)", names[i])
            cands.append(dict(x=bx, y=by, z=bz, kind=kind, block=base[i], facing=fm.group(1) if fm else "?"))
        # (A double door, a wide glass doorway: its blocks side by side are one.)
        merged = []
        for c in sorted(cands, key=lambda c: (c["kind"], c["y"], c["z"], c["x"])):
            for m in merged:
                if m["kind"] == c["kind"] and m["y"] == c["y"] and abs(m["z"] - c["z"]) <= 1 and abs(m["x2"] + 1 - c["x"]) <= 1 and m["z"] == c["z"]:
                    m["x2"] = c["x"]; break
                if m["kind"] == c["kind"] and m["y"] == c["y"] and m["x"] == c["x"] and abs(m["z2"] + 1 - c["z"]) <= 1:
                    m["z2"] = c["z"]; break
            else:
                merged.append(dict(c, x2=c["x"], z2=c["z"]))
        for m in merged:
            m["cx"] = (m["x"] + m["x2"]) / 2 + 0.5
            m["cz"] = (m["z"] + m["z2"]) / 2 + 0.5
        assign = {}
        for it in range(4):
            taken, assign = set(), {}
            pts = [pred(h) for h in blds]
            opts = []
            for bi, (px, pz) in enumerate(pts):
                for ci, m in enumerate(merged):
                    d = math.hypot(m["cx"] - px, m["cz"] - pz)
                    if d < 16: opts.append((d + {"door": 0, "glass": 5, "dark": 7}[m["kind"]], bi, ci))
            for d, bi, ci in sorted(opts):
                if bi in assign or ci in taken: continue
                assign[bi] = (ci, d)
                taken.add(ci)
            fit = pairs + [(blds[bi]["x"] + 0.5, blds[bi]["z"] + 0.5, merged[ci]["cx"], merged[ci]["cz"]) for bi, (ci, d) in assign.items() if d < 10]
            if len(fit) >= 2:
                ox = float(np.median([p[2] - sx * p[0] for p in fit]))
                oz = float(np.median([p[3] - sz * p[1] for p in fit]))
        for bi, h in enumerate(blds):
            k = JS.WARP_DOOR.get((code, h["header"]))
            px, pz = pred(h)
            m = merged[assign[bi][0]] if bi in assign else None
            out.append(dict(code=code, place=place, hgss=h["header"], hx=h["x"], hz=h["z"], fit=[round(px, 1), round(pz, 1)], mod_door=k if k in D else None,
                            door=None if m is None else dict(x0=m["x"], x1=m["x2"], y=m["y"], z0=m["z"], z1=m["z2"], kind=m["kind"], block=m["block"],
                                                             facing=m["facing"], dist=round(assign[bi][1], 1))))
    json.dump(out, open(os.path.join(HERE, "johto_doors79.json"), "w"), indent=1)
    for o in out:
        d = o["door"]
        tag = "mod: " + o["mod_door"] if o["mod_door"] else ("(%d..%d, %d, %d..%d) %s %s %s d=%.1f" % (d["x0"], d["x1"], d["y"], d["z0"], d["z1"], d["kind"], d["block"], d["facing"], d["dist"]) if d else "NO DOOR")
        print("%-16s %-46s %s" % (o["place"], o["hgss"], tag))


if __name__ == "__main__":
    main()
