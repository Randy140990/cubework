#!/usr/bin/env python3
"""
(0.79, John's 28 Nov 16:31, with POKéMON LOOK on Cobblemon at the LAKE OF RAGE: "The Gyarados in there should be red, do
not forget.") The red GYARADOS in Cobblemon's look too (pokemon/gyarados_shiny): Cobblemon's GYARADOS (pokemon/gyarados,
CC BY-NC 3.0, credited in pokemon/CREDITS.txt) with its blue body red, as a shiny one is, its cream and its whiskers as
they are. Its model and moves are Cobblemon's GYARADOS's own (info.json points at the new texture). Retromon's own look
has its own red GYARADOS (tools/shiny78.py, from Retromon's own GYARADOS).

    python3 tools/shiny79.py
"""
import colorsys, json, os, shutil

from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(HERE, "..", "src", "main", "resources", "assets", "retromon")


def recolour(src, out):
    im = Image.open(src).convert("RGBA")
    px = im.load()
    for y in range(im.size[1]):
        for x in range(im.size[0]):
            r, g, b, a = px[x, y]
            if a == 0: continue
            h, s, v = colorsys.rgb_to_hsv(r / 255, g / 255, b / 255)
            if 0.47 < h < 0.64 and s > 0.45:
                # The blue body: red, its shading kept (a touch deeper).
                nr, ng, nb = colorsys.hsv_to_rgb(0.99, min(1, s * 1.02), min(1, v * 0.94))
                px[x, y] = (round(nr * 255), round(ng * 255), round(nb * 255), a)
    im.save(out)


def main():
    src_dir, dst_dir = os.path.join(A, "pokemon", "gyarados"), os.path.join(A, "pokemon", "gyarados_shiny")
    os.makedirs(dst_dir, exist_ok=True)
    for f in ("model.geo.json", "anim.json"):
        shutil.copyfile(os.path.join(src_dir, f), os.path.join(dst_dir, f))
    info = json.load(open(os.path.join(src_dir, "info.json")))
    info["texture"] = "retromon:textures/pokemon/gyarados_shiny.png"
    json.dump(info, open(os.path.join(dst_dir, "info.json"), "w"), separators=(",", ":"))
    recolour(os.path.join(A, "textures", "pokemon", "gyarados.png"), os.path.join(A, "textures", "pokemon", "gyarados_shiny.png"))
    cred = os.path.join(A, "pokemon", "CREDITS.txt")
    text = open(cred, encoding="utf-8").read()
    line = "GYARADOS's red one (gyarados_shiny) is Cobblemon's GYARADOS with its blue body recoloured red."
    if line not in text:
        open(cred, "w", encoding="utf-8").write(text.rstrip("\n") + "\n" + line + "\n")
    print("pokemon/gyarados_shiny")


if __name__ == "__main__":
    main()
