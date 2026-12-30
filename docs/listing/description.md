![FramedBlocks Fabric](https://raw.githubusercontent.com/navrelis/FramedBlocks-Fabric/mc/1.21.1/docs/images/banner.png)

**Unofficial port. Not affiliated with or endorsed by XFactHD. Do not report issues with this port to the original FramedBlocks project.**

A community port of [FramedBlocks](https://github.com/XFactHD/FramedBlocks) to Fabric. Original mod by XFactHD. Report bugs at the [port's issue tracker](https://github.com/navrelis/FramedBlocks-Fabric/issues).

## What it adds

FramedBlocks adds "framed" versions of many block shapes: slabs, panels, slopes, stairs, corner pieces, pillars, double and checkered variants and more, plus functional blocks such as doors, trapdoors, gates, signs, chests, hoppers, tanks, rails and item frames. The registry holds 269 blocks (over 230 framed shapes, 232 of them with an item of their own).

## Fixed in 2.0.1

On Minecraft 26.3 and 26.4, block camos in worlds last saved on Minecraft 26.2 or older load again instead of being lost. A world that 2.0.0 has already saved again after the upgrade needs a backup from before the upgrade. The files for the other Minecraft versions have no changes.

## New in 2.0.0

2.0.0 brings the full set of 269 blocks to more Minecraft versions: 1.20.6, 1.21.1, 1.21.3, 26.1 and 26.2, with more coming. The 26.x versions have 4 blocks more: the Framed Board, the Framed Copper Torch (standing and wall) and the Framed Copper Lantern. Each file is tagged `2.0.0+mc<version>` in the source repository.

## Camouflaging

A new framed block is an empty wooden frame. Right-click it with a suitable block item to give it that block's appearance. Fluids can be used too. Blocks with block entities and untagged non-solid blocks are not accepted. A Framed Hammer removes the camo again. Whether the camo item is consumed is a server config option.

## Features

- Tools: Framed Hammer, Wrench, Screwdriver, Key and Blueprint
- Glowstone dust to make a framed block emit light, Framed Reinforcement, Phantom Paste (intangible blocks, server config option)
- Framing Saw and Powered Framing Saw to convert framed blocks between shapes. The Powered Framing Saw works without energy by default; with Team Reborn Energy installed it accepts energy from other mods (never from the top, never output), and the server config option `poweredSawRequiresEnergy` can make energy mandatory.
- Client, server and developer-debug configuration

## Requirements

- Minecraft 1.20.6, 1.21.1, 1.21.3, 26.1 and 26.2 (one file each), Java 21; Java 25 for 26.x
- Fabric Loader 0.19 or newer, Fabric API
- Required on both client and server. Forge Config API Port is bundled.
- Optional: Team Reborn Energy (not bundled)

## Compatibility

Optional integrations are only active if the other mod is installed. They differ by Minecraft version:

| Minecraft | Optional integrations |
|---|---|
| 1.20.6 | JEI, REI, EMI, Jade, Diagonal Blocks, Searchables, Additional Placements, AtlasViewer, Team Reborn Energy |
| 1.21.1 | JEI, REI, EMI, Jade, Diagonal Blocks, Amendments, Searchables, Additional Placements, AtlasViewer, Team Reborn Energy |
| 1.21.3 | REI, Jade, Diagonal Blocks, Amendments, Searchables, Additional Placements, AtlasViewer, Team Reborn Energy |
| 26.1, 26.2 | JEI, Jade, Diagonal Blocks, Searchables, AtlasViewer, Team Reborn Energy |

On 1.21.1, JEI, REI, EMI and Jade load the FramedBlocks plugin in a world (automated client test); the others have not been tested in game yet. Please report problems on the issue tracker.

## Known differences

- Create, Applied Energistics 2 and Building Gadgets integrations are removed (no Fabric builds exist for these versions).
- The mod id is `framedblocks_fabric`: worlds and items from the NeoForge version are not compatible.
- Rendering and item/fluid transfer were rewritten for the Fabric APIs.
- The Athena integration is removed: Fabric Athena computes connected textures while emitting quads, so there is nothing to forward. Camos with connected textures depend on the general model capture instead.

## Credits

All credit for the concept and original code goes to XFactHD and contributors. Port by navrelis.

## License and source code

FramedBlocks Fabric is a **modified version** of [FramedBlocks](https://github.com/XFactHD/FramedBlocks) by XFactHD and contributors. Navrelis has been changing it since October 2026: ported from Forge/NeoForge to Fabric, own mod id, rendering and item/fluid transfer rewritten, some integrations removed, shapes added and bugs fixed. Details: [NOTICE.md](https://github.com/navrelis/FramedBlocks-Fabric/blob/mc/1.21.1/NOTICE.md).

- **License:** GNU Lesser General Public License v3.0 ([LGPL](https://github.com/navrelis/FramedBlocks-Fabric/blob/mc/1.21.1/LICENSE), which adds to the [GPL v3](https://github.com/navrelis/FramedBlocks-Fabric/blob/mc/1.21.1/LICENSE.GPL)).
- **Source code of each file:** the git tag with the version from the file name. For `FramedBlocksFabric-2.0.0+mc1.21.1.jar` that is 2.0.0+mc1.21.1. The tags: [2.0.0+mc1.20.6](https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc1.20.6), [2.0.0+mc1.21.1](https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc1.21.1), [2.0.0+mc1.21.3](https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc1.21.3), [2.0.0+mc26.1](https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc26.1), [2.0.0+mc26.2](https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc26.2). [All tags](https://github.com/navrelis/FramedBlocks-Fabric/tags).
- **Bundled:** [Forge Config API Port](https://github.com/Fuzss/forgeconfigapiport) by Fuzs (MPL-2.0), which includes [Night Config](https://github.com/TheElectronWill/night-config) (LGPL-3.0) and classes from Forge/NeoForge (LGPL-2.1).
