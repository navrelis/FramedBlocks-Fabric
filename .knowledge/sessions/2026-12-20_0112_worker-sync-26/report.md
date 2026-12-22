# sync-26: 26.1 with the full mc/1.21.1 block set (branch claude/upbeat-leakey-b14e21, from port/26.1-shapes 628fc5f57)
## Done
- BlockType: 271 entries = all 267 of mc/1.21.1 (comm: none missing) + 4 that 26.1 has on top (board, copper lantern, copper torch, copper wall torch).
- Five board types merged from sync-new's claude/jolly-pascal-89b842 (up to 372841167).
- Banner + wall banner from upstream 0da24dec6 (26.1 rendering). Floor board, wall board, glowing cube ported from mc/1.21.1 (cb8180fad).
  sync-new has its own uncommitted 1.21.11 banner/glowing cube work; I did not take it. Merging both later will conflict in those files; ids are the same.
## Gate
- `assemble` exit 0. `quickTest` GAMETEST PASS 729/756 (27 optional), CLIENT PASS; same with `-Pcompat_runtime=sodium`.
- Dedicated server `Done (2.030s)`; stopped by PID (mine).
- Skip predicate zero-diff NOT RUN: this branch has no tools/skippreds-codegen.
## Fixes of 1.1.1 to 1.1.6
- In already via the merged mc/1.21.11 (161662eed, 35f17cfaa, 115d5a6aa).
- Not applied: 5ac1c605b (patches the 1.21.1 model bridge, which 26.1 does not have); f2761e61e, d5a27d52b (overrides against NeoForge defaults injected by Sporran; assumed no Sporran for 26.1, UNVERIFIED); 962c9b29f (error message context only).
## Open / UNVERIFIED
- New blocks not looked at in screenshots or in game: banners (renderer used `submit` instead of NeoForge's `submitMultiLayer`, render bounding box override dropped), glowing cube (light emission 15, AO off), boards.
- Floor/wall board item models show untranslated (1.21.1 shifts the wall board item; 26.1 has no such helper).
- mc/1.21.1 gametests for these blocks (OcclusionTests cases) not ported.
- run/eula.txt and run/server.properties (port 25599) left in the worktree run dir (ignored by git).
- No background tasks left.

## Task 2: 26.2 (branch sync/26.2 = mc/26.2 ebda759e5 + 26.1 result 38c23d921)
- Merge clean; compileJava and compileGametestJava exit 0 without changes.
- `assemble` exit 0. `quickTest` with Sodium: GAMETEST PASS 729/756, CLIENT PASS. Indigo: gametests PASS 729/756, client FAIL once on beacon_beam_through_framed_glass
  (no beam sections), PASS on a `runClientTest` rerun: looks timing-dependent.
- Dedicated server `Done (0.470s)`, stopped by PID. Only ERROR: Windows performance counter lookup.
- New blocks not looked at visually. No background tasks left.
