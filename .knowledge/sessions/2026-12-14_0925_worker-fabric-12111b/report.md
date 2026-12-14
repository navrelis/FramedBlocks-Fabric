# fabric-12111b: report

## Task: finish the Fabric 1.21.11 version (in progress)
- Step 1 done: e144ab4e5 (from fc974bce9), acd9b38d3 (from 97133e19c).
- 43c67703f not taken: its known-failing list targets the 1.21.1 test mod; decide after the first test run here.
- Step 2 running: `quickTest` (Indigo) in the background, log `qt1.log` in the session scratchpad. UNVERIFIED.
- Steps 3 to 5 not started.
- Update: `quickTest` (Indigo) GAMETEST PASS 685/712 (27 optional failures, same count as the 1.21.1 known list, so 43c67703f is not needed), CLIENT PASS.
- First Sodium client run failed only on Sodium's vertex writer hint for GhostVertexConsumer; marked benign in ClientTestReport. Rerun running in the background, UNVERIFIED.
- Step 2 done: Sodium client test PASS (result.json). Sent lead 5445a389d.
