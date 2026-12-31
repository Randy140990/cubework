#!/usr/bin/env python3
"""(0.90) Puts JOHTO's people outside (tools/johto_people90.py) where they'd stand on John's map: the trainers beside the
way you walk, looking across it; the townsfolk about their towns, by the door their words are about where there is one.

The way you walk is worked out on his map (save Footage_7): the shortest walk between the doors and gates at each end of
each route, keeping to his paths where it can. Needs the map read into /tmp/map and the walkers in /home/claude/chk
(notes/0.90.0.md); what it finds is kept in tools/johto_outside90.json, which is what the rows are written from.

    python3 -I tools/johto_outside90.py find     (works the spots out again)
    python3 tools/johto_outside90.py             (writes the rows)
"""
import heapq, json, math, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import johto_people90 as J
DATA = os.path.join(HERE, '..', 'src', 'main', 'resources', 'retromon', 'data')
SPOTS = os.path.join(HERE, 'johto_outside90.json')

# The walks: between doors (where each lets you out) or spots.
WALKS = [('elms_lab', 'cherrygrove_city_center'), ('cherrygrove_city_center', 'route30_berry_house'), ('route30_berry_house', 'jgate_r31_e'), ('jgate_r31_w', 'violet_city_center'), ('violet_city_center', 'sprout_tower'),
         ('violet_city_center', 'violet_gym'), ('violet_gym', 'jgate_r32_e'), ('violet_city_center', 'route_32_center'), ('route_32_center', 'union_cave_route_32'), ('union_cave_route_33', 'azalea_town_center'),
         ('azalea_town_center', 'ilex_azalea'), ('ilex_route_34', 'route34_day_care'), ('route34_day_care', 'goldenrod_city_center'), ('goldenrod_city_center', 'jgate_r35_s'), ('jgate_r35_n', 'np_gate_r35_s'),
         ('np_gate_r35_n', 'np_gate_r36_w'), ('np_gate_r36_e', 'jgate_r36_w'), ('np_gate_r36_e', 'ecruteak_city_center'), ('ecruteak_city_center', 'jgate_r38_e'), ('jgate_r38_w', 'route39_barn'),
         ('route39_barn', 'olivine_city_center'), ('olivine_city_center', 'olivine_lighthouse_1f'), ('ecruteak_city_center', 'jgate_r42_w'), ('jgate_r42_e', 'mt_mortar_west'), ('mt_mortar_east', 'mahogany_town_center'),
         ('mahogany_town_center', 'jgate_r43s_s'), ('jgate_r43s_n', 'jgate_r43n_s'), ('jgate_r43n_n', 'lake_magikarp_house'), ('lake_magikarp_house', 'lake_hidden_power_house'), ('mahogany_town_center', 'ice_path_route_44'),
         ('ice_path_blackthorn', 'blackthorn_city_center'), ('blackthorn_city_center', 'dark_cave_route_45'), ('dark_cave_route_45', 'jgate_r29_n'), ('route26', (-1248, 764)), ((-1270, 764), 'tohjo_falls_east'), ('route28', 'silver_cave_outside_center'),
         ('cianwood_city_center', 'cianwood_north_house'), ('cliff_cave_path', 'johto_safari_gate'), ('dark_cave_route_46', 'jgate_r29_n')]
# Whose words are about somewhere: the door they stand by.
BY = {('new_bark_town', 'mum'): 'elms_lab', ('new_bark_town', 'little_boy'): 'nb_home', ('new_bark_town', 'fisherman_old'): 'new_bark_neighbors_house', ('cherrygrove_city', 'teen_girl'): 'cherrygrove_city_center',
      ('cherrygrove_city', 'shopkeeper_f'): 'cherrygrove_city_mart', ('violet_city', 'sage'): 'sprout_tower', ('violet_city', 'student_m'): 'violet_gym', ('violet_city', 'little_girl'): 'violet_kyles_house',
      ('azalea_town', 'nan'): 'charcoal_kiln', ('azalea_town', 'middle_aged_man'): 'kurts_house', ('azalea_town', 'boy'): 'azalea_town_mart', ('goldenrod_city', 'reporter'): 'radio_tower_1f',
      ('goldenrod_city', 'delivery'): 'radio_tower_1f', ('goldenrod_city', 'lady'): 'goldenrod_dept_store_1f', ('goldenrod_city', 'skater'): 'goldenrod_magnet_train', ('goldenrod_city', 'musician'): 'goldenrod_game_corner',
      ('goldenrod_city', 'businessman'): 'goldenrod_city_center', ('ecruteak_city', 'kimono_girl'): 'dance_theater', ('ecruteak_city', 'old_man'): 'burned_tower_1f', ('ecruteak_city', 'medium'): 'ecruteak_gym',
      ('ecruteak_city', 'sightseer'): 'ecruteak_city_center', ('olivine_city', 'sailor_f'): 'olivine_lighthouse_1f', ('olivine_city', 'cook'): 'olivine_cafe', ('olivine_city', 'twins'): (-2264, 592),
      ('olivine_city', 'gentleman'): (-2290, 594), ('cianwood_city', 'fisher_3'): (-2507, 768), ('cianwood_city', 'tuber_m'): 'cianwood_gym', ('cianwood_city', 'granny'): 'cianwood_pharmacy',
      ('mahogany_town', 'farmer_f'): 'mahogany_mart_1f', ('mahogany_town', 'gramps'): 'mahogany_town_center', ('mahogany_town', 'skier'): 'mahogany_gym', ('lake_of_rage', 'tourist'): 'lake_magikarp_house',
      ('blackthorn_city', 'gentleman'): 'blackthorn_gym_1f', ('blackthorn_city', 'girl'): 'blackthorn_dragon_house', ('blackthorn_city', 'hiker_f'): 'blackthorn_city_center', ('blackthorn_city', 'young_dad'): 'ice_path_blackthorn',
      ('johto_safari_gate', 'safari_zone_worker'): 'johto_safari_gate', ('national_park', 'photographer'): 'np_gate_r36_w', ('national_park', 'grandad'): (-2126, 486), ('national_park', 'young_mum'): 'np_gate_r35_n'}
SEA = {'SWIMMER ODETTE': (-2366, 646, 270), 'SWIMMER KIT': (-2384, 676, 180), 'SWIMMER SKYE': (-2440, 706, 270), 'SWIMMER LACHLAN': (-2492, 716, 270)}


def key(place, name): return 'jt_%s_%s' % (place, ''.join(c for c in name.split()[-1].lower() if c.isalnum()))


def find():
    sys.path.insert(0, '/home/claude/chk')
    from loc import G, under, floor
    doors = {}
    base = os.path.join(HERE, '..', 'src', 'main', 'resources', 'retromon', 'interiors')
    for f in ('rooms', 'tunnels', 'dark_cave', 'ice_path', 'ilex_forest', 'mt_silver', 'ruins_of_alph'):
        doors.update(json.load(open(os.path.join(base, f + '.json'))).get('doors', {}))
    pins = []
    for l in open(os.path.join(DATA, 'map_pins.tsv'), encoding='utf-8'):
        r = l.rstrip('\n').split('\t')
        if len(r) > 5 and not l.startswith('#'): pins.append((r[1], float(r[2]), float(r[3]), 0.8 if r[4] == 'town' else 1.35 if r[4] == 'spot' else 1.0))

    def place(x, z): return min(pins, key=lambda p: math.hypot(p[1] - x, p[2] - z) * p[3])[0]

    def at(d):
        x, _, z = (d[0], 0, d[1]) if isinstance(d, tuple) else doors[d]['out']
        c = [(abs(cx - x) + abs(cz - z), (cx, cz)) for cx in range(int(x) - 5, int(x) + 6) for cz in range(int(z) - 5, int(z) + 6) if (cx, cz) in G]
        return min(c)[1] if c else None

    PATH = ('dirt_path', 'gravel', 'coarse_dirt', 'packed_mud', 'mud_brick', 'planks', 'brick', 'sand', 'powder')

    def cost(c):
        u = under(*c) or ''
        n = sum((c[0] + dx, c[1] + dz) in G for dx in (-1, 0, 1) for dz in (-1, 0, 1))
        return (1.0 if any(p in u for p in PATH) else 2.2) + (9 - n) * 0.35

    memo = {}
    def go(a, b):
        # (Every height there's floor at counts: a bridge and the path beneath it are two different places.)
        a3 = (a[0], a[1], floor(*a))
        D = {a3: 0.0}; came = {}; H = [(0.0, a3)]; end = None
        while H:
            d, c = heapq.heappop(H)
            if (c[0], c[1]) == b: end = c; break
            if d > D.get(c, 1e9): continue
            for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                n2 = (c[0] + dx, c[1] + dz)
                for y in G.get(n2, ()):
                    dy = y - c[2]
                    if dy > 1.3 or dy < -6: continue
                    if n2 not in memo: memo[n2] = cost(n2)
                    n = (n2[0], n2[1], y); q = d + memo[n2] + (2 if dy < -1.3 else 0)
                    if q < D.get(n, 1e9): D[n] = q; came[n] = c; heapq.heappush(H, (q, n))
        if end is None: return None
        p = [end]
        while p[-1] != a3: p.append(came[p[-1]])
        return [(q[0], q[1]) for q in p[::-1]]

    way = {}; order = []; onway = set()
    for a, b in WALKS:
        s, e = at(a), at(b)
        p = go(s, e) if s and e else None
        if not p: print('no walk', a, b, s, e); continue
        for i, c in enumerate(p):
            onway.add(c); pl = place(*c)
            way.setdefault(pl, []).append((c, (p[min(len(p) - 1, i + 3)][0] - p[max(0, i - 3)][0], p[min(len(p) - 1, i + 3)][1] - p[max(0, i - 3)][1])))
    outs = [(v['out'][0], v['out'][2]) for v in doors.values()]
    used = []
    def free(x, z, gap, door=5): return all(math.hypot(x - a, z - b) >= gap for a, b in used) and all(math.hypot(x - a, z - b) >= door for a, b in outs)
    def roomy(c, y): return sum((c[0] + dx, c[1] + dz) in G and abs(floor(c[0] + dx, c[1] + dz) - y) < 0.6 for dx in (-1, 0, 1) for dz in (-1, 0, 1)) >= 8
    out = {}
    byplace = {}
    for t in J.T: byplace.setdefault(t[0], []).append(t)
    for pl, ts in byplace.items():
        W = way.get(pl, [])
        ts = [t for t in ts if t[1] not in SEA]
        if not W or pl == 'ilex_forest': continue
        n = len(ts)
        for k, t in enumerate(ts):
            want = (k + 0.5) / n * len(W); best = None
            for j in sorted(range(len(W)), key=lambda j: abs(j - want)):
                if abs(j - want) > len(W) / (2.0 * n) + 6 and best: break
                (x, z), (dx, dz) = W[j]
                y = floor(x, z)
                ax = [(0, 1), (0, -1)] if abs(dx) >= abs(dz) else [(1, 0), (-1, 0)]
                for (sx, sz) in ax:
                    for off in (3, 2, 4, 5):
                        c = (x + sx * off, z + sz * off)
                        if c not in G or c in onway or not roomy(c, floor(*c)): continue
                        line = [(x + sx * i, z + sz * i) for i in range(off + 1)]
                        if any(q not in G or abs(floor(*q) - floor(*c)) > 0.6 for q in line): continue
                        if min(abs(c[0] - w[0]) + abs(c[1] - w[1]) for w in onway if abs(w[0] - c[0]) < 6 and abs(w[1] - c[1]) < 6) < 2: continue
                        if not free(c[0], c[1], 9): continue
                        score = abs(j - want) + (0 if off == 3 else 3)
                        if best is None or score < best[0]: best = (score, c, (-sx, -sz))
            if not best: print('no spot', t[1], pl, len(W)); continue
            _, c, (fx, fz) = best
            yaw = 0 if fz > 0 else 180 if fz < 0 else 270 if fx > 0 else 90
            out[key(pl, t[1])] = [c[0] + .5, round(floor(*c), 4), c[1] + .5, yaw]; used.append(c)
    for name, (x, z, yaw) in SEA.items():
        pl = [t[0] for t in J.T if t[1] == name][0]
        out[key(pl, name)] = [x + .5, None, z + .5, yaw]
    count = {}
    for t in J.P:
        pl = t[0]; count[pl] = count.get(pl, 0) + 1; kk = 'jt_%s_p%d' % (pl, count[pl] - 1)
        b = BY.get((pl, t[1]))
        if b is None:
            a = [p for p in pins if p[0] == pl][0]; cx, cz, lo, hi = a[1], a[2], 0, 34
        elif isinstance(b, tuple): cx, cz, lo, hi = b[0], b[1], 0, 8
        else: cx, cz, lo, hi = doors[b]['out'][0], doors[b]['out'][2], 4, 11
        best = None
        for x in range(int(cx) - hi, int(cx) + hi + 1):
            for z in range(int(cz) - hi, int(cz) + hi + 1):
                c = (x, z)
                if c not in G or not roomy(c, floor(*c)) or not free(x, z, 7, 4): continue
                d = math.hypot(x - cx, z - cz)
                if d < lo or d > hi: continue
                # (Never in anyone's way at the door.)
                if isinstance(b, str) and abs(x + .5 - cx) < 3 and abs(z + .5 - cz) < 13: continue
                near = min([abs(x - w[0]) + abs(z - w[1]) for w in onway if abs(w[0] - x) < 9 and abs(w[1] - z) < 9] or [9])
                if near < 2: continue
                # (In sight of the way, but not on it; and with nothing tall just south of them, between them and the camera.)
                s = d * (0.5 if b else 0.15) + near * 0.8 + (0 if (x, z + 1) in G and (x, z + 2) in G else 4)
                if best is None or s < best[0]: best = (s, c)
        if not best: print('no spot', kk, pl); continue
        c = best[1]; used.append(c); out[kk] = [c[0] + .5, round(floor(*c), 4), c[1] + .5, 0]
    # The beasts: in the open, a way off the path but in sight of it, looking at it.
    for sp, pls in BEASTS.items():
        for pl in pls:
            best = None
            for (x, z), _ in way.get(pl, [])[::3]:
                for dx in range(-14, 15):
                    for dz in range(-14, 15):
                        c = (x + dx, z + dz); d = math.hypot(dx, dz)
                        if d < 6 or d > 14 or c not in G or c in onway: continue
                        y = floor(*c)
                        if sum((c[0] + i, c[1] + j) in G and abs(floor(c[0] + i, c[1] + j) - y) < 0.6 for i in range(-2, 3) for j in range(-2, 3)) < 25: continue
                        if not free(c[0], c[1], 12, 12): continue
                        near = min([math.hypot(c[0] - w[0], c[1] - w[1]) for w in onway if abs(w[0] - c[0]) < 15 and abs(w[1] - c[1]) < 15] or [15])
                        if near < 5: continue
                        s = abs(near - 8) + ((c[0] * 7 + c[1] * 13) % 10) * 0.05
                        if best is None or s < best[0]: best = (s, c, (x, z))
            if not best: print('no spot', sp, pl); continue
            _, c, w = best; used.append(c)
            out['beast_%s_%s' % (sp, pl)] = [c[0] + .5, round(floor(*c), 4), c[1] + .5, round(math.degrees(math.atan2(-(w[0] - c[0]), w[1] - c[1])) % 360)]
    json.dump(out, open(SPOTS, 'w'), indent=0)
    print(len(out), 'spots of', len(J.T) + len(J.P))


def write():
    S = json.load(open(SPOTS))
    tr, pe, pl = [], [], []
    def fy(y): return 'NaN' if y is None else '%.2f' % y
    for t in J.T:
        place, name, skin, sight, money, team, b, d, a = t; k = key(place, name)
        tr.append('\t'.join((k, place, name, skin, 'down', str(sight), str(money), team, '-', b, d, a, '-1', '-1')))
        if k in S: x, y, z, yaw = S[k]; pl.append('\t'.join((k, 'trainer', place, '-', '%.2f' % x, fy(y), '%.2f' % z, str(yaw), 'placed')))
        elif place == 'ilex_forest': pl.append('\t'.join((k, 'trainer', place, 'ilex_forest') + ILEX))
        else: print('nowhere', k)
    for k, place, name, skin, money, team, b, d, a in J.FERRY: tr.append('\t'.join((k, place, name, skin, 'down', '0', str(money), team, '-', b, d, a, '-1', '-1')))
    n = {}
    for place, skin, move, say, after in J.P:
        n[place] = n.get(place, 0) + 1; k = 'jt_%s_p%d' % (place, n[place] - 1)
        pe.append('\t'.join((k, place, skin, 'any_dir' if move == 'walk' else 'down', move, say, '-1', '-1')))
        # (Its facing column: the mark it waits for, Tale.now.)
        if after: pe.append('\t'.join((k + '_after', place, skin, AFTER.get((place, skin), 'hush'), 'stay', after, '-1', '-1')))
        if k in S: x, y, z, yaw = S[k]; pl.append('\t'.join((k, 'person', place, '-', '%.2f' % x, fy(y), '%.2f' % z, str(yaw), 'placed')))
        else: print('nowhere', k)
    for k, place, say in J.SAILORS:
        pe.append('\t'.join((k, place, 'sailor', 'down', 'stay', say, '-1', '-1')))
        x, y, z, yaw = {'ferry_olivine': (-2275.5, 19.0, 617.5, 90), 'ferry_cinnabar': (-759.5, 19.0, 918.5, 90), 'ferry_cianwood': (-2501.5, 19.0, 764.5, 90)}[k]
        pl.append('\t'.join((k, 'person', place, '-', '%.2f' % x, 'NaN', '%.2f' % z, str(yaw), 'placed')))
    for k, room, skin, sight, team, b, d, a, x, z, yaw, when in J.R:
        tr.append('\t'.join((k, room, 'CORVANE RINGER', skin, 'down', str(sight), '40', team, '-', b, d, a, '-1', '-1')))
        pl.append('\t'.join((k, 'trainer', room, room, '%.2f' % x, 'NaN', '%.2f' % z, str(yaw), 'placed', when)))
    with open(os.path.join(DATA, 'johto_beasts.tsv'), 'w', encoding='utf-8') as f:
        f.write('# RAIKOU, ENTEI and SUICUNE, out in JOHTO once they have woken: a place a day, in turn (tools/johto_outside90.py)\n# species\tplace\tx\ty\tz\tyaw\n')
        for sp, pls in BEASTS.items():
            for q in pls:
                k = 'beast_%s_%s' % (sp, q)
                if k in S: f.write('\t'.join((sp, q, '%.2f' % S[k][0], '%.2f' % S[k][1], '%.2f' % S[k][2], str(S[k][3]))) + '\n')
    def own(path, mine, isMine):
        p = os.path.join(DATA, path)
        L = [l for l in open(p, encoding='utf-8').read().rstrip('\n').split('\n') if not isMine(l.split('\t')[0])]
        open(p, 'w', encoding='utf-8').write('\n'.join(L + mine) + '\n')
    ferry = {f[0] for f in J.FERRY} | {s[0] for s in J.SAILORS}
    mine = lambda k: k.startswith('jt_') or k in ferry or k.startswith('ringer_d') or k.startswith('ringer_t')
    own('trainers.tsv', tr, mine); own('people.tsv', pe, mine); own('placed.tsv', pl, mine)
    print(len(tr), 'trainers,', len(pe), 'people,', len(pl), 'placed')


# The three beasts, once they've woken: a place a day, in turn (Tale.beasts).
BEASTS = {'raikou': ('route_38', 'route_42', 'route_31', 'route_45', 'route_36'), 'entei': ('route_37', 'route_44', 'route_34', 'route_46', 'route_30'),
          'suicune': ('route_43', 'lake_of_rage', 'route_32', 'route_39', 'route_29')}
AFTER = {('ecruteak_city', 'old_man'): 'ash', ('mahogany_town', 'farmer_f'): 'depot', ('lake_of_rage', 'tourist'): 'lake'}
ILEX = ('44.50', 'NaN', '100.50', '90', 'placed')
if __name__ == '__main__':
    find() if sys.argv[1:] == ['find'] else write()
