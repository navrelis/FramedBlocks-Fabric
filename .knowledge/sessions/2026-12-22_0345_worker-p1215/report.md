# p1215: 1.21.5 port (2026-12-22)
Branch claude/exciting-mestorf-3b4347 (port/1.21.5 base 8adb49227). Jar: build/libs/FramedBlocksFabric-2.0.0+mc1.21.5.jar (5.9 MB, LICENSE, LICENSE.GPL, NOTICE.md inside).

## Changes
- Merged claude/nifty-bhabha-4d9d27 (984d801fd, 1.21.8 port) -> all 270 block states of 1.21.8 present (copper lantern/torch need 1.21.9+, not possible on 1.21.5). Conflicts: gradle.properties (mod_version 2.0.0+mc1.21.5), fabric.mod.json, TankItemModel, bookshelf BE (kept 1.21.5 side).
- Ported to 1.21.5 API (the merge left 1.21.6+ code): GhostBlockRenderer (MultiBufferSource + translucentMovingBlock, GhostBlockRenderConfig removed), BlockInteractOverlayLayer/Wrapper (HudLayerRegistrationCallback, no Fabric status bar registry: fixed 39px + armor/air), FramedBannerRenderer (Vec3 arg kept, no shouldRenderOffScreen), BannerItemRenderer (no getExtents), gametest sources (no TagValueInput, PoseStack API, getName).
- Removed MixinLeashable (Leashable#angularFriction does not exist in 1.21.5; friction hook for leashed entities lost).
- Bookshelf BE: getUpdatePacket delegation restored (client had no camo without it).
- NOTICE.md versions.

## Evidence
- compileJava compileGametestJava assemble OK.
- quickTest Indigo: "All 757 required tests passed :)", "27 optional tests failed" (= the 27 `required = false` tests), "CLIENT PASS".
- quickTest -Pcompat_runtime=sodium (sodium 0.6.13+mc1.21.5): 757 passed, CLIENT PASS.
- javap -p FramedFloorBlock/FramedWallBoardBlock/FramedBannerBlock: single vanilla-derived supertype, no mixed interfaces.
- Screenshot 12 (ghost preview slope) shows the ghost block; 14 (block overlays) fine.

## Open points
- Range: exactly 1.21.5 only (fabric.mod.json "minecraft":"1.21.5").
- Dedicated dev server run not done separately; server side is covered by the gametest server in quickTest. UNVERIFIED: standalone server.
- Ghost block translucency/alpha and banner/glowing cube rendering not inspected by eye beyond the screenshots. HUD overlay bottom position uses a fixed height (no Gui.leftHeight in 1.21.5).
- First merge commit contains conflict markers (fixed in the next commit).
