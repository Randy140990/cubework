"""(0.90) No way puts you inside another one: FireRed's three-by-three stairs in the POKéMON MANSION could set you down on
the steps of the flight you'd come by, and send you straight back up it. Any arrival on a flight's own steps goes to its
foot instead, facing away. fix(rooms) is what tomod.py calls; run by itself it goes over rooms.json as it is."""
import json, os


def fix(rooms):
    n = 0
    for rid, r in rooms.items():
        for w in r["warps"]:
            to, sp = rooms.get(w.get("to") or ""), w.get("spawn")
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
    p = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "..", "..", "src", "main", "resources", "retromon", "interiors", "rooms.json")
    d = json.load(open(p))
    if fix(d["rooms"]): json.dump(d, open(p, "w"), separators=(",", ":"))
