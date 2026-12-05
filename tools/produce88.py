#!/usr/bin/env python3
"""
(0.88, John's 5 Dec 12:14: "Change those composters to be filled with like the fruit and stuff as per") The SAFARI
ZONE GATE's composters (John's, at the stalls) drawn heaped with fruit and produce: his blocks stay composters, the
mod draws what's in them (client/AreaLooks' "prop" look, tools/arealooks88.py says which composter has which).

Six heaps: APPLES, ORANGES, MELONS, BERRIES (blue and pink), VEGETABLES (carrots and potatoes) and GREENS (cabbages).
Each a model, block/area/prop_produce_<kind>: the heap's top just under the composter's rim, a few of the fruit
standing proud of it, each in its own picture (block/area/produce_<kind>_top and _fruit), drawn here at 16 by 16.

    python3 -I tools/produce88.py
"""
import json, os, random

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources", "assets", "retromon")
TEX = os.path.join(RES, "textures", "block", "area")
MOD = os.path.join(RES, "models", "block", "area")


def hx(c):
    c = c.lstrip("#")
    return tuple(int(c[i:i + 2], 16) for i in (0, 2, 4))


def shade(c, k):
    return tuple(max(0, min(255, int(v + (255 - v) * k if k > 0 else v * (1 + k)))) for v in c)


def blob(px, cx, cy, r, base, rnd, hi=True):
    """A round fruit seen from above: darker to its edge, a light catch at its top left."""
    for y in range(16):
        for x in range(16):
            d = ((x - cx) ** 2 + (y - cy) ** 2) ** 0.5
            if d <= r:
                k = -0.28 * (d / r) ** 2 + (rnd.random() - 0.5) * 0.06
                px[x, y] = shade(base, k)
    if hi:
        hx_, hy = int(round(cx - r * 0.4)), int(round(cy - r * 0.4))
        if 0 <= hx_ < 16 and 0 <= hy < 16: px[hx_, hy] = shade(base, 0.55)


def heap(kind, seed):
    """The heap's top: fruit packed together over the dark between them."""
    rnd = random.Random(seed)
    im = Image.new("RGB", (16, 16), hx("#3A2A1C"))
    px = im.load()
    for y in range(16):
        for x in range(16):
            px[x, y] = shade(hx("#3A2A1C"), (rnd.random() - 0.5) * 0.2)
    spots = [(2.5, 2.5), (7.5, 2), (12.5, 3), (4.5, 7), (10, 7.5), (14.5, 8), (2, 11.5), (7, 12), (12, 12.5), (5, 15), (10.5, 15.5), (15, 14)]
    if kind == "apples":
        for i, (cx, cy) in enumerate(spots):
            blob(px, cx, cy, 2.6, hx(["#C8282E", "#D93A2E", "#B82030"][i % 3]), rnd)
            px[int(cx), max(0, int(cy - 2))] = hx("#5A3A1E")
    elif kind == "oranges":
        for i, (cx, cy) in enumerate(spots):
            blob(px, cx, cy, 2.6, hx(["#F08A1E", "#F29A2E", "#E57A12"][i % 3]), rnd)
    elif kind == "berries":
        for i in range(26):
            cx, cy = rnd.uniform(0.5, 15.5), rnd.uniform(0.5, 15.5)
            blob(px, cx, cy, 1.5, hx("#3E5FC8" if i % 2 else "#E87AA8"), rnd)
    elif kind == "melons":
        for i, (cx, cy) in enumerate(spots[::2]):
            blob(px, cx, cy, 3.2, hx("#5E9E3A"), rnd)
            for k in range(-3, 4):
                x = int(cx + k)
                if 0 <= x < 16 and k % 2 == 0:
                    for y in range(int(cy - 2), int(cy + 3)):
                        if 0 <= y < 16 and ((x - cx) ** 2 + (y - cy) ** 2) <= 9: px[x, y] = hx("#2E6A24")
        for cx, cy in spots[1::2]:
            blob(px, cx, cy, 2.2, hx("#F2D24A"), rnd)
    elif kind == "veg":
        # Potatoes packed in, carrots laid over them (two pixels thick, their green tops).
        for cx, cy in spots:
            blob(px, cx, cy, 2.4, hx(["#C9A266", "#BE9658", "#D2AE72"][int(cx + cy) % 3]), rnd, hi=False)
        for x0, y0 in ((1, 6), (6, 4), (9, 10), (2, 14), (11, 15), (12, 5)):
            for k in range(6):
                for t in (0, 1):
                    x, y = int(x0 + k * 0.7), int(y0 - k * 0.55) + t
                    if 0 <= x < 16 and 0 <= y < 16: px[x, y] = shade(hx("#EE8A22"), -k * 0.05 - t * 0.1)
            for dx, dy in ((4, -4), (5, -4), (4, -5)):
                x, y = x0 + dx, y0 + dy
                if 0 <= x < 16 and 0 <= y < 16: px[x, y] = hx("#4E9A2E")
    elif kind == "greens":
        for i, (cx, cy) in enumerate(spots):
            blob(px, cx, cy, 2.9, hx(["#8CC85A", "#7AB84A", "#9AD068"][i % 3]), rnd)
            px[int(cx), int(cy)] = hx("#D6EEB0")
    return im


def fruit(kind, seed):
    """One fruit, side on (it fills the face: a little cube that reads as round at this size)."""
    rnd = random.Random(seed)
    base = {"apples": "#C8282E", "oranges": "#F08A1E", "berries": "#3E5FC8", "melons": "#5E9E3A", "veg": "#EE8A22", "greens": "#8CC85A"}[kind]
    im = Image.new("RGB", (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5)) / 8.0
            k = -0.32 * d ** 3 + 0.18 * (1 - y / 15) - 0.06 + (rnd.random() - 0.5) * 0.05
            px[x, y] = shade(hx(base), k)
    if kind == "melons":
        for x in range(1, 16, 3):
            for y in range(16): px[x, y] = shade(hx("#2E6A24"), (rnd.random() - 0.5) * 0.1)
    if kind == "oranges":
        for _ in range(10): px[rnd.randint(1, 14), rnd.randint(1, 14)] = shade(hx(base), -0.18)
    if kind == "greens":
        for x in range(16): px[x, 7] = hx("#D6EEB0")
    if kind == "apples":
        px[4, 3] = px[5, 3] = shade(hx(base), 0.55)
    return im


# A few of the fruit standing proud of the heap: [x0, y0, z0, x1, y1, z1] (pixels), each kind's own.
PROUD = {
    "apples": [[3, 13, 3, 6.5, 16.2, 6.5], [9, 13, 4, 12.5, 16.6, 7.5], [5, 13, 9, 8.5, 15.8, 12.5], [10, 13, 10, 13, 15.6, 13]],
    "oranges": [[3.5, 13, 3, 7, 16.4, 6.5], [9, 13, 3.5, 12.5, 16, 7], [4, 13, 9.5, 7.5, 15.8, 13], [9.5, 13, 9, 13, 16.2, 12.5]],
    "berries": [[4, 13, 4, 6, 15, 6], [10, 13, 5, 12, 15.2, 7], [6, 13, 10, 8, 14.8, 12], [11, 13, 10.5, 13, 15, 12.5], [7.5, 13, 7, 9.5, 15.4, 9]],
    "melons": [[3, 13, 3, 9, 17, 8], [8.5, 13, 8, 13.5, 16.4, 13]],
    "veg": [[3, 13.5, 4, 9, 15, 5.5], [8, 13.5, 9, 13, 15, 10.5], [5, 13, 11, 7, 15.4, 13]],
    "greens": [[3, 13, 3, 8, 16.6, 8], [8.5, 13, 8.5, 13.2, 16.2, 13.2]],
}


def model(kind):
    els = [{"from": [2, 2, 2], "to": [14, 13.5, 14], "faces": {"up": {"texture": "#top", "uv": [0, 0, 16, 16]}}}]
    for b in PROUD[kind]:
        faces = {d: {"texture": "#fruit", "uv": [0, 0, 16, 16]} for d in ("north", "south", "east", "west", "up")}
        els.append({"from": b[:3], "to": b[3:], "faces": faces})
    return {"ambientocclusion": False,
            "textures": {"top": "retromon:block/area/produce_%s_top" % kind, "fruit": "retromon:block/area/produce_%s_fruit" % kind,
                         "particle": "retromon:block/area/produce_%s_top" % kind},
            "elements": els}


def main():
    for i, kind in enumerate(PROUD):
        heap(kind, 880 + i).save(os.path.join(TEX, "produce_%s_top.png" % kind))
        fruit(kind, 890 + i).save(os.path.join(TEX, "produce_%s_fruit.png" % kind))
        json.dump(model(kind), open(os.path.join(MOD, "prop_produce_%s.json" % kind), "w"), indent=1)
    print(len(PROUD), "heaps")


main()
