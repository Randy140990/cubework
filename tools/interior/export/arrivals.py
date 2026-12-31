"""(0.90) No way puts you inside another one: FireRed's three-by-three stairs in the POKéMON MANSION could set you down on
the steps of the flight you'd come by, and send you straight back up it. Any arrival on a flight's own steps goes to its
foot instead, facing away. fix(rooms) is what tomod.py calls; run by itself it goes over rooms.json as it is."""
import json, os

# And the few that put you down inside something (found by walking every way in the game itself, and /chk/wedged.py): the
# way's room and where it goes, and where you stand now (x, z, yaw, and y where it had one).
MOVED = {("rocket_hideout_b1f", "game_corner"): (14.2, 2.5, 90.0),                        # a planter by the poster's stairs
         ("gate_r11_2f", "gate_r11"): (9.35, 1, 90.0), ("gate_r15_2f", "gate_r15"): (9.35, 1, 90.0),  # the bench by the stairs
         ("gate_r16_2f", "gate_r16n"): (9.35, 1, 90.0), ("gate_r18_2f", "gate_r18"): (9.35, 1, 90.0),
         ("safari_rest_center", "safari_zone"): (177, 179.4, 0.0), ("safari_rest_east", "safari_zone"): (319, 135.4, 0.0),  # their doorsteps
         ("safari_rest_north", "safari_zone"): (195, 27.4, 0.0), ("safari_rest_west", "safari_zone"): (49, 148.4, 0.0),
         ("safari_secret_house", "safari_zone"): (34, 125.4, 0.0)}


def fix(rooms):
    n = 0
    for rid, r in rooms.items():
        for w in r["warps"]:
            to, sp = rooms.get(w.get("to") or ""), w.get("spawn")
            at = MOVED.get((rid, w.get("to")))
            if at and sp and (sp["x"], sp["z"]) != at[:2]:
                print("arrival moved:", rid, "->", w["to"], (sp["x"], sp["z"]), "to", at[:2])
                sp["x"], sp["z"], sp["yaw"] = at
                n += 1
                continue
            if not to or not sp: continue
            for f in to["warps"]:
                d = f.get("dir")
                if not d: continue
                up = f["kind"] == "up"
                x0 = f["x0"] + 0.12 if d > 0 else f["x0"] - (0.3 if up else 0)
                x1 = f["x1"] + (0.3 if up else 0) if d > 0 else f["x1"] - 0.12
                if not (x0 - 0.05 < sp["x"] < x1 + 0.05 and f["z0"] - 0.15 < sp["z"] < f["z1"] + 0.05): continue
                start = f["x0"] if d > 0 else f["x1"]
                was = (sp["x"], sp["z"])
                sp["x"], sp["z"], sp["yaw"] = round(start - d * 0.8, 2), (f["z0"] + f["z1"]) / 2, 90.0 if d > 0 else 270.0
                n += 1
                print("arrival moved:", rid, "->", w["to"], was, "to", (sp["x"], sp["z"]))
    return n


if __name__ == "__main__":
    root = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "src", "main", "resources", "retromon", "interiors")
    p = os.path.join(root, "rooms.json")
    d = json.load(open(p))
    if fix(d["rooms"]): json.dump(d, open(p, "w"), separators=(",", ":"))
    # (SEAFOAM ISLANDS: two holes that put you half into a slab.)
    p = os.path.join(root, "seafoam_islands.json")
    d, n = json.load(open(p)), 0
    for r in d["rooms"].values():
        for w in r["warps"]:
            if (w.get("spawn") or {}).get("y") == -0.5: w["spawn"]["y"] = 0; n += 1
    if n: json.dump(d, open(p, "w"), indent=1, ensure_ascii=False); print("seafoam:", n)
