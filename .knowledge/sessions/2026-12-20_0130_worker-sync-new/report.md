# sync-new: report

## Task 1: full 1.21.1 block set on 1.21.11
- Code head d08f80322 on claude/jolly-pascal-89b842: boards (c62660f65, earlier worker, fast-forwarded), glowing cube + banner + wall banner (be3c4924c), fixes b38bdce41, d08f80322.
- BlockType count 269. vs 267: FLOOR_BOARD and WALL_BOARD not added (11.x multi-face FRAMED_BOARD covers both); extra BOARD and 3 copper lantern/torch types.
- 1.1.1-1.1.6 fixes: 1.1.3 and 1.1.5 ported earlier (fabric-12111b report). 1.1.1 model bridge crash: no model bridge here. 1.1.1/1.1.2 NeoForge default methods: IFramedBlock extends FabricBlock, no NeoForge layer for 1.21.11 (assumed, unverified). 1.1.4 note only, 1.1.6 icon done.
- Gate: quickTest Indigo GAMETEST/CLIENT (before last commit: 753 required passed, CLIENT PASS); quickTest Sodium GAMETEST PASS 727/754, CLIENT PASS; assemble EXIT 0; runServer "Done (2.741s)" (run/eula.txt set to true).
- Banner flags, banner item, glowing cube looked at in a temporary client scene (removed).
- Skip predicate generator: tools/skippreds-codegen is not on this branch, check not run; the three new types use no skip predicate.
- Open: upgrading a 1.21.1 world loses framed_floor/framed_wall_board (no registry alias). New lang keys only in en_us. License changes of a4d3c6e43/ed48f245c not ported (worker lic handover).

## Task 2: 1.21.10 (branch sync/1.21.10)
- Merge 4d0edc7d7 of claude/jolly-pascal-89b842 into mc/1.21.10 (conflicts: gradle.properties, FramedBoardBlock import), plus the 1.21.10 API adaptation commit (BannerModel/RenderType/ResourceLocation/Util packages, getExtents(Set), GameTest messages as Component).
- BlockType count 269, same differences to 267 as on 1.21.11.
- Gate: quickTest Indigo GAMETEST PASS 727/754, CLIENT PASS; Sodium GAMETEST PASS 727/754, CLIENT PASS; assemble EXIT 0; runServer "Done (0.388s)" on port 25621 (25565 was taken; changed only in the untracked run/server.properties).
- Banners and glowing cube looked at in a temporary client scene (removed). Skippreds generator absent, not run.
- No background tasks left, no client running.
