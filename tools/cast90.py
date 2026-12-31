#!/usr/bin/env python3
"""(0.90) The Johto act's own people, from our own story (Kinship, 28 Nov): WREN CORVANE and her father ELIAS, PROF. HAZEL
WYNN, DIRECTOR SERAPHINE CORVANE and her three (VANCE HOLLOWAY, DR. OTHO FENN, MARA LISK), and the RINGERS in their grey
with CORVANE WORKS' mark, a ring with a gap in it. Painted with tools/skins2.py, as everyone is.

    python3 tools/cast90.py
"""
import os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import skins2
from skins2 import person

OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "retromon", "textures", "entity", "npc")
# The cut ring: a ring with its gap at the top right.
skins2.MOTIFS["cutring"] = [".xx..", "x....", "x...x", "x...x", ".xxx."]
skins2.MOTIFS["cutring_s"] = [".x.", "x..", "xxx"]
STEEL, GREY, DARK, RING = "8E96A2", "6C7480", "3A3F4A", "8FE3E0"

CAST = {
    # Your rival: a navy jacket her father gave her, the ring on it in brass; quick, impatient, always half out of the door.
    "wren": dict(tone="medium", fem=True, hair="ponytail", hairc="A83A2A", tiec="F2C12E", eyes="green", brows="stern", freckles=True, top="tee", topc="F4F4F2", coat="jacket", closed=True, coatc="243A6A",
                 coatsleevec="F2C12E", motif="cutring", motifc="F2C12E", bottom="jeans", botc="3A3C44", bag="satchel", bagc="8A4A2A", shoec="D8343C", soles="F4F4F2"),
    # The naturalist from the Isles: a waxed green coat with full pockets, silver hair, boots.
    "prof_wynn": dict(tone="fair", fem=True, hair="bun", hairc="D8D8D4", eyes="hazel", glasses=True, top="jumper", topc="C8A87A", pattern="yoke", patc="7A2A3A", coat="jacket", coatlen=15, coatc="4E6A44",
                      bottom="trousers", botc="5A4A38", scarf="D9A22E", bag="satchel", bagc="7A5030", shoec="3A2A1A"),
    "elias": dict(tone="medium", hair="short", hairc="8A3A2A", eyes="green", beard=True, beardc="8A3A2A", top="shirt", topc="6AB8E8", collarc="F4F4F2", coat="vest", puffer=True, closed=True, coatsleeve=1, coatc="F28A2A",
                  bottom="trousers", botc="4A5F8A", hw="cap", hwc="F2C12E", shoec="5A3A22"),
    # The Director: long white coat, a grey streak, the ring worn as a brooch.
    "seraphine": dict(tone="light", fem=True, hair="long", hairc="4A4E5A", eyes="grey", brows="stern", lips="8A3A4A", top="blouse", topc="2A2E3A", coat="suit", coatlen=16, coatc="E8EAEE", bottom="trousers", botc="2A2E3A",
                      pendant=RING, earrings=RING, shoec="1E1E24"),
    "vance": dict(tone="tan", hair="swept", hairc="1A1A1A", eyes="amber", brows="stern", top="tee", topc="1E1E24", coat="leather", coatc=GREY, bottom="trousers", botc=DARK, gloves="1E1E24", belt=RING, shoec="1E1E24", scarf="7A4AB8"),
    "dr_fenn": dict(tone="pale", hair="bald", hairc="A8A8A8", eyes="grey", glasses=True, lens=True, glassc=RING, smile=False, top="shirt", topc="C8D0D8", collarc="F4F4F2", tie="2A9A92", coat="lab", coatlen=16, coatc="D4D9E0",
                    bottom="trousers", botc="4A4E5A", gloves="2A9A92", shoec="1E1E24"),
    "mara": dict(tone="deep", fem=True, hair="braids", hairc="1A1A1A", eyes="amber", brows="stern", top="tank", topc="3A3C44", coat="vest", coatsleeve=1, coatc="6E7A3A", bottom="combat", botc="4A4A38", gloves="7A5030",
                 belt="7A5030", hw="headband", hwc="D8343C", shoec="3A2A1A"),
}
RINGER = dict(top="tee", topc=DARK, coat="jacket", closed=True, coatc=STEEL, coatsleevec=GREY, motif="cutring", motifc=RING, bottom="trousers", botc=DARK, gloves=DARK, shoec="1E1E24")
CAST.update({
    "ringer": dict(RINGER, tone="light", hair="short", hairc="3A2A20", hw="cap", hwc=GREY),
    "ringer_2": dict(RINGER, tone="brown", hair="buzz", hairc="1A1A1A", hw="capback", hwc=GREY),
    "ringer_3": dict(RINGER, tone="fair", hair="swept", hairc="C89A50", shades=True),
    "ringer_4": dict(RINGER, tone="tan", hair="spiky", hairc="1A1A1A", hat="beanie", hatc=GREY),
    "ringer_f": dict(RINGER, tone="medium", fem=True, hair="ponytail", hairc="1A1A1A", tiec=RING, hw="cap", hwc=GREY),
    "ringer_f_2": dict(RINGER, tone="pale", fem=True, hair="bob", hairc="D87A3A", hw="cap", hwc=GREY),
    "ringer_f_3": dict(RINGER, tone="dark", fem=True, hair="bun", hairc="1A1A1A", shades=True),
})
if __name__ == "__main__":
    for i, (k, sp) in enumerate(CAST.items()): person(sp, 9000 + i * 7).save(os.path.join(OUT, k + ".png"))
    print(len(CAST), "painted")
