#!/usr/bin/env python3
"""(0.90) Joins up the wings of our birds whose hands (wing_tip) began short of where the middle of the wing ends: folded they
hid it, but opened out for a battle the far part of the wing hung in the air by itself, worst on the two biggest. Moves the
hand in along the wing till it overlaps the middle a little; its joint stays where it was. Run after tools/mons*.py and
before tools/monrest.py. Running it again changes nothing.   monwings90.py [mons folder]"""
import json, os, sys
D = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), 'src/main/resources/assets/retromon/mons')
done = []
for s in sorted(os.listdir(D)):
    p = os.path.join(D, s, 'model.geo.json')
    if not os.path.exists(p): continue
    j = json.load(open(p)); g = j['minecraft:geometry'][0]; B = {b['name']: b for b in g['bones']}
    moved = 0
    for side in ('right', 'left'):
        m, t = B.get('wing_mid_' + side), B.get('wing_tip_' + side)
        if not m or not t or not m.get('cubes') or not t.get('cubes'): continue
        mc, tc = m['cubes'][0], t['cubes'][0]
        # (Only the ones whose wings fold back along the body: the hand's length runs front to back.)
        if tc['size'][2] < 3 and mc['size'][2] < 3 and tc['size'][2] <= tc['size'][1] and mc['size'][2] <= mc['size'][1] and s not in ('peepling', 'togepi'): continue
        gap = tc['origin'][2] - (mc['origin'][2] + mc['size'][2])
        by = gap + max(0.2, 0.08 * tc['size'][2])
        if gap <= -0.05: continue
        for c in t['cubes']:
            c['origin'][2] = round(c['origin'][2] - by, 3)
            if 'pivot' in c: c['pivot'][2] = round(c['pivot'][2] - by, 3)
        moved = by
    if moved:
        json.dump(j, open(p, 'w'), indent=1)
        done.append('%s %.1f' % (s, moved))
print(len(done), 'joined up:', ', '.join(done))
