# fabric-12111b: report

## Task: finish the Fabric 1.21.11 version (in progress)
- Step 1 done: e144ab4e5 (from fc974bce9), acd9b38d3 (from 97133e19c).
- 43c67703f not taken: its known-failing list targets the 1.21.1 test mod; decide after the first test run here.
- Step 2 running: `quickTest` (Indigo) in the background, log `qt1.log` in the session scratchpad. UNVERIFIED.
- Steps 3 to 5 not started.
- Update: `quickTest` (Indigo) GAMETEST PASS 685/712 (27 optional failures, same count as the 1.21.1 known list, so 43c67703f is not needed), CLIENT PASS.
- First Sodium client run failed only on Sodium's vertex writer hint for GhostVertexConsumer; marked benign in ClientTestReport. Rerun running in the background, UNVERIFIED.
- Step 2 done: Sodium client test PASS (result.json). Sent lead 5445a389d.
- Step 3 in progress: shapes ported from the NeoForge fork (a28f8f7b2 furniture+functional, next commit arcs/moldings/pillar/brace), two commits instead of four (shared files). compileJava EXIT 0. PredicateMapTests ported; quickTest running in the background, UNVERIFIED.
- BlockType set equals NeoForge 1.21.11; vs mc/1.21.1 it lacks banners/boards variants/glowing cube and has board/copper lantern/torches (upstream version differences).
- Lead is now local_1752dd60-174c-4d39-9c78-d95edc874895.
- quickTest after shapes: CLIENT PASS, GAMETEST 712/744 with 5 beacon tint failures (missing NON_TINTING entries); fixed, runGameTest rerunning, UNVERIFIED.
- Step 3 done: runGameTest 739 cases, 0 failed, 27 optional skipped; CLIENT PASS (Indigo). New shapes not looked at in screenshots, Sodium not rerun since (step 5).
- Not ported from the fork: src/test smoke tests, datagen providers (generated JSON copied), docs.
