# Lay of the Land

A Fabric mod for Minecraft 1.21.11 (more versions to follow). Needs Fabric API, on the client and the server.

**Layers.** Every plain full block (ground and building blocks) comes in eighths, like snow layers. Eight make the block.
**Two slabs, one block.** Any two slabs or layers share a space: a floor above and a ceiling below, in different materials.
**Any surface.** Anything can stand on a layer or a slab. It stays the game's own full-size, working block; it's only set down lower, so there's no gap.

## Using it

| | |
|---|---|
| Right click | Add a layer, or a slab, to the block you're pointing at |
| Left click with layers in hand | Take one layer off |
| V | Change the block in your hand to its layers and back (8 layers = 1 block) |

Layers are in their own creative tab. In survival, use V.

## How it works

- `Layers` finds every plain full block when the game starts and gives it one block with heights 1 to 7. Its look is the full block's own, cut to height, so resource packs carry over and there are no model files.
- `SharedBlock` holds two or more materials in one space. As soon as the game has a plain block for what's there (a slab, a double slab, a full block), it's written as that.
- `Seats` remembers, for each chunk, which blocks sit low and by how much. Drawing, aiming, walking and light all ask it.

## Building

`./gradlew build` (JDK 25 to build, Java 21 to play). `./gradlew runProductionClientGameTest` plays the finished jar through its checks; put other mods in `ci-stage/beside` to run it next to them.
