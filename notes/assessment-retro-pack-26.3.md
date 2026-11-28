# Assessment: a full retro 16x16 resource pack for 26.3 (28 Nov, for John's 15:43)

From the 26.3 game jar (resource format 97.1) against what Retromon has now.

## What 26.3 has

| Part | Textures | Notes |
|---|---|---|
| Blocks | 1,300 | 1,200 at 16x16; 52 animated strips; 45 at 32x32 (signs, shelves); water and lava flow |
| Items | 831 | 824 at 16x16; 7 spears held in hand at 32x32 |
| Entities | 743 | mob and chest sheets on vanilla UVs, mostly 64x64; 59 wolf, 35 villager |
| Armour and bodies | 85 | worn layers (humanoid, leggings, horse, llama, wolf, happy ghast, saddles) |
| GUI | 563 | 469 sprites (hotbar, hearts, buttons, slots), 26 containers, sign editors |
| Particles | 300 | |
| Others | 220 | paintings 52, map 42, effect icons 40, trim palettes 57, sky 14, misc 13, font 5 |
| **All** | **3,964** | 218 animated |

- New since 1.21.11: poplar wood, cinnabar bricks, shelf mushrooms, straw beds, the dried ghast, spears.

## What Retromon has

- **The Retromon Look pack** (the resource pack the mod turns on). Its pack format is 75, for 1.21.11.
  - 60 vanilla block textures replaced everywhere: grass, dirt path, sand, moss, flowers, leaves, dripstone, lava.
  - 35 connected-texture rules in OptiFine's format, which Continuity reads on Fabric:
    - 4 are 4x4 repeats (moss, the grass-green powder);
    - 4 are 17-tile edge blends (the paths' shading into grass);
    - 27 are random variants.
  - 51 paintings, 12 particles and 3 entity textures.
- **The mod's own place-by-place looks.**
  - 7,237 rules drawing 952 of our 1,613 textures over 378 vanilla block textures (372 still in 26.3).
  - Tiling: 2x2 used 14,315 times and 4x4 2,509 times.
  - These are the mod's code. A plain resource pack can't do them place by place: andesite is a sea rock in one
    place and Mt. Moon's rock in another.
- **Together, 414 of the 1,300 block textures (32%) have a Retromon look somewhere.**
- **Not touched yet:** items, entities (all but 3), armour, the vanilla GUI, most particles, effect icons, the map,
  trims and the font.
- **The styles exist for all of them.** The Retromon UI shows the GUI style, our bag icons the item style, and our
  creature models the creature style.
- **Lumen Forge** already has:
  - **Pixel Sculpt:** LabPBR export (_n with AO and height, _s LabPBR 1.3), batched over vanilla names.
  - **Connected Textures tools:** slicer, stitch, the 17-tile edge blend, variants, each with matching height, normal
    and specular maps.
  - Per-release texture name lists.
- **Retromon Light** doesn't read normal or specular maps yet. LabPBR shader packs (Complementary, BSL) do.

## How easy, part by part

| Part | Already ours | To make | How hard |
|---|---|---|---|
| Blocks | 414 have a look (60 global) | about 890, most in families | Medium. Families come from one master each: 16 colours (221 textures), 12 woods, 4 copper ages, stone sets. Roughly 120 to 150 master designs. |
| 4x4 tiling and connected textures | proven both ways | the rules for the rest | Easy. It's the OptiFine/Continuity format we already ship. |
| Items | none | 824 | Medium. Families again: 6 tool materials, 88 spawn eggs, dyes. Roughly 250 masters. |
| Armour | none | 85 worn plus 58 icons | Medium. Same material palettes as the tools. |
| GUI and font | our own UI | 563 sprites, 1 font | Medium. The Retromon UI is the reference. |
| Particles, effects, map, sky | 12 particles | about 400 | Easy to medium. Small sprites. |
| Entities | 3 | 740 | Hard and the longest. Painted onto vanilla UV sheets, by hand more than by family. |
| Normals and speculars | Lumen Forge's tools | every texture | Easy as a batch, with tuning per material (metal, glass, water). They show in LabPBR shaders; Retromon Light needs LabPBR reading added for us to see them in Retromon. |

## Decisions for John

- **Standalone, or Retromon only?** A standalone pack works in any game, but its 4x4 and connected textures need
  Continuity (or OptiFine); without it, players see each texture's first tile. Inside Retromon, the mod can keep its
  place-by-place looks on top.
- **One look per vanilla texture** for the global pack, picked from the place looks where we have several.
- **Which versions?** 26.3 only, or 1.21.11 as well (Lumen Forge's name lists make a pack with an overlay per format
  possible).
- **Entities: the full set, or a first pass?** A first pass would be the common mobs, chests, boats and signs.
