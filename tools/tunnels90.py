#!/usr/bin/env python3
"""
(0.90, John's 31 Dec 20:04: "is everywhere accessible. That should be accessible to the right places") Ways through the
caves whose insides John hasn't built yet, so nowhere on his map is cut off: UNION CAVE (ROUTE 32 to ROUTE 33), TOHJO
FALLS (ROUTE 27's two mouths), the CLIFF EDGE GATE (CIANWOOD to ROUTE 47), CLIFF CAVE (ROUTE 47 up to ROUTE 48 and the
SAFARI ZONE GATE), MT. MORTAR (ROUTE 42's four mouths), the WHIRL ISLANDS' four, the DRAGON'S DEN and SLOWPOKE WELL.

They're stand-ins, and our own: small caves drawn here (paths, pools, ledges and steps on a grid of two-block steps), not
the games' maps. When John sends a cave of his, its row comes out of CAVES and his goes in as the others did
(tools/caves48.py, tools/caves78.py). In the DARK CAVE's blocks, so its looks are theirs (tools/arealooks90.py).

Writes src/main/resources/retromon/interiors/tunnels.json (rooms and doors), a .bin for each, their items' rows in
data/field_items.tsv, their trainers' in data/trainers.tsv, and tools/interior/tunnels90_data.js for the Interior Viewer.

    python3 -I tools/tunnels90.py
"""
import json, math, os, random, sys

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import caves48  # noqa: E402
import cavecut  # noqa: E402

RES = caves48.RES
DATA = os.path.join(HERE, "..", "src", "main", "resources", "retromon", "data")
F0, HT, UP = 7, 24, 2  # the floor's layer, how high a cave's blocks go, and how far apart its levels are
MC = "minecraft:"
FLOORS = {"rock": ("cyan_terracotta", "tuff", "polished_deepslate"), "pale": ("tuff", "cyan_terracotta", "tuff")}


class Cave:
    """A cave on a grid of steps two blocks square: each step a level (0 up), or rock (None)."""

    def __init__(s, w, d, seed):
        s.w, s.d, s.rng = w, d, random.Random(seed)
        s.lv = [[None] * w for _ in range(d)]
        s.kind = [["."] * w for _ in range(d)]  # . floor, ~ water, = planks, M the mat at a way out, o rocks, and < > ^ v steps going up that way

    def dig(s, pts, r=1.6, level=0, rough=0.5):
        """A passage along some points (or a chamber, for one point), its sides a little rough."""
        if len(pts) == 1: pts = pts * 2
        for (ax, az), (bx, bz) in zip(pts, pts[1:]):
            n = max(1, int(math.hypot(bx - ax, bz - az) * 2))
            for i in range(n + 1):
                t = i / n; cx, cz = ax + (bx - ax) * t, az + (bz - az) * t; rr = r + s.rng.uniform(-rough, rough) * 0.6
                for z in range(max(1, int(cz - rr - 1)), min(s.d - 1, int(cz + rr + 2))):
                    for x in range(max(2, int(cx - rr - 1)), min(s.w - 2, int(cx + rr + 2))):
                        if (x + 0.5 - cx) ** 2 + (z + 0.5 - cz) ** 2 <= rr * rr and s.lv[z][x] is None: s.lv[z][x] = level

    def mouth(s, x, level=0, length=3):
        """A way out at the bottom edge, two steps wide... one: a block and a half either side of its middle."""
        for z in range(s.d - 1 - length, s.d - 1):
            for a in (x - 1, x, x + 1): s.lv[z][a] = level; s.kind[z][a] = "."
        s.kind[s.d - 2][x] = "M"
        for a in (x - 1, x + 1): s.lv[s.d - 2][a] = None

    def pool(s, cx, cz, rx, rz):
        for z in range(s.d):
            for x in range(s.w):
                if s.lv[z][x] is not None and s.kind[z][x] == "." and ((x + 0.5 - cx) / rx) ** 2 + ((z + 0.5 - cz) / rz) ** 2 <= 1: s.kind[z][x] = "~"

    def put(s, ch, *cells):
        for x, z in cells:
            if s.lv[z][x] is None: s.lv[z][x] = 0
            s.kind[z][x] = ch

    def steps(s, d, level, *cells):
        """Steps going up a level the way d points, from that level."""
        for x, z in cells: s.lv[z][x] = level; s.kind[z][x] = d

    def rocks(s, n):
        """A few rock piles against the walls, never where they'd narrow a passage."""
        free = []
        for z in range(2, s.d - 4):
            for x in range(3, s.w - 3):
                if s.kind[z][x] != "." or s.lv[z][x] is None: continue
                near = [(x + a, z + b) for a in (-1, 0, 1) for b in (-1, 0, 1) if (a, b) != (0, 0)]
                wall = sum(s.lv[b][a] is None for a, b in near); odd = any(s.kind[b][a] not in ".~" for a, b in near)
                if 3 <= wall <= 5 and not odd and s.lv[z - 1][x] is None: free.append((x, z))
        s.rng.shuffle(free); done = []
        for x, z in free:
            if len(done) >= n: break
            if all(abs(x - a) + abs(z - b) > 5 for a, b in done): done.append((x, z)); s.kind[z][x] = "o"

    def blocks(s, floors="rock"):
        W, L = s.w * 2, s.d * 2; H = HT; out = ["air"] * (W * L * H)
        at = lambda x, y, z: (y * L + z) * W + x
        main, patch, dark = FLOORS[floors]; rng = random.Random(s.rng.random())
        noise = {}
        def soft(x, z, k):
            """Patches, not speckle: a value that drifts."""
            a, b = x // k, z // k
            for q in ((a, b), (a + 1, b), (a, b + 1), (a + 1, b + 1)):
                if (k, q) not in noise: noise[(k, q)] = rng.random()
            u, v = x / k - a, z / k - b; n = lambda i, j: noise[(k, (a + i, b + j))]
            return (n(0, 0) * (1 - u) + n(1, 0) * u) * (1 - v) + (n(0, 1) * (1 - u) + n(1, 1) * u) * v
        near = [[None] * s.w for _ in range(s.d)]
        for z in range(s.d):
            for x in range(s.w):
                ls = [s.lv[b][a] for b in range(max(0, z - 2), min(s.d, z + 3)) for a in range(max(0, x - 2), min(s.w, x + 3)) if s.lv[b][a] is not None]
                near[z][x] = max(ls) if ls else None
        for z in range(L):
            for x in range(W):
                tx, tz = x // 2, z // 2; lv, k = s.lv[tz][tx], s.kind[tz][tx]
                if lv is None:
                    n = near[tz][tx]
                    if n is None: n = 0
                    top = F0 + n * UP + 3
                    for y in range(0, top): out[at(x, y, z)] = "dripstone_block"
                    out[at(x, top, z)] = "brown_mushroom_block[down=true,east=true,north=true,south=true,up=true,west=true]"
                    continue
                f = F0 + lv * UP  # the first layer of air over this step
                for y in range(0, f - 1): out[at(x, y, z)] = "dripstone_block"
                a, b = soft(x, z, 7), soft(x + 50, z + 90, 5)
                out[at(x, f - 1, z)] = "smooth_sandstone" if k == "M" else dark if b > 0.74 else patch if a > 0.56 else main
                if k == "~":
                    out[at(x, f - 1, z)] = "water[level=0]"; out[at(x, f - 2, z)] = "water[level=0]"
                elif k == "=":
                    out[at(x, f - 1, z)] = "spruce_planks"
                elif k == "o":
                    for y in range(f, f + (2 if (x + z) % 2 == 0 else 1)): out[at(x, y, z)] = "cobblestone"
                elif k in "<>^v":
                    # Two blocks along the way up, each a block's rise in two half steps.
                    i = {">": x % 2, "<": 1 - x % 2, "^": 1 - z % 2, "v": z % 2}[k]; face = {">": "east", "<": "west", "^": "north", "v": "south"}[k]
                    out[at(x, f - 1, z)] = "mud_bricks"
                    if i == 1: out[at(x, f, z)] = "mud_bricks"
                    out[at(x, f + i, z)] = "mud_brick_stairs[facing=%s,half=bottom,shape=straight,waterlogged=false]" % face
        # Ledges: a raised level's edge gets the rock's pale top, so you see where it drops.
        out = [n if n == "air" else n for n in out]
        return W, H, L, [MC + n for n in out]

    def stand(s, x, z):
        """A spot (blocks) and how high it is over the floor, for a step."""
        return x * 2 + 1.0, z * 2 + 1.0, s.lv[z][x] * UP


def union():
    c = Cave(38, 27, 32)
    c.dig([(6.5, 25), (6.5, 19), (10, 15), (8, 9), (14, 5), (22, 6), (25, 11), (21, 16), (25, 20), (31.5, 21), (31.5, 25)], 1.9)
    c.dig([(16, 13)], 3.0); c.dig([(16, 13), (10, 14)], 1.4); c.dig([(31, 9)], 3.2); c.dig([(31, 9), (25, 10)], 1.5); c.dig([(14, 21)], 2.6); c.dig([(14, 21), (20, 17)], 1.4)
    c.mouth(6); c.mouth(31)
    c.pool(17, 13.5, 1.9, 1.4); c.pool(32.4, 8, 1.8, 1.6); c.pool(16, 4.6, 2.6, 0.9); c.rocks(7)
    return dict(id="union_cave_1f", name="Union Cave", floor="1F", place="union_cave_1f", cave=c, haze=[70, 62, 56, 0.14], light=9,
                doors=[("union_cave_route_32", 6, 0, [[-1895, 19, 818], [-1894, 19, 818]], [-1894.0, 19.0, 821.4]), ("union_cave_route_33", 31, 0, [[-1883, 19, 868], [-1882, 19, 868]], [-1882.0, 19.0, 871.4])],
                items=[("great_ball", 14, 20), ("x_attack", 32, 10), ("awakening", 15, 11)],
                people=[("union_cave_1f_t0", "HIKER BRAN", "hiker_2", 9, 11, "down", "geodude:12,geodude:12", 32, ["You hear that drip? I've been counting it for a week.", "Let's make some noise of our own!"], ["Thirty thousand and... I've lost count."], ["Keep the wall on your right and you'll come out at AZALEA."]),
                        ("union_cave_1f_t1", "POKéMANIAC ODELL", "pokemaniac", 23, 8, "left", "slowpoke:15", 60, ["Shh. My SLOWPOKE's having a thought.", "...Oh, forget it. Battle!"], ["It was a good thought, too."], ["There's a well full of them under AZALEA. Well, there was."]),
                        ("union_cave_1f_t2", "FIREBREATHER ASH-LEE", "firebreather", 27, 21, "left", "koffing:14,growlithe:13", 48, ["No torch? Stand back, then!"], ["Phew. I need a drink."], ["Mind your eyebrows on the way out."])],
                folk=[])


def tohjo():
    c = Cave(36, 22, 27)
    c.dig([(5.5, 20), (5.5, 14), (11, 10), (18, 10.5), (25, 10), (30.5, 14), (30.5, 20)], 2.0)
    c.dig([(18, 11)], 5.0); c.dig([(18, 4)], 2.8, level=1)
    c.pool(18, 12, 4.6, 3.4)
    for z in (7, 8, 9): c.put("~", (17, z), (18, z))
    c.put("=", *[(x, 10) for x in range(13, 24) if c.kind[10][x] == "~" or x in (13, 14, 22, 23)])
    c.mouth(5); c.mouth(30); c.rocks(4)
    return dict(id="tohjo_falls", name="Tohjo Falls", floor="Under the border", place="tohjo_falls", cave=c, haze=[60, 78, 92, 0.12], light=10,
                doors=[("tohjo_falls_west", 5, 0, [[-1335, 19, 760], [-1334, 19, 760]], [-1334.0, 19.0, 763.4]), ("tohjo_falls_east", 30, 0, [[-1299, 19, 761], [-1298, 19, 761]], [-1298.0, 19.0, 764.4])],
                items=[("moon_stone", 8, 11)], people=[],
                folk=[("tohjo_falls_p0", "HIKER", "hiker", 11, 11, "right", ["This water starts in KANTO and lands in JOHTO.", "Step over the bridge and you've changed country. No stamp needed."])])


def cliff_gate():
    c = Cave(26, 24, 47)
    c.dig([(20.5, 22), (20.5, 14)], 2.0); c.dig([(20.5, 14), (19, 12.5)], 2.2)
    c.dig([(20, 7), (14, 6)], 2.2, level=1); c.dig([(8, 6), (5.5, 9), (5.5, 22)], 2.0, level=2)
    c.steps("^", 0, (19, 10), (20, 10)); c.lv[11][19] = c.lv[11][20] = 0; c.lv[9][19] = c.lv[9][20] = 1
    c.steps("<", 1, (11, 5), (11, 6)); c.lv[5][12] = c.lv[6][12] = 1; c.lv[5][10] = c.lv[6][10] = 2
    c.mouth(20, 0); c.mouth(5, 2); c.rocks(3)
    return dict(id="cliff_edge_gate", name="Cliff Edge Gate", floor="Cianwood to Route 47", place="cliff_edge_gate", cave=c, haze=[84, 76, 66, 0.12], light=11,
                doors=[("cliff_edge_gate_cianwood", 20, 0, [[-2566, 21, 742], [-2566, 21, 743]], [-2563.4, 20.0, 743.0], "e", -90.0), ("cliff_edge_gate_route_47", 5, 2, [[-2586, 30, 779], [-2585, 30, 779]], [-2585.0, 30.0, 781.6])],
                items=[("max_repel", 14, 5)], people=[],
                folk=[("cliff_edge_gate_p0", "GUARD", "officer_johto", 18, 13, "right", ["The cliff path's through here, up the steps.", "ROUTE 47 is all wind and bridges. Hold on to your hat.", "Follow it to the end and you're at the SAFARI ZONE."])])


def cliff_cave():
    c = Cave(32, 26, 48)
    c.dig([(5.5, 24), (5.5, 16), (9, 13)], 2.1); c.dig([(9, 13)], 2.6)
    c.dig([(14, 10), (20, 11), (25.5, 15), (25.5, 24)], 2.0, level=1); c.dig([(20, 5), (15, 5)], 2.2, level=2); c.dig([(15, 5), (15.5, 5)], 2.0, level=2)
    # From the beach up to the path's level, and up again to the way on north.
    c.steps(">", 0, (12, 11), (12, 12)); c.lv[11][11] = c.lv[12][11] = 0; c.lv[11][13] = c.lv[12][13] = 1; c.lv[11][10] = c.lv[12][10] = 0
    c.steps("^", 1, (20, 8), (21, 8)); c.lv[9][20] = c.lv[9][21] = 1; c.lv[7][20] = c.lv[7][21] = 2; c.lv[6][20] = c.lv[6][21] = 2
    c.dig([(15, 5), (13, 7)], 1.6, level=2)
    # (The upper way out comes down the middle, over the rest.)
    for z in range(14, 24):
        for x in (15, 16, 17): c.lv[z][x] = 2
    for z in range(6, 14):
        for x in (15, 16, 17):
            if c.lv[z][x] is None: c.lv[z][x] = 2
    for z in (9, 10, 11, 12, 13):
        for x in (15, 16, 17): c.lv[z][x] = 1; c.kind[z][x] = "."
    c.steps("v", 1, (15, 13), (16, 13), (17, 13))
    c.mouth(5, 0); c.mouth(25, 1); c.mouth(16, 2); c.rocks(4)
    return dict(id="cliff_cave", name="Cliff Cave", floor="Route 47", place="cliff_cave", cave=c, haze=[74, 70, 66, 0.13], light=10,
                doors=[("cliff_cave_beach", 5, 0, [[-2612, 18, 791], [-2611, 18, 791]], [-2611.0, 18.0, 793.6]), ("cliff_cave_path", 25, 1, [[-2612, 30, 782], [-2611, 30, 782]], [-2611.0, 30.0, 784.6]),
                       ("cliff_cave_upper", 16, 2, [[-2612, 34, 774], [-2611, 34, 774]], [-2611.0, 34.0, 776.6])],
                items=[("hyper_potion", 9, 12), ("calcium", 19, 4)],
                people=[("cliff_cave_t0", "BLACK BELT TORBEN", "black_belt_2", 22, 12, "left", "machoke:38,hitmontop:38", 24, ["I train where the wind can't push me over.", "You, on the other hand..."], ["Pushed over!"], ["The steps north come out above the bridges. Mind the gusts."])],
                folk=[])


def mortar():
    c = Cave(50, 30, 42)
    c.dig([(6.5, 28), (6.5, 20), (12, 15), (20, 17), (22.5, 22), (22.5, 28)], 1.9); c.dig([(20, 17), (30, 18), (38, 15), (43.5, 20), (43.5, 28)], 2.0)
    c.dig([(12, 8)], 3.4); c.dig([(12, 8), (12, 14)], 1.5); c.dig([(37, 8)], 3.6); c.dig([(37, 8), (38, 14)], 1.5)
    c.dig([(25, 11), (27, 7)], 1.9, level=1); c.dig([(33, 23), (33, 28)], 1.8, level=2)
    c.steps("^", 0, (24, 14), (25, 14)); c.lv[15][24] = c.lv[15][25] = 0; c.lv[13][24] = c.lv[13][25] = 1; c.lv[12][24] = c.lv[12][25] = 1
    c.pool(38, 7, 2.6, 2.0); c.pool(11, 7, 2.0, 1.5); c.mouth(6); c.mouth(22); c.mouth(43)
    # The upper mouth's own ledge: up from the hall, along to it.
    c.dig([(29, 22), (33, 24)], 1.5, level=1)
    for z in range(22, 29):
        for x in (32, 33, 34): c.lv[z][x] = 2; c.kind[z][x] = "."
    for z in (21, 22, 23):
        for x in (27, 28, 29, 30): c.lv[z][x] = 1; c.kind[z][x] = "."
    c.steps("v", 0, (28, 20), (29, 20)); c.lv[19][28] = c.lv[19][29] = 0; c.lv[18][28] = c.lv[18][29] = 0
    c.steps(">", 1, (31, 22), (31, 23)); c.mouth(33, 2); c.rocks(8)
    return dict(id="mount_mortar_1f_inside", name="Mt. Mortar", floor="Route 42", place="mount_mortar_1f_inside", cave=c, haze=[74, 66, 58, 0.14], light=9,
                doors=[("mt_mortar_west", 6, 0, [[-1940, 21, 395], [-1939, 21, 395]], [-1939.0, 21.0, 398.4]), ("mt_mortar_middle", 22, 0, [[-1889, 21, 405], [-1888, 21, 405]], [-1888.0, 21.0, 408.4]),
                       ("mt_mortar_upper", 33, 2, [[-1889, 29, 387], [-1888, 29, 387]], [-1888.0, 29.0, 390.4]), ("mt_mortar_east", 43, 0, [[-1836, 22, 393], [-1835, 22, 393]], [-1835.0, 22.0, 396.4])],
                items=[("hyper_potion", 12, 10), ("iron", 38, 10), ("rare_candy", 26, 7)],
                people=[("mount_mortar_1f_inside_t0", "HIKER GUNNAR", "hiker_3", 14, 15, "right", "graveler:26,machoke:27", 32, ["This mountain has more doors than my house!"], ["And you've shown me one of them."], ["Straight on for MAHOGANY, left for ECRUTEAK. Or was it..."]),
                        ("mount_mortar_1f_inside_t1", "SUPER NERD PIP", "super_nerd_2", 34, 17, "left", "magneton:26,porygon:25", 32, ["My compass spins in here. MAGNETON loves it.", "Do you know north? No? Then battle!"], ["That's south, then. Definitely south."], ["If you find north, tell me."])],
                folk=[])


def whirl():
    c = Cave(46, 30, 41)
    c.dig([(6.5, 28), (6.5, 20), (12, 14), (20, 12), (30, 12), (36, 15), (40.5, 20), (40.5, 28)], 2.0); c.dig([(17.5, 28), (17.5, 20), (17, 13)], 1.9); c.dig([(29.5, 28), (29.5, 21), (30, 13)], 1.9)
    c.dig([(23, 8)], 5.0); c.dig([(23, 8), (23, 13)], 2.2)
    c.pool(23, 7.4, 3.8, 3.0); c.pool(9, 16, 2.0, 1.2); c.pool(38.6, 17.4, 1.6, 1.4)
    c.put("=", (23, 10), (23, 9), (23, 8), (23, 7)); c.put(".", (22, 6), (23, 6), (24, 6), (22, 5), (23, 5), (24, 5))
    c.mouth(6); c.mouth(17); c.mouth(29); c.mouth(40); c.rocks(6)
    return dict(id="whirl_island_cave", name="Whirl Islands", floor="Under the sea", place="whirl_island_cave", cave=c, haze=[52, 74, 104, 0.15], light=8,
                doors=[("whirl_islands_nw", 6, 0, [[-2469, 18, 737], [-2468, 18, 737]], [-2468.0, 18.0, 740.0]), ("whirl_islands_sw", 17, 0, [[-2452, 18, 788], [-2451, 18, 788]], [-2451.0, 18.0, 791.0]),
                       ("whirl_islands_ne", 29, 0, [[-2391, 18, 729], [-2390, 18, 729]], [-2390.0, 18.0, 732.0]), ("whirl_islands_se", 40, 0, [[-2376, 18, 790], [-2375, 18, 790]], [-2375.0, 18.0, 793.0])],
                items=[("pearl", 10, 14), ("max_revive", 35, 14), ("big_pearl", 24, 5)], people=[], folk=[])


def den():
    c = Cave(30, 28, 45)
    c.dig([(15.5, 26), (15.5, 20)], 1.9); c.dig([(15, 11)], 8.6); c.pool(15, 10.8, 7.2, 6.4)
    c.put("=", (15, 17), (15, 16), (15, 15), (15, 14), (15, 13))
    for z in range(8, 13):
        for x in range(13, 18): c.lv[z][x] = 0; c.kind[z][x] = "."
    for z in (8, 9):
        for x in (14, 15, 16): c.lv[z][x] = 1
    c.steps("^", 0, (14, 10), (15, 10), (16, 10))
    c.mouth(15); c.rocks(4)
    return dict(id="dragons_den_b1f", name="Dragon's Den", floor="Blackthorn City", place="dragons_den_b1f", cave=c, haze=[58, 66, 96, 0.13], light=9,
                doors=[("dragons_den", 15, 0, [[-1468, 32, 305], [-1467, 32, 305]], [-1467.0, 32.0, 308.2])],
                items=[("dragon_fang", 7, 12)], people=[],
                folk=[("dragons_den_elder", "ELDER", "sage", 15, 8, "down", ["This water has never seen the sun.", "Sit with it a while. It knows how old you are."])])


def well():
    c = Cave(26, 22, 33)
    c.dig([(13.5, 20), (13.5, 14), (18, 10), (12, 6), (6, 8)], 2.0); c.dig([(6, 8)], 2.8); c.dig([(19, 11)], 3.0)
    c.pool(20, 11, 2.2, 1.8); c.pool(5.6, 7.4, 1.8, 1.4); c.mouth(13); c.rocks(4)
    return dict(id="slowpoke_well_b1f", name="Slowpoke Well", floor="B1F", place="slowpoke_well_b1f", cave=c, haze=[66, 74, 76, 0.14], light=9,
                doors=[("slowpoke_well", 13, 0, [[-1958, 16, 856], [-1957, 16, 856], [-1956, 16, 856]], [-1956.5, 16.0, 858.6])],
                items=[("super_potion", 6, 10)], people=[], folk=[])


CAVES = [union, tohjo, cliff_gate, cliff_cave, mortar, whirl, den, well]
YAW = {"down": 0.0, "left": 90.0, "up": 180.0, "right": -90.0}


def main():
    rooms, doors, viewer, items, trainers, folk = {}, {}, {}, [], [], []
    for n, make in enumerate(CAVES):
        k = make(); c, rid = k["cave"], k["id"]
        for x in range(c.w):  # (the bottom row: rock but for the mats)
            if c.kind[c.d - 2][x] != "M": c.lv[c.d - 2][x] = None
        W, H, L, names = c.blocks()
        # (Cut away on the camera's side, as every cave is; but never what you walk on: a raised way isn't a wall.)
        whole = names; names, _ = cavecut.cut(names, W, H, L)
        for z in range(L):
            for x in range(W):
                if c.lv[z // 2][x // 2] is not None:
                    for y in range(H): names[(y * L + z) * W + x] = whole[(y * L + z) * W + x]
        size = caves48.write_bin(os.path.join(RES, rid + ".bin"), W, H, L, names)
        ox = 28416 + 256 * n; warps = []; first = None
        for d in k["doors"]:
            key, x, lv, blocks, out = d[:5]; face = d[5] if len(d) > 5 else "s"; yaw = d[6] if len(d) > 6 else 0.0
            zmat = (c.d - 2) * 2
            warps.append({"kind": "mat", "x0": x * 2.0, "x1": x * 2.0 + 2, "z": zmat + 0.55, "door": key, "to": None})
            into = {"x": x * 2 + 1.0, "z": zmat - 1.4, "yaw": 180.0, **({"y": lv * UP} if lv else {})}
            doors[key] = {"room": rid, "door": blocks, "out": out, "in": into, **({"face": face, "yaw": yaw} if face != "s" else {})}
            first = first or into
        rows, lights = {}, []
        for z in range(c.d):
            for x in range(c.w):
                if c.lv[z][x] is not None and c.kind[z][x] == ".": rows.setdefault(z, []).append(x)
        grass = []
        for z, xs in rows.items():
            a = xs[0]; b = a
            for x in xs[1:] + [None]:
                if x is not None and x == b + 1: b = x; continue
                grass.append([a * 2, z * 2, b * 2 + 2, z * 2 + 2]); a = b = x
        for z in range(1, c.d, 2):
            for x in range(1, c.w, 2):
                for dx, dz in ((0, 0), (1, 0), (0, 1), (-1, 0), (0, -1)):
                    if 0 <= z + dz < c.d and 0 <= x + dx < c.w and c.lv[z + dz][x + dx] is not None and c.kind[z + dz][x + dx] in ".=M":
                        lights.append([(x + dx) * 2, (z + dz) * 2, k["light"], c.lv[z + dz][x + dx] * UP]); break
        balls = []
        for i, (item, x, z) in enumerate(k["items"]):
            assert c.lv[z][x] is not None and c.kind[z][x] in ".=", (rid, item, x, z, c.kind[z][x], c.lv[z][x])
            key = "%s_i90_%d" % (rid, i); X, Z, Y = c.stand(x, z); balls.append({"key": key, "x": X - 0.5, "z": Z - 0.5, "y": Y}); items.append((key, rid, item, x, z))
        people = []
        for key, name, skin, x, z, face, team, money, before, defeat, after in k["people"]:
            assert c.lv[z][x] is not None and c.kind[z][x] == ".", (rid, key, c.kind[z][x], c.lv[z][x])
            X, Z, Y = c.stand(x, z); people.append({"key": key, "name": name, "skin": skin, "x": X - 0.5, "z": Z - 0.5, "yaw": YAW[face], "lines": [], "role": "trainer", "y": Y, "facing": face})
            trainers.append("\t".join([key, rid, name, skin, face, "4", str(money), team, "-", " | ".join(before), " | ".join(defeat), " | ".join(after), "-1", "-1"]))
        for key, name, skin, x, z, face, lines in k["folk"]:
            assert c.lv[z][x] is not None, (rid, key)
            X, Z, Y = c.stand(x, z); people.append({"key": key, "name": name, "skin": skin, "x": X - 0.5, "z": Z - 0.5, "yaw": YAW[face], "lines": lines, "y": Y, "facing": face})
        rooms[rid] = {"origin": [ox, 64, 0], "W": W, "D": L, "H": H - F0, "name": k["name"], "floor": k["floor"], "place": k["place"], "schem": rid + ".bin", "base": -F0, "dark": True, "haze": k["haze"],
                      "tile": [2.0, 2.0], "spawn": first, "entry": first, "cam": {"x": W / 2, "z": L / 2, "dist": 30}, "cells": [], "warps": warps, "people": people, "acts": [], "grass": grass, "items": balls,
                      "mons": [], "lights": lights, "pools": [], "panes": [], "clocks": [], "stand_in": True}
        print("%-24s %3dx%-3d bin %5d  doors %d items %d people %d lamps %d" % (rid, W, L, size, len(k["doors"]), len(balls), len(people), len(lights)))
        if "-v" in sys.argv: print("\n".join("".join("#" if c.lv[z][x] is None else c.kind[z][x] if c.kind[z][x] != "." else str(c.lv[z][x]) for x in range(c.w)) for z in range(c.d)))
        cells = []
        for z in range(L):
            row = []
            for x in range(W):
                lv, ch = c.lv[z // 2][x // 2], c.kind[z // 2][x // 2]
                if lv is None: row.append("w" + chr(48 + 8 + 8)); continue
                row.append(("q" if ch == "~" else "S" if ch == "M" else "^" if ch in "<>^v" else "G" if ch == "o" else "f") + chr(48 + 8 + int(lv * UP * 2)))
            cells.append("".join(row))
        viewer[rid] = {"W": W, "D": L, "rows": cells, "people": people, "items": balls, "mons": [], "spawn": first, "warps": warps, "acts": [], "name": k["name"], "floor": k["floor"], "cave": "tunnel"}
    json.dump({"rooms": rooms, "doors": doors}, open(os.path.join(RES, "tunnels.json"), "w"), indent=1, ensure_ascii=False)
    def rows_in(path, mark, new):
        s = open(path, encoding="utf-8").read().split("\n"); s = [l for l in s if mark not in l.split("\t")[0]]
        while s and not s[-1]: s.pop()
        open(path, "w", encoding="utf-8").write("\n".join(s + new) + "\n")
    rows_in(os.path.join(DATA, "field_items.tsv"), "_i90_", ["\t".join(map(str, i)) for i in items])
    keys = {t.split("\t")[0] for t in trainers}; path = os.path.join(DATA, "trainers.tsv"); s = [l for l in open(path, encoding="utf-8").read().rstrip("\n").split("\n") if l.split("\t")[0] not in keys]
    open(path, "w", encoding="utf-8").write("\n".join(s + trainers) + "\n")
    open(os.path.join(HERE, "interior", "tunnels90_data.js"), "w").write("// The ways through the caves John hasn't built yet (tools/tunnels90.py): as caves78_data.js.\nconst CAVES90 = " + json.dumps(viewer, separators=(",", ":"), ensure_ascii=False) + ";\n")


if __name__ == "__main__":
    main()
