#!/usr/bin/env python3
"""
(0.88, John's 5 Dec 12:14: "That route, I can't remember, 47, 48, and then the entrance area is now available")
ROUTE 47's and ROUTE 48's wild POKéMON, HeartGold's and SoulSilver's (pret/pokeheartgold's gs_enc_data.json), into
the mod's wild.tsv (ROUTE 47 and 48 aren't in Crystal, whose tables the other Johto routes have). Gen 4's slots,
by the 256: grass 20, 20, 10, 10, 10, 10, 5, 5, 4, 4, 1, 1 per cent; surfing 60, 30, 5, 4, 1; each rod 40, 40, 15, 4,
1. Where HeartGold and SoulSilver differ (ROUTE 48's GROWLITHE or VULPIX), both, the slot shared between them. A
surfing or fishing slot's levels (a spread) as its middle.

    python3 -I tools/johto88_wild.py <gs_enc_data.json>
"""
import json, os, sys

HERE = os.path.dirname(os.path.abspath(__file__))
WILD = os.path.join(HERE, "..", "src", "main", "resources", "retromon", "data", "wild.tsv")
GRASS = [51, 51, 26, 26, 26, 26, 13, 13, 10, 10, 3, 3]
SURF = [154, 77, 13, 10, 2]
ROD = [102, 102, 38, 10, 3]
MAPS = {"R47": "route_47", "R48": "route_48"}


def sp(s):
    return s.replace("SPECIES_", "").lower().replace("farfetchd", "farfetch_d").replace("mr_mime", "mr_mime")


def both(v):
    """A species or a level, or HeartGold's and SoulSilver's: as a list of (value, share)."""
    if isinstance(v, dict) and "HEARTGOLD" in v: return [(v["HEARTGOLD"], 0.5), (v["SOULSILVER"], 0.5)]
    return [(v, 1.0)]


def add(slots, name, lvl, wt):
    for i, (n, l, w) in enumerate(slots):
        if n == name and l == lvl:
            slots[i] = (n, l, w + wt)
            return
    slots.append((name, lvl, wt))


def main():
    enc = {e["map"]: e for e in json.load(open(sys.argv[1]))["encounters"]}
    rows = []
    for m, key in MAPS.items():
        e = enc[m]
        land = e["land"]
        if land["rate"]:
            for t in ("morn", "day", "nite"):
                slots = []
                for wt, s in zip(GRASS, land["mons"]):
                    lv = both(s["level"])
                    for i, (spc, share) in enumerate(both(s["species"][t])):
                        l = lv[min(i, len(lv) - 1)][0]
                        add(slots, sp(spc), l, round(wt * share))
                rows.append((key, "grass", t, str(land["rate"]), ",".join("%s:%d:%d" % x for x in slots)))
        if e["surf"]["rate"]:
            slots = []
            for wt, s in zip(SURF, e["surf"]["mons"]): add(slots, sp(s["species"]), (s["level"]["min"] + s["level"]["max"]) // 2, wt)
            rows.append((key, "water", "any", "5", ",".join("%s:%d:%d" % x for x in slots)))
        for rod in ("old_rod", "good_rod", "super_rod"):
            f = e["fishing"][rod]
            if not f["rate"]: continue
            slots = []
            for wt, s in zip(ROD, f["mons"]): add(slots, sp(s["species"]), (s["level"]["min"] + s["level"]["max"]) // 2, wt)
            rows.append((key, rod, "any", "0", ",".join("%s:%d:%d" % x for x in slots)))
    lines = [l for l in open(WILD, encoding="utf-8").read().split("\n") if l and not any(l.startswith(k + "\t") for k in MAPS.values())]
    lines += ["\t".join(r) for r in rows]
    open(WILD, "w", encoding="utf-8").write("\n".join(lines) + "\n")
    for r in rows: print("\t".join(r))


main()
