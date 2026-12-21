# boards: report

## Task 1: floor board and wall board on 1.21.11 and 1.21.10, release prep 2.0.0
Branches: `claude/goofy-faraday-2108ea` (1.21.11): 2faf59444 blocks, b12310833 release prep. `claude/goofy-faraday-2108ea-12110` (1.21.10): 6d1d81b4a blocks, 62c79477d release prep, plus this report.
- Blocks: new files taken from 26.1 cb8180fad (block, geometry, shapes, con/skip predicates, PaneDirs, generated blockstate/item/loot/recipe/advancement), registrations hand-added after FRAMED_DOUBLE_CORNER_BOARD (BlockType, FBContent, FBClient, face/con/skip/overlay predicates), lang, axe tag, BeaconTintTests (wall board). Glowing cube/banners already existed here, not touched.
- Two fixes vs 26.1: BakedQuad import is `net.minecraft.client.renderer.block.model` here; the blocks must add WATERLOGGED and SOLID in createBlockStateDefinition like the other boards (crash at startup otherwise). Block count in the client test: 271.
- Release prep: mod_version 2.0.0+mc1.21.11 / 2.0.0+mc1.21.10, build.gradle `from('LICENSE','LICENSE.GPL','NOTICE.md')` for all jars, NOTICE.md, README.md, fabric.mod.json (description, authors) as in d6cf8f763/ffdc90ec0. `minecraft` range untouched (1.21.11 / 1.21.10, exact).
- Evidence 1.21.11: assemble exit 0; quickTest Indigo GAMETEST PASS 730/757, CLIENT PASS; `-Pcompat_runtime=sodium` GAMETEST PASS 730/757, CLIENT PASS.
- Evidence 1.21.10: `assemble quickTest` Indigo GAMETEST PASS 730/757, CLIENT PASS; sodium GAMETEST PASS 730/757, CLIENT PASS.
- Jars: build/libs/FramedBlocksFabric-2.0.0+mc1.21.11.jar and ...2.0.0+mc1.21.10.jar in this worktree; both contain LICENSE, LICENSE.GPL, NOTICE.md; `javap -p` on FramedFloorBlock/FramedWallBoardBlock: single vanilla supertype (FramedBlock), no mixed interfaces.
- Rendering: the client test places all 1182 grid cells (skippedBlocks empty) and draws 245 mod items; I did not pick out the two blocks in a screenshot (unverified by eye).
## Open points
- Skip predicate codegen: tools/skippreds-codegen exists only on mc/1.21.1 and targets its package/BlockType layout; not on these branches. Ran a copy on adapted scratch input: floor/wall board and the 3 touched files match except `CornerStrip.getHalfDir` (generator, 1.21.1) vs `getEdgeDir` (renamed here); whole-file diffs for all other predicates exist already (import order, brace style). Not a strict zero diff.
- Client smoke test flaky: first runs after a build failed with `beacon_beam_through_framed_glass: no beam sections` (also once a config "Correcting" WARN); rerun passed each time.
- Listing/changelog docs (docs/listing, docs/curseforge) do not exist on these branches, so not updated.
- NOTICE.md/README.md on 1.21.10 still say 1.21.11 in places (pre-existing); only my lines say 1.21.10.
- Upgrading a 1.21.1 world: unchanged by this (ids match mc/1.21.1: framed_floor_board, framed_wall_board).
