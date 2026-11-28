#!/usr/bin/env python3
"""
(0.79) John's 28 Nov 16:31 round: the MAGNET TRAIN's ride (tools/trainride.py; magnet_train_ride, x 21248 on, in its
own level, retromon:ride, which has the rooms' looks) in the city's own looks: "the design needs to be the same. So as
you can see, there's no tracks on that". Its line as GOLDENROD's: the track (two steel rails down the middle of the five
rows of its bed), the deck and its parapets clean white quartz, the piers' columns GOLDENROD's, their feet its cream.

And the DARK CAVE's rocks ("Dark Cave looks like it's blocked by stuff"): its boulder rocks (warped wart in the trace)
the cliffs' own brown-grey rock, not left in Minecraft's teal; the ROCK SMASH rock across the way on from ROUTE 31 a
cracked boulder, as Rock Tunnel's.

Called from tools/arealooks.py after the 0.78 rows.
"""

RIDE = (21247, -1, 21568, 105, "the MAGNET TRAIN's ride")
OY = 64
# The line's north edge in the ride (John's z 683), and its bed's top (John's y 27, seven up from his ground at 20).
LINE_Z, BED_Y = 44, OY + 7
QUARTZ = ("block/quartz_block_side=quartz_clean,block/quartz_block_top=quartz_clean,block/quartz_block_bottom=quartz_clean,block/quartz_bricks=quartz_clean,"
          "block/chiseled_quartz_block=quartz_clean,block/chiseled_quartz_block_top=quartz_clean")


DARK = [(19456, 138, 140, "Violet side"), (19712, 146, 142, "Blackthorn side")]


def round79(room):
    for ox, w, d, fl in DARK:
        box = (ox - 1, -1, ox + w, d, "Dark Cave, " + fl + ", its rocks")
        room("swap", "warped_wart_block", box, "block/warped_wart_block=rt_rock_top|rt_rock@2")
        room("boulder", "waxed_weathered_copper_grate", box, "prefix:boulder")
    for dz in range(1, 6):
        z = LINE_Z + dz
        room("swap", "gray_concrete", (RIDE[0], z, RIDE[2], z, "the MAGNET TRAIN's ride, its track"), "block/gray_concrete=" + ("track_rail" if dz in (2, 4) else "track_bed"),
             (str(BED_Y), str(BED_Y)))
    room("swap", "quartz_block,quartz_slab,quartz_stairs,smooth_quartz,smooth_quartz_slab,smooth_quartz_stairs", RIDE, QUARTZ)
    room("swap", "quartz_pillar", RIDE, "block/quartz_pillar=gold_pillar,block/quartz_pillar_top=gold_pillar_top")
    room("swap", "yellow_terracotta", RIDE, "block/yellow_terracotta=cel_cream")
