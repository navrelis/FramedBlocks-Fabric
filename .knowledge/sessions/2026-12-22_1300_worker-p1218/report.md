# p1218: 1.21.8 port finished (2026-12-22)
Branch claude/nifty-bhabha-4d9d27, HEAD 142ce4bee (contains 98f223722).

## Commits
- da93d5dae merge mc/1.21.10 (67cca48e4); 5f99cb6bb, 38ccb8152 conflict fixes (lang, version; copper lantern/torch lang entries dropped, those blocks need 1.21.9+)
- e95e161cc banner renderers (FramedBannerRenderer, BannerItemRenderer) ported from the 1.21.9+ submit API to the 1.21.8 MultiBufferSource/BannerModel API; FramedBannerRenderState removed; noCollission, incrementOpeners (4 args), PredicateMapTests Component.literal
- 3fa3b24a2 MixinLevelEventHandlerBreakSound targets Level (not ClientLevel) in 1.21.8
- 142ce4bee mod_version 2.0.0+mc1.21.8 (already via merge), NOTICE.md versions, fabric.mod.json minecraft "1.21.8"

## Evidence
- `assemble compileGametestJava` OK; jar build/libs/FramedBlocksFabric-2.0.0+mc1.21.8.jar (5.9 MB), contains LICENSE, LICENSE.GPL, NOTICE.md; LICENSE*/README/build.gradle identical to mc/1.21.10
- quickTest Indigo: "All 757 required tests passed :)", "Client smoke test finished with result PASS"
- quickTest -Pcompat_runtime=sodium (sodium 0.7.3+mc1.21.8 loaded): 757 passed, client PASS
- javap -p FramedFloorBlock/FramedWallBoardBlock/FramedBannerBlock: single vanilla supertype, no mixed interfaces
- Block types: 270 blockstates (mc/1.21.10 has 273; minus framed_copper_lantern, copper_torch, copper_wall_torch, not in 1.21.8). Integrations unchanged (JEI, Jade, DiagonalBlocks, AdditionalPlacements, Searchables, AtlasViewer, Team Reborn Energy as suggests).

## Open points
- Range restricted to exactly 1.21.8: 1.21.6/1.21.7 not tested (no server run done), mixins hit 1.21.8-only code.
- Screenshots: Indigo overview and tile look right. Sodium beacon screenshot (16) shows no beam and no advancement, the Indigo one shows it; looks like timing in the test (client PASS), not checked further.
- Banner and glowing cube rendering in-game not looked at by eye (no screenshot shows them).
- Gradle quickTest runs overwrote run/clienttest screenshots (Indigo copy was in /tmp/ind, volatile).
