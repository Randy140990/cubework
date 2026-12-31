#!/usr/bin/env python3
"""
(0.90) The ways through the caves John hasn't built yet (tools/tunnels90.py; the interiors, x 28416 on, 256 apart), in the
DARK CAVE's own looks: slate floors with darker patches, brown-grey rock in ledges, cut stone steps, sandstone mats.

Called from tools/arealooks.py after the 0.88 rows.
"""
import json, os

MAT = "block/smooth_sandstone=cave_mat@2,block/smooth_sandstone_top=cave_mat@2,block/sandstone_top=cave_mat@2"
DC = ("block/cyan_terracotta=ms_floor@4,block/tuff=ms_ground@4,block/polished_deepslate=ms_patch@2,block/dripstone_block=rt_rock_top|rt_rock@2,"
      "block/brown_mushroom_block=rt_rock_top@2,block/mushroom_stem=rt_rock_top@2,block/mushroom_block_inside=rt_rock_top@2,"
      "block/cobblestone=rt_rock@2,block/mud_bricks=ms_step,block/mud_brick_stairs=ms_step," + MAT)


def round90(room):
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources", "retromon", "interiors", "tunnels.json")
    for rid, r in json.load(open(path, encoding="utf-8"))["rooms"].items():
        ox = r["origin"][0]
        room("swap", "cyan_terracotta,tuff,polished_deepslate,dripstone_block,brown_mushroom_block,mushroom_stem,cobblestone,mud_bricks,mud_brick_stairs,smooth_sandstone",
             (ox - 1, -1, ox + r["W"], r["D"], r["name"]), DC)
