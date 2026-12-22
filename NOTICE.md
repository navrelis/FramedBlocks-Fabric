# Notice

**Unofficial port. Not affiliated with or endorsed by XFactHD. Do not report issues with this port to the original FramedBlocks project.**

**FramedBlocks Fabric (Unofficial)** is a modified version of [FramedBlocks](https://github.com/XFactHD/FramedBlocks) (upstream branch `1.20`, version 9.4.3, for Minecraft Forge 1.20.1).

## Copyright and license

- FramedBlocks: Copyright (C) XFactHD and contributors. Licensed under the GNU Lesser General Public License v3.0 (LGPL-3.0).
- Modifications made for the Fabric port: Copyright (C) 2026 navrelis. Also licensed under the GNU Lesser General Public License v3.0.

The license texts are in [`LICENSE`](LICENSE) (LGPL v3) and [`LICENSE.GPL`](LICENSE.GPL) (GPL v3, which the LGPL incorporates by reference).

## Modifications

This is a modified version: navrelis has been changing it since 2026-10-17 (the date of each later change is in the git history; the latest release this notice covers is 2.0.0+mc1.19.3 of 2026-12-22). In summary, compared to the Forge original:

- The mod loader was changed from Forge to Fabric (Fabric Loader and Fabric API, Minecraft 1.20.1).
- The mod id was changed to `framedblocks_fabric`. Worlds and items created with the Forge mod are therefore not compatible.
- Rendering was rebuilt on the Fabric Rendering API.
- Forge capabilities were replaced by the Fabric Transfer API.
- The integrations with Building Gadgets, ConTex, CTM, NoCubes, XyCraft and Starlight were removed.
- New framed shapes were added (some backported from newer upstream versions, others new in this port), and upstream bug fixes were ported.
- Port-specific bugs were fixed.
- A new logo (pixel art) replaces the original one.

The complete list of changes is the git history of this repository compared with the upstream repository.

## Sources

- This port: https://github.com/navrelis/FramedBlocks-Fabric
- Source of a released file: the git tag with the version from the file name, for example https://github.com/navrelis/FramedBlocks-Fabric/tree/2.0.0+mc1.19.3 (all tags: https://github.com/navrelis/FramedBlocks-Fabric/tags)
- Original (upstream): https://github.com/XFactHD/FramedBlocks

## Bundled third-party software

- Forge Config API Port by Fuzs, licensed under the Mozilla Public License 2.0 (MPL-2.0). It is bundled unmodified and used for the configuration files. Source: https://github.com/Fuzss/forgeconfigapiport
- Night Config by TheElectronWill, licensed under the GNU Lesser General Public License v3.0. It is bundled inside Forge Config API Port. Source: https://github.com/TheElectronWill/night-config
- Forge Config API Port contains classes from Forge / NeoForge, licensed under the GNU Lesser General Public License v2.1. Its jar includes the license texts.
- JOML 1.10.5, Copyright (c) 2015-2022 JOML, licensed under the MIT License. It is bundled unmodified (nested jar META-INF/jars/joml-1.10.5.jar, which contains the MIT license text in its META-INF/LICENSE) and used for vector math in the quad models. Source: https://github.com/JOML-CI/JOML

## Not affiliated

This port is not affiliated with and not endorsed by XFactHD. Bugs found in the Fabric port must be reported to the issue tracker of the port repository (https://github.com/navrelis/FramedBlocks-Fabric/issues), not to the upstream project.
