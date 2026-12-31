#!/usr/bin/env python3
"""(0.90, John's 31 Dec: "Let's aim for our creatures then") Retromon's own creatures at rest and on guard, for all 281:

  sleep         a sleeping pose for every one (only TORPOTH had one): shut eyes, slow breath, and its body settled on the
                ground the way its own shape lets it: four legs folded forward under a lowered belly and the chin down; two
                legs, sat down with its legs out and its head on its chest; a bird sat over its feet with its beak on its
                breast; a snake with its head down on its coils; those that fly or float, down on the ground, leaning.
  battle_idle   a stance for the 27 that stood in battle as they stand about (all the birds); and for 25 more the one they
                had already, which the game wasn't told of.

Where things come to rest is worked out from each model: the body goes down till its underside touches, each leg turns till
its foot's on the ground, the neck and head go down till the chin is. It reads and writes the creatures' own files
(assets/retromon/mons/<species>/anim.json and info.json), so run it after any of tools/mons*.py.

    python3 tools/monrest.py            all of them
    python3 tools/monrest.py quailet    (by our name or its folder's)
"""
import json, math, os, sys

import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from monlib import FX, away, bounce, keys, merge, track, wave  # noqa: E402
import monshow  # noqa: E402

MONS = monshow.MONS
R = math.radians


def rot(x, y, z):
    cx, sx, cy, sy, cz, sz = math.cos(x), math.sin(x), math.cos(y), math.sin(y), math.cos(z), math.sin(z)
    return (np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]))


class Body:
    """A model that can be posed with plain numbers, to see how low each part of it reaches (as BedrockModel poses it)."""

    def __init__(self, geo):
        self.bones = geo["minecraft:geometry"][0]["bones"]
        self.by = {b["name"]: b for b in self.bones}
        self.kids = {}
        for b in self.bones: self.kids.setdefault(b.get("parent"), []).append(b["name"])
        self.boxes = {}
        for b in self.bones:
            pv = np.array(b.get("pivot", [0, 0, 0]), float); out = []
            for c in b.get("cubes", []):
                o, s = np.array(c["origin"], float), np.array(c["size"], float)
                cp = np.array(c.get("pivot", b.get("pivot", [0, 0, 0])), float); r = c.get("rotation")
                base = cp if r else pv
                x0, y0, z0 = base[0] - (o[0] + s[0]), base[1] - (o[1] + s[1]), o[2] - base[2]
                P = np.array([[x0 + i * s[0], y0 + j * s[1], z0 + k * s[2]] for i in (0, 1) for j in (0, 1) for k in (0, 1)])
                if r: P = P @ rot(R(r[0]), R(r[1]), -R(r[2])).T + np.array([-(cp[0] - pv[0]), -(cp[1] - pv[1]), cp[2] - pv[2]])
                out.append(P)
            self.boxes[b["name"]] = np.concatenate(out) if out else None

    def under(self, name, stop=()):
        out, q = [], [name]
        while q:
            n = q.pop()
            if n in stop: continue
            out.append(n); q += self.kids.get(n, [])
        return out

    def points(self, pose, names):
        """The corners of these parts' boxes with the body posed so ({bone: (rotation, position, scale)}), up being up."""
        mats = {}

        def mat(n):
            if n in mats: return mats[n]
            b = self.by[n]; par = b.get("parent"); pv = b.get("pivot", [0, 0, 0]); r0 = b.get("rotation", [0, 0, 0])
            if par in self.by: pp = self.by[par].get("pivot", [0, 0, 0]); t = [-(pv[0] - pp[0]), -(pv[1] - pp[1]), pv[2] - pp[2]]; M, T = mat(par)
            else: t = [-pv[0], 24 - pv[1], pv[2]]; M, T = np.eye(3), np.zeros(3)
            r, p, s = pose.get(n, ((0, 0, 0), (0, 0, 0), (1, 1, 1)))
            t = np.array([t[0] - p[0], t[1] - p[1], t[2] + p[2]])
            m = rot(R(r0[0] + r[0]), R(r0[1] + r[1]), -R(r0[2] + r[2])) @ np.diag(s)
            mats[n] = (M @ m, M @ t + T)
            return mats[n]
        out = []
        for n in names:
            if self.boxes.get(n) is None: continue
            M, T = mat(n)
            q = self.boxes[n] @ M.T + T
            q[:, 1] = 24 - q[:, 1]
            out.append(q)
        return np.concatenate(out) if out else None

    def low(self, pose, names):
        q = self.points(pose, names)
        return 99.0 if q is None else float(q[:, 1].min())


def solve(f, a, b, want, n=16):
    """The turn between a and b at which f comes nearest to want (f need not be even: looked at in steps, then closer)."""
    best = min((abs(f(a + (b - a) * i / 24) - want), i) for i in range(25))[1]
    lo, hi = a + (b - a) * max(0, best - 1) / 24, a + (b - a) * min(24, best + 1) / 24
    for _ in range(n):
        m1, m2 = lo + (hi - lo) / 3, hi - (hi - lo) / 3
        if abs(f(m1) - want) <= abs(f(m2) - want): hi = m2
        else: lo = m1
    return (lo + hi) / 2


def fold(f, a, b, clear=0.05, n=32):
    """The first turn from a towards b that brings a leg clear of the ground (or, if none does, the one that comes nearest)."""
    best = None
    for i in range(n + 1):
        x = a + (b - a) * i / n; y = f(x)
        if y >= clear: return x
        if best is None or y > best[0]: best = (y, x)
    return best[1]


def r2(v): return [round(float(x), 2) for x in v]


OVER = set(FX)


def fx(n): return n in OVER or n.startswith("fx") or n.split("_")[0] in ("squint", "dizzy", "faint")


class One:
    def __init__(self, folder):
        self.folder = folder; self.dir = os.path.join(MONS, folder)
        self.info = json.load(open(os.path.join(self.dir, "info.json")))
        self.anims = json.load(open(os.path.join(self.dir, "anim.json")))
        self.b = Body(json.load(open(os.path.join(self.dir, "model.geo.json"))))
        self.n = set(self.b.by); self.all = self.anims["animations"]
        self.sid = self.info["ground"].split(".")[1]
        # How it stands about, held still: what isn't said otherwise stays as that has it (folded wings, a snake's coils).
        calm = monshow.pose_at(self.all, [(self.info["ground"], 0.0)])
        self.calm = {k: (r2(v[0]), r2(v[1]), [round(float(x), 3) for x in v[2]]) for k, v in calm.items()}
        self.solid = [n for n in self.b.by if not fx(n)]
        self.k = max(0.35, min(2.0, self.tall() / 16))

    def tall(self):
        q = self.b.points(self.calm, self.solid); return float(q[:, 1].max() - q[:, 1].min())

    def has(self, *names): return [n for n in names if n in self.n]

    def tree(self, *names, stop=()):
        out = []
        for n in names:
            if n in self.n: out += [x for x in self.b.under(n, stop) if not fx(x)]
        return out

    def add(self, name, length, tracks, loop=True):
        key = "animation.%s.%s" % (self.sid, name)
        self.all[key] = {"loop": loop, "animation_length": length, "bones": {k: v for k, v in tracks.items() if k in self.n}}
        return key

    def save(self):
        json.dump(self.anims, open(os.path.join(self.dir, "anim.json"), "w"), indent=1)
        json.dump(self.info, open(os.path.join(self.dir, "info.json"), "w"), indent=1)

    # ---------- asleep ----------

    LEGS4 = ("leg_front_right", "leg_front_left", "leg_back_right", "leg_back_left", "leg_mid_right", "leg_mid_left")

    def asleep(self):
        """Its resting pose: {bone: [rotation, position]}, over how it stands about."""
        p = {k: [list(v[0]), list(v[1]), list(v[2])] for k, v in self.calm.items()}
        for n in self.b.by: p.setdefault(n, [[0, 0, 0], [0, 0, 0], [1, 1, 1]])
        for n in self.n:
            if fx(n): p[n][2] = [0.001] * 3
        legs4 = self.has(*self.LEGS4)
        legs2 = self.has("leg_right", "leg_left")
        bugs = [n for n in self.n if n.startswith("leg_") and n not in legs4 and n[4:5].isdigit()]
        heads = self.has("neck", "neck2", "head") if "neck" in self.n else self.has("head")
        tails = self.has("tail", "tail2", "tail3", "tail4", "tail5", "tail6")
        wings = [n for n in self.n if n.startswith(("wing", "hindwing"))]
        # The trunk of it: everything but its legs, its neck and head, its tail and its wings.
        trunk = self.tree("root", stop=set(legs4) | set(legs2) | set(heads[:1]) | set(tails[:1]) | {w for w in wings} | set(bugs)
                          | set(self.has("arm_right", "arm_left", "antenna_right", "antenna_left")))
        low = lambda names: self.b.low(p, names)
        out_of = "body" if "body" in self.n else "root"

        def settle(names, to=0.12):
            # Down (or up) till these touch the ground.
            d = low(names) - to
            p[out_of][1][1] -= d
            return d
        bird = bool(self.has("beak_lower", "beak")) and bool(legs2)
        if len(legs4) >= 4:
            settle(trunk)
            for n in legs4:
                front, side = "front" in n, 1 if n.endswith("right") else -1
                shin = n.replace("leg_", "shin_"); foot = [shin] if shin in self.n else []
                # Legs folded forward: turned till the foot's on the ground beside the belly.
                p[n][0] = [0, 0, 0]
                if foot: p[shin][0] = [0, 0, 0]
                leg = self.tree(n)

                def at(a, n=n, leg=leg):
                    p[n][0][0] = a
                    return low(leg)
                a = fold(at, -48, -94)
                p[n][0] = [a, side * (5 if front else 11), side * (0 if front else 3)]
        elif legs2 and not bird:
            # Sat down: its legs out in front, its weight on its bottom, leaning a little forward.
            settle(trunk)
            p[out_of][0][0] += 5
            settle(trunk)
            for n in legs2:
                side = 1 if n.endswith("right") else -1
                shin, foot = n.replace("leg_", "shin_"), n.replace("leg_", "foot_")
                for q in (n, shin, foot):
                    if q in self.n: p[q][0] = [0, 0, 0]
                leg = self.tree(n)

                def at(a, n=n, leg=leg):
                    p[n][0][0] = a
                    return low(leg)
                a = fold(at, -55, -98)
                p[n][0] = [a, side * 9, 0]
                if foot in self.n: p[foot][0] = [18, 0, 0]
            for n in self.has("arm_right", "arm_left"):
                side = 1 if n.endswith("right") else -1
                p[n][0] = [-22, 0, side * -4]
                fore = n.replace("arm_", "forearm_")
                if fore in self.n: p[fore][0] = [-18, 0, side * 10]
        elif bird:
            # Sat over its feet: its body down on its toes, its legs drawn up inside it (a long-legged one's folded forward).
            feet = [n.replace("leg_", "foot_") if n.replace("leg_", "foot_") in self.n else n for n in legs2]
            toes = self.b.points(p, self.tree(*feet))
            thick = min(1.4, float(toes[:, 1].max() - toes[:, 1].min())) if toes is not None and feet[0] != legs2[0] else 0.4
            settle(trunk, thick)
            q = self.b.points(p, trunk); deep = float(q[:, 1].max() - q[:, 1].min())
            for n in legs2:
                leg = self.tree(n); short = 0.05 - low(leg)
                if short > deep * 0.8:
                    foot = n.replace("leg_", "foot_")
                    p[n][0] = [-78, 0, 0]
                    if foot in self.n: p[foot][0] = [60, 0, 0]
                    if low(leg) < 0.05: p[n][1][1] += 0.05 - low(leg)
                elif short > 0: p[n][1][1] += short
        else:
            # A snake, or one that flies, floats or rolls: down on the ground as it is (and leaning, if it's one that hangs in the air).
            snake = any(n.startswith("seg") for n in self.n) and bool(self.has("neck"))
            body = [n for n in self.solid if n not in set(self.tree(*heads[:1]))] if snake else self.solid
            up = self.b.low(self.calm, self.solid)
            if up > 1.0:
                p[out_of][0][2] += 7
                p[out_of][0][0] += 4
            settle([n for n in body if n not in wings] or body)
        # Insects' and crabs' legs drawn in; folded wings held down.
        for n in bugs: p[n][0] = [v * 0.6 for v in p[n][0]]
        jointed = "wing_mid_right" in self.n
        for n in wings:
            side = 1 if n.endswith("right") else -1
            if jointed: p[n] = [[0, 0, 0], p[n][1], [1, 1, 1]]     # (Folded, as they're made: spread, they're opened out and bigger.)
            elif n in ("wing_right", "wing_left", "hindwing_right", "hindwing_left"):
                z = p[n][0][2]
                p[n][0] = [0, 0, max(-12, min(12, z)) if not bird else side * 2]
        for n in self.has("wing_right", "wing_left"):
            # Swung up behind till their tips are off the ground (or, if that won't do it, out to the side a little).
            # (Their very tips may rest a touch into it: better that than held up like a tent.)
            side = 1 if n.endswith("right") else -1; w = self.tree(n); tip = 0.05 - 0.13 * self.tall()

            def up(a, n=n, w=w):
                p[n][0][0] = a
                return low(w)
            if low(w) < tip:
                p[n][0][0] = fold(up, 0, 46, tip, 23)
                if low(w) < tip:
                    def out(a, n=n, w=w, side=side):
                        p[n][0][2] = side * a
                        return low(w)
                    p[n][0][2] = side * fold(out, abs(p[n][0][2]), 60, tip, 30)        # The head: down till the chin's on the ground, if it'll reach; else as far as it goes, on its chest.
        if heads:
            chin = self.tree(heads[0], stop=set(self.has("ear_right", "ear_left", "antenna_right", "antenna_left", "plume", "crest", "trunk", "tongue", "whiskers_right", "whiskers_left")))
            necks = heads[:-1]
            snake = any(n.startswith("seg") for n in self.n) and bool(necks)
            top = 82 if snake else 62 if necks else 30
            if legs2 and not bird: top = 26
            if bird: top = 34
            start = {n: list(p[n][0]) for n in heads}

            def bow(a):
                for n in necks: p[n][0][0] = start[n][0] + a * (1.0 if snake else 0.72) / max(1, len(necks))
                h = heads[-1]
                # (A snake's neck comes down off its coils and its head stays level; others' heads nod with it.)
                p[h][0][0] = start[h][0] + (-a * 0.68 if snake else a * 0.28 if necks else a)
                return low(chin)
            a = solve(bow, 0, top, 0.25)
            if low(chin) < 0.0: a = solve(bow, 0, top, 0.25)
            bow(a)
            self.bowed = a
            h = heads[-1]
            if legs4 or bird: p[h][0][1] += 12
            p[h][0][2] += 5
            # (Turned aside, a corner of it may have gone under: up a touch.)
            under = low(chin)
            if under < 0.05: p[heads[0]][1][1] += 0.1 - under
        # The tail: round to one side, lying on the ground.
        if tails:
            each = min(30, 130 / len(tails))
            for i, n in enumerate(tails): p[n][0] = [0, each * (0.8 if i == 0 else 1), 0]
            rest = self.tree(tails[0])

            def drop(a):
                p[tails[0]][0][0] = a
                return low(rest)
            p[tails[0]][0][0] = solve(drop, -45, 70, 0.1)
        for n, side in (("ear_right", 1), ("ear_left", -1)):
            if n in self.n: p[n][0] = [p[n][0][0] + 12, p[n][0][1], p[n][0][2] - side * 12]
        for n in self.has("jaw", "beak_lower"): p[n][0] = [2, 0, 0]
        for n in self.has("eyelid_right", "eyelid_left"): p[n][2] = [1, 1, 1]
        # Nothing of it under the ground (but for the ends of things it holds, a reed, a quill).
        d = self.b.low(p, [n for n in self.solid if not n.startswith(("wing", "reed", "stick", "staff", "plume", "leaf", "vine"))])
        if d < 0: p[out_of][1][1] -= d
        return p, out_of

    def sleep(self, name="sleep"):
        p, body = self.asleep()
        P = 4.4 if self.k > 1 else 3.6
        t = {}
        for n, (r, q, s) in p.items():
            kw = {}
            if any(abs(v) > 0.05 for v in r): kw["rotation"] = r2(r)
            if any(abs(v) > 0.02 for v in q): kw["position"] = r2(q)
            if any(abs(v - 1) > 0.004 for v in s): kw["scale"] = [round(float(v), 3) for v in s]
            if n in ("eyelid_right", "eyelid_left"): kw["scale"] = [1, 1, 1]
            if kw: t[n] = track(**kw)
        # The breath: slow, the body swelling and settling, the head carried a little on it, an ear or a tail tip twitching.
        s = p[body][2]
        t.setdefault(body, track())
        t[body]["scale"] = [wave(P, 0.012, 0, round(float(s[0]), 3)), wave(P, 0.03, 0, round(float(s[1]), 3)), wave(P, 0.012, 0, round(float(s[2]), 3))]
        if "head" in self.n:
            h = r2(p["head"][0])
            t.setdefault("head", track())
            t["head"]["rotation"] = [wave(P, 1.4, 40, h[0]), h[1], h[2]]
        if "ear_right" in self.n:
            e = r2(p["ear_right"][0])
            t["ear_right"]["rotation"] = keys({0: e, P * 0.62: e, P * 0.65: [e[0] + 9, e[1], e[2] - 9], P * 0.7: e, P: e})
        return self.add(name, P, t)

    # ---------- on guard ----------

    def guard(self):
        """A bird's battle stance: low over bent legs, wings half up and shivering, head down and forward, tail fanned up."""
        c, k = self.calm, self.k
        g = lambda n: c.get(n, ([0, 0, 0], [0, 0, 0], [1, 1, 1]))[0]
        B = 1.1
        t = {n: track(**{kk: v for kk, v in (("rotation", r), ("position", q), ("scale", s)) if any(abs(a - (1 if kk == "scale" else 0)) > 0.004 for a in v)})
             for n, (r, q, s) in c.items() if not n.startswith("eyelid") and not fx(n)}
        t = {n: v for n, v in t.items() if v}
        t["body"] = track(position=[0, bounce(B / 2, 0.55 * k, 0, -0.5 * k), 0], rotation=[wave(B, 1.5, 0, 6), wave(B * 2, 3), 0])
        t["neck"] = track(rotation=[wave(B / 2, 3, 0, 10), 0, 0])
        t["head"] = track(rotation=[wave(B / 2, 2, 90, -12 if "neck" in self.n else -4), wave(B, 5), 0])
        # (Wings half up: as far as it takes to keep their tips off the ground.)
        pose = {n: [list(r), list(q), list(s)] for n, (r, q, s) in c.items()}
        for n in self.b.by: pose.setdefault(n, [[0, 0, 0], [0, 0, 0], [1, 1, 1]])
        pose["body"] = [[7.5, 0, 0], [0, -0.55 * k, 0], [1, 1, 1]]
        for n in self.has("wing_mid_right", "wing_mid_left"): pose[n][0] = [-34, 0, 0]
        lift = 26
        if "wing_right" in self.n:
            w = self.tree("wing_right")

            def at(a):
                pose["wing_right"][0][2] = g("wing_right")[2] + a
                return self.b.low(pose, w)
            lift = fold(at, 26, 84, 0.4, 29) + 4
        for n, side in (("wing_right", 1), ("wing_left", -1)):
            t[n] = track(rotation=[g(n)[0], g(n)[1], wave(B / 4, side * 4, 0, round(g(n)[2] + side * lift, 1))])
        for n in ("wing_mid_right", "wing_mid_left"): t[n] = track(rotation=[wave(B / 2, 4, 0, -34), 0, 0])
        t["tail"] = track(rotation=[wave(B / 2, 4, 0, g("tail")[0] - 14), 0, 0])
        t["plume"] = track(rotation=[wave(B / 2, 6, 0, -14), 0, 0])
        t["leg_right"] = track(rotation=[wave(B, 3, 0, -9), 0, 0]); t["leg_left"] = track(rotation=[wave(B, 3, 180, 9), 0, 0])
        for n in ("head2", "head3"): t[n] = track(rotation=[wave(B / 2, 4, 60, -4), wave(B, 7, 90 if n == "head2" else 200), 0])
        from monlib import eyelids
        return self.add("battle_idle", B * 2, merge(t, eyelids(B * 1.4)))

    def run(self):
        did = []
        if "battle" not in str(self.info["idle"]):
            key = "animation.%s.battle_idle" % self.sid
            if key not in self.all: self.guard(); did.append("stance")
            else: did.append("its own stance")
            self.info["idle"] = key
        # (TORPOTH's own "sleep" is for lying on its back across the road; sat down in a battle, or beside you, it's "rest".)
        as_ = "rest" if self.folder == "snorlax" else "sleep"
        self.info["poses"][as_] = {"anim": self.sleep(as_), "parts": []}; did.append(as_)
        self.save()
        return did


def main(only):
    names = [f for f in sorted(os.listdir(MONS)) if os.path.isdir(os.path.join(MONS, f))]
    n = {}
    for f in names:
        o = One(f)
        if only and f not in only and o.info["name"].lower() not in only: continue
        for d in o.run(): n[d] = n.get(d, 0) + 1
    print(n)


if __name__ == "__main__":
    main([a.lower() for a in sys.argv[1:]])
