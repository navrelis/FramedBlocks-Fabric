# sync-119: 1.20.1 block set into 1.19.4 / 1.19.3 - in progress
- Done: merge of 5e385fbd1 into 1.19.4 (246785be8; only gradle.properties conflicted, mod_version kept).
- Unverified: first assemble still running (background task b0wr2ecn2).
- Open: adapt, gate 1.19.4, sync/1.19.3. 1.19.2 dropped by the lead.
- Progress: chain/lightning rod/lantern/banner adapted to 1.19.4 APIs and committed; compile check running (bjnhdwvde), result unverified.
- Progress: main and gametest compile fixes committed; assemble + quickTest (Indigo) running (b75b0u01u, run/clienttest muted), result unverified.
## 1.19.4: done (head = this commit)
- Merge 246785be8 (5e385fbd1); adaptations 09db47d2b + gametest assertFalse fix. BlockType list identical to 1.20.1 (TANK, HOPPER, STACKED_CORNER_SLOPE_EDGE still missing there); no 1.19.4-only exceptions.
- Gate: assemble + quickTest GAMETEST PASS 961/961, CLIENT PASS (Indigo and -Pcompat_runtime=sodium); runServer Done (10.091s) fresh, Done (4.844s) with those configs, 0 exceptions; skip predicate generator zero-diff.
- Unverified: visual look of the new blocks in game.
## 1.19.3 (branch sync/1.19.3): in progress
- Merged 3b31ef4e4 without conflicts; first compile fixes committed; compile check running (bzhfq8acu), unverified.
## 1.19.3: done (branch sync/1.19.3, head = this commit)
- Merge of 3b31ef4e4 into mc/1.19.3 without conflicts; adaptation 8baaf13cd (ItemTransforms.TransformType, BakedModelManagerHelper).
- BlockType list identical to 1.20.1 (264; TANK, HOPPER, STACKED_CORNER_SLOPE_EDGE missing there too); no version-specific exceptions.
- Gate: assemble + quickTest GAMETEST PASS 961/961, CLIENT PASS (Indigo and sodium); runServer Done (10.025s) fresh and Done (4.787s) with those configs, 0 exceptions; skip predicate generator zero-diff.
- Unverified: visual look in game. No background tasks or servers left running. 1.19.2 not done (on hold by the lead).
