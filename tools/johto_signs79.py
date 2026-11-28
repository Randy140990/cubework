#!/usr/bin/env python3
"""
(0.79, John's 28 Nov 16:31: "You need to do all the signs in the different places, so Tin Tower, obviously there's a
sign there, can't access it, so just sort that out for me please.") Johto's signs as HeartGold has them, read where
John has put signs.

HeartGold's signs out in Johto (pret/pokeheartgold: each map's zone_event bgs, their scripts' messages) and where they
stand on its map (its whole-region tiles), laid over John's map: a fit of HeartGold's map to his from the doors both
have (each Center's and Mart's, the gates', the towers', ELM's lab: HeartGold's warp to it, John's door), a straight
fit over all of Johto and, round each sign, the nearby doors' own small corrections. Each sign then goes to the nearest
of John's sign blocks there (a sign, or the shelves he stands in for one), if there's one near.

Writes src/main/resources/retromon/data/johto_signs.tsv (x, z on John's map, the place, the words). The game reads a
sign in Johto by the nearest of these to it (game/Game.java's read).

    python3 -I tools/johto_signs79.py <pokeheartgold/files> <bake dir> <John's world folder>
"""
import json, math, os, re, sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import spotworld  # noqa: E402

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(HERE)
RES = os.path.join(ROOT, "src", "main", "resources", "retromon")
R, BAKE = sys.argv[1], sys.argv[2]
WORLD = sys.argv[3] if len(sys.argv) > 3 else None
ZE = R + "/fielddata/eventdata/zone_event"
SC = R + "/fielddata/script/scr_seq"
MS = R + "/msgdata/msg"

# HeartGold's maps out in Johto (and its sea routes), and our places.
PLACE = {"T20": "new_bark_town", "T21": "cherrygrove_city", "T22": "violet_city", "T23": "azalea_town", "T24": "cianwood_city", "T25": "goldenrod_city",
         "T26": "olivine_city", "T27": "ecruteak_city", "T28": "mahogany_town", "T29": "lake_of_rage", "T30": "blackthorn_city", "T31": "silver_cave_outside",
         "W40": "route_40", "W41": "route_41"}
for n in range(26, 49): PLACE["R%02d" % n] = "route_%d" % n

# HeartGold's warp to a building (from a map) and John's door to it: the fit's anchors. (A gate's: the door on that
# map's side of it.)
WARP_DOOR = {
    ("T22", "MAP_VIOLET_POKECENTER_1F"): "violet_city_center", ("T22", "MAP_VIOLET_POKEMART"): "violet_city_mart", ("T22", "MAP_SPROUT_TOWER_1F"): "sprout_tower",
    ("T22", "MAP_VIOLET_POKEMON_SCHOOL"): "earls_academy", ("T22", "MAP_ROUTE_31_VIOLET_GATEHOUSE"): "jgate_r31_w", ("T22", "MAP_VIOLET_ROUTE_36_GATEHOUSE"): "jgate_r36_e",
    ("T23", "MAP_AZALEA_POKECENTER_1F"): "azalea_town_center", ("T23", "MAP_AZALEA_POKEMART"): "azalea_town_mart", ("T23", "MAP_AZALEA_ILEX_FOREST_GATEHOUSE"): "ilex_azalea",
    ("T21", "MAP_CHERRYGROVE_POKECENTER_1F"): "cherrygrove_city_center", ("T21", "MAP_CHERRYGROVE_POKEMART"): "cherrygrove_city_mart",
    ("T24", "MAP_CIANWOOD_POKECENTER_1F"): "cianwood_city_center",
    ("T25", "MAP_GOLDENROD_POKECENTER_1F"): "goldenrod_city_center", ("T25", "MAP_GOLDENROD_MAGNET_TRAIN_STATION_1F"): "goldenrod_magnet_train",
    ("T25", "MAP_ROUTE_35_GOLDENROD_GATEHOUSE"): "jgate_r35_s",
    ("T26", "MAP_OLIVINE_POKECENTER_1F"): "olivine_city_center", ("T26", "MAP_OLIVINE_POKEMART"): "olivine_city_mart",
    ("T27", "MAP_ECRUTEAK_POKECENTER_1F"): "ecruteak_city_center", ("T27", "MAP_ECRUTEAK_POKEMART"): "ecruteak_city_mart",
    ("T27", "MAP_ROUTE_42_ECRUTEAK_GATEHOUSE"): "jgate_r42_w", ("T27", "MAP_ROUTE_38_ECRUTEAK_GATEHOUSE"): "jgate_r38_e",
    ("T27", "MAP_ECRUTEAK_BELL_TOWER_BARRIER_STATION"): "jgate_ecruteak_e",
    ("T28", "MAP_MAHOGANY_POKECENTER_1F"): "mahogany_town_center", ("T28", "MAP_ROUTE_43_MAHOGANY_GATEHOUSE"): "jgate_r43s_n",
    ("T30", "MAP_BLACKTHORN_POKECENTER_1F"): "blackthorn_city_center", ("T30", "MAP_BLACKTHORN_POKEMART"): "blackthorn_city_mart", ("T30", "MAP_ICE_PATH_1F"): "ice_path_blackthorn",
    ("T20", "MAP_NEW_BARK_ELMS_LAB_1F"): "elms_lab", ("T20", "MAP_NEW_BARK_PLAYER_HOUSE_1F"): "nb_home", ("T20", "MAP_NEW_BARK_RIVAL_HOUSE_1F"): "nb_rival",
    ("R32", "MAP_ROUTE_32_POKECENTER_1F"): "route_32_center", ("R32", "MAP_ROUTE_32_RUINS_OF_ALPH_GATEHOUSE"): "jgate_r32_e",
    ("R31", "MAP_DARK_CAVE_ROUTE_31_SIDE"): "dark_cave_route_31", ("R31", "MAP_ROUTE_31_VIOLET_GATEHOUSE"): "jgate_r31_e",
    ("R45", "MAP_DARK_CAVE_ROUTE_45_SIDE"): "dark_cave_route_45", ("R46", "MAP_DARK_CAVE_ROUTE_31_SIDE"): "dark_cave_route_46",
    ("R44", "MAP_ICE_PATH_1F"): "ice_path_route_44", ("R29", "MAP_ROUTE_29_ROUTE_46_GATEHOUSE"): "jgate_r29_s", ("R46", "MAP_ROUTE_29_ROUTE_46_GATEHOUSE"): "jgate_r29_n",
    ("R43", "MAP_ROUTE_43_GATEHOUSE"): "jgate_r43n_s", ("R43", "MAP_ROUTE_43_MAHOGANY_GATEHOUSE"): "jgate_r43s_s",
    ("R34", "MAP_ROUTE_34_ILEX_FOREST_GATEHOUSE"): "ilex_route_34", ("R35", "MAP_ROUTE_35_NATIONAL_PARK_POKEATHALON_GATEHOUSE"): "np_gate_r35_s",
    ("R35", "MAP_ROUTE_35_GOLDENROD_GATEHOUSE"): "jgate_r35_n", ("R36", "MAP_ROUTE_36_NATIONAL_PARK_GATEHOUSE"): "np_gate_r36_e",
    ("R36", "MAP_VIOLET_ROUTE_36_GATEHOUSE"): "jgate_r36_w", ("R36", "MAP_ROUTE_36_RUINS_OF_ALPH_GATEHOUSE"): "jgate_alph_n",
    ("R38", "MAP_ROUTE_38_ECRUTEAK_GATEHOUSE"): "jgate_r38_w", ("R42", "MAP_ROUTE_42_ECRUTEAK_GATEHOUSE"): "jgate_r42_e",
    ("T31", "MAP_MOUNT_SILVER_POKECENTER_1F"): "silver_cave_outside_center", ("T31", "MAP_MOUNT_SILVER_CAVE_1F"): "mt_silver",
}

# Our way of writing them: the games' words in capitals where Gen 2 has them.
CAPS = ["New Bark Town", "Cherrygrove City", "Violet City", "Azalea Town", "Cianwood City", "Goldenrod City", "Olivine City", "Ecruteak City", "Mahogany Town",
        "Blackthorn City", "Lake of Rage", "Mt. Silver", "Mt. Mortar", "Sprout Tower", "Tin Tower", "Bell Tower", "Burned Tower", "Ruins of Alph", "Union Cave",
        "Slowpoke Well", "Ilex Forest", "National Park", "Radio Tower", "Dark Cave", "Ice Path", "Dragon’s Den", "Whirl Islands", "Safari Zone",
        "Battle Frontier", "Moomoo Farm", "Magnet Train", "Day Care", "Tohjo Falls", "Victory Road", "Pokémon League", "Pokémon Center", "Poké Mart",
        "Pokémon Gym", "Gym Leader", "Trainer Tips", "Kanto", "Johto", "Elm", "Falkner", "Bugsy", "Whitney", "Morty", "Chuck", "Jasmine", "Pryce", "Clair",
        "Kurt", "Earl", "Bill", "Gyarados", "Mountain Road", "Mr. Pokémon", "Pokémon Lab", "Pokéathlon", "Lighthouse", "Dance Theater", "Game Corner",
        "Pokémon", "Gym", "Rt.", "Ecruteak", "Goldenrod", "Olivine", "Violet", "Azalea", "Cianwood", "Mahogany", "Blackthorn", "Cherrygrove", "New Bark",
        "Union", "Ilex"]


def house_style(t):
    t = t.replace("’", "'").replace("“", '"').replace("”", '"').replace("…", "...")
    for w in sorted(CAPS, key=len, reverse=True):
        t = re.sub(re.escape(w.replace("’", "'")), lambda m: m.group(0).upper(), t)
    t = t.replace("POKÉMON", "POKéMON").replace("POKÉ", "POKé").replace("RT. ", "ROUTE ")
    # (Gen 2's name for HeartGold's BELL TOWER, as John's map has it.)
    return t.replace("BELL TOWER", "TIN TOWER")


def msgs(code):
    for f in os.listdir(MS):
        m = re.match(r"msg_\d+_%s\.json$" % code, f)
        if m:
            d = json.load(open(os.path.join(MS, f), encoding="utf-8"))
            out = {}
            for mm in d["messages"]:
                t = mm.get("en_US", "")
                out[mm["id"]] = "".join(t) if isinstance(t, list) else t
            return out
    return {}


def script(code):
    for f in os.listdir(SC):
        if re.match(r"scr_seq_\d+_%s\.s$" % code, f): return open(os.path.join(SC, f), encoding="utf-8").read()
    return ""


def pages(text, names):
    # HeartGold's \r starts a new box, \n a new line in it; a player's name (STRVAR) as the game fills it.
    text = re.sub(r"\{STRVAR_1 3, 0, 0\}", names, text)
    text = re.sub(r"\{[^}]*\}", "", text)
    out = []
    for box in re.split(r"[\r\x0c]", text):
        line = " ".join(l.strip() for l in box.split("\n") if l.strip())
        if line: out.append(house_style(line))
    return out


def doors():
    out = {}
    folder = os.path.join(RES, "interiors")
    for f in os.listdir(folder):
        if not f.endswith(".json"): continue
        try: d = json.load(open(os.path.join(folder, f)))
        except Exception: continue
        if isinstance(d, dict) and isinstance(d.get("doors"), dict): out.update(d["doors"])
    return out


cache = {}


def col(x, z):
    rx, rz = x >> 9, z >> 9
    if (rx, rz) not in cache:
        p = os.path.join(BAKE, "%d.%d.npz" % (rx, rz))
        cache[(rx, rz)] = np.load(p) if os.path.exists(p) else None
    d = cache[(rx, rz)]
    if d is None: return "void", -99
    return str(d["names"][d["id"][z - rz * 512, x - rx * 512]]).replace("minecraft:", "").split("[")[0], int(d["y"][z - rz * 512, x - rx * 512])


def main():
    D = doors()
    anchors, signs = [], []
    for f in sorted(os.listdir(ZE)):
        m = re.match(r"\d+_([A-Z0-9]+)\.json$", f)
        if not m or m.group(1) not in PLACE: continue
        code = m.group(1)
        d = json.load(open(os.path.join(ZE, f)))
        for w in d.get("warps", []):
            k = WARP_DOOR.get((code, w["header"]))
            if not k or k not in D: continue
            bl = D[k]["door"]
            wx = sum(b[0] for b in bl) / len(bl) + 0.5
            wz = sum(b[2] for b in bl) / len(bl) + 0.5
            anchors.append((w["x"] + 0.5, w["z"] + 0.5, wx, wz, k))
        src, M = script(code), msgs(code)
        for bg in d.get("bgs", []):
            sid = re.match(r"_EV_scr_seq_(\w+?)_(\d+)", str(bg["scriptId"]))
            if not sid: continue
            label = "scr_seq_%s_%s:" % (sid.group(1), sid.group(2))
            i = src.find(label)
            if i < 0: continue
            body = src[i:i + 700].split("\n\n")[0]
            mm = re.findall(r"(msg_\d+_\w+_\d+)", body)
            if not mm or mm[0] not in M: continue
            # (The houses' signs by name: the player's own and the rival's.)
            names = "{rival}" if "Rival" in body or "RIVAL" in body else "{player}"
            ps = pages(M[mm[0]], names)
            # (Not HeartGold's own new places, which Johto in Retromon hasn't: its Global Terminal, the POKéATHLON, the
            # Battle Frontier.)
            if ps and any(k in " ".join(ps).upper() for k in ("GLOBAL TERMINAL", "POKéATHLON".upper(), "POKÉATHLON", "BATTLE FRONTIER", "PAL PARK")): continue
            if ps: signs.append({"code": code, "place": PLACE[code], "hx": bg["x"] + 0.5, "hz": bg["z"] + 0.5, "lines": ps})
    # Dedupe anchors (a gate's two warps are one door).
    seen, A = set(), []
    for a in anchors:
        if a[4] in seen: continue
        seen.add(a[4])
        A.append(a)
    H = np.array([[a[0], a[1]] for a in A]); Wd = np.array([[a[2], a[3]] for a in A])
    # A straight fit: world = s * hgss + t, each way.
    fx = np.polyfit(H[:, 0], Wd[:, 0], 1)
    fz = np.polyfit(H[:, 1], Wd[:, 1], 1)
    res = Wd - np.stack([np.polyval(fx, H[:, 0]), np.polyval(fz, H[:, 1])], 1)
    print("anchors", len(A), "fit x", fx.round(3), "z", fz.round(3), "residual median", np.median(np.hypot(res[:, 0], res[:, 1])).round(1), "max",
          np.hypot(res[:, 0], res[:, 1]).max().round(1))

    def to_world(hx, hz):
        x, z = np.polyval(fx, hx), np.polyval(fz, hz)
        # The nearby doors' corrections, by how near they are (on HeartGold's map, within 40 tiles).
        d = np.hypot(H[:, 0] - hx, H[:, 1] - hz)
        w = np.where(d < 40, 1 / (d + 3) ** 2, 0)
        if w.sum() > 0:
            x += (w * res[:, 0]).sum() / w.sum() * min(1, w.sum() / (1 / 9 ** 2))
            z += (w * res[:, 1]).sum() / w.sum() * min(1, w.sum() / (1 / 9 ** 2))
        return x, z
    # John's signposts: two pale oak shelves side by side, two high (each sign of his on the map), not part of a longer
    # run of them (a rail, a planter's rim). Found over all of Johto (tools/johto_signs79.py's scan of his world).
    posts = []
    if WORLD:
        Wd2 = spotworld.World(WORLD)
        shelves = set()
        for x0 in range(-2780, -1000, 128):
            for z0 in range(40, 1100, 128):
                try:
                    names, ids = Wd2.box(x0, x0 + 127, 16, 48, z0, z0 + 127)
                except Exception:
                    continue
                hit = [i for i, n in enumerate(names) if n.split("[")[0] == "minecraft:pale_oak_shelf"]
                if not hit: continue
                for yy, zz, xx in zip(*np.nonzero(np.isin(ids, hit))): shelves.add((x0 + int(xx), 16 + int(yy), z0 + int(zz)))
        for (x, y, z) in sorted(shelves):
            for ax in ((1, 0), (0, 1)):
                a = (x + ax[0], y, z + ax[1])
                if a in shelves and (x, y + 1, z) in shelves and (a[0], y + 1, a[2]) in shelves and (x, y - 1, z) not in shelves:
                    # Not a run: nothing more along it either side.
                    if (x - ax[0], y, z - ax[1]) in shelves or (x + 2 * ax[0], y, z + 2 * ax[1]) in shelves: continue
                    posts.append((x + 0.5 + ax[0] * 0.5, z + 0.5 + ax[1] * 0.5))
    print("John's signposts in Johto", len(posts))
    # Each of HeartGold's signs to the nearest of John's posts (each post one sign), nearest pairs first, up to 30 blocks.
    pred = [to_world(s["hx"], s["hz"]) for s in signs]
    pairs = sorted((math.hypot(px - qx, pz - qz), i, j) for i, (px, pz) in enumerate(pred) for j, (qx, qz) in enumerate(posts)
                   if abs(px - qx) < 30 and abs(pz - qz) < 30)
    got, taken = {}, set()
    for dd, i, j in pairs:
        if dd > 30 or i in got or j in taken: continue
        got[i] = j
        taken.add(j)
    out = []
    for i, s in enumerate(signs):
        if i in got:
            x, z = posts[got[i]]
            out.append((s["place"], round(x, 1), round(z, 1), " | ".join(s["lines"]), "sign"))
        else:
            x, z = pred[i]
            out.append((s["place"], round(x, 1), round(z, 1), " | ".join(s["lines"]), "guess"))
    # His posts with none of HeartGold's: the TIN TOWER's (Gen 2's words for it, as its CRYSTAL sign has them).
    for j, (x, z) in enumerate(posts):
        if j in taken: continue
        if -1995 < x < -1960 and 350 < z < 380:
            out.append(("ecruteak_city", round(x, 1), round(z, 1), "TIN TOWER | A legendary POKéMON is said to roost here.", "sign"))
    snapped = len(got)
    path = os.path.join(RES, "data", "johto_signs.tsv")
    with open(path, "w", encoding="utf-8") as f:
        f.write("# (0.79) Johto's signs as HeartGold has them (tools/johto_signs79.py), where John has put signs on his map (sign: on one of his;\n")
        f.write("# guess: where HeartGold's map says, none of his near). The game reads one there.\n# place\tx\tz\tlines\twhere\n")
        for r in out: f.write("\t".join(str(v) for v in r) + "\n")
    print("signs", len(out), "on John's", snapped)


if __name__ == "__main__":
    main()
