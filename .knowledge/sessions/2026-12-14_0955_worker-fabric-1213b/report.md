# Worker fabric-1213b

## Task: finish 1.21.2/1.21.3 (in progress, branch claude/nostalgic-dijkstra-bf0dc7, based on mc/1.21.3 8415d17df)
- Done: merged mc/1.21.1 (no conflicts, this branch's version files kept).
- Done: 306 recipe JSONs to 1.21.2 ingredient strings, redstone torch models from upstream ba56c148e (commit "1.21.3 resources").
- Evidence: `assemble compileGametestJava -q` exit 0 after that commit (1 removal warning).
- Running: dedicated server start (background task bdnsox9x1, script in scratchpad, log server.log, port 25713). Not verified yet.
- Left: server "Done" and gametests, mixin check, client smoke test Indigo and Sodium, message lead, 1.21.2 server start.
- Note: mc/1.21.3 is checked out in worktree hopeful-mendeleev-dd1774; commits are on this worktree's branch, not on mc/1.21.3.

### Update
- Fixed for 1.21.3: mixins retargeted (LivingEntity travelInAir, minecart behaviors, AbstractBoat, LevelEventHandler, ItemRenderer.renderItemModelRaw, ServerLevel in dragon/wither, DelegateBakedModel, LightEngine signature), item ids for tool items.
- Evidence: runServer 1.21.3 "Done (5.209s)", BUILD SUCCESSFUL; the LightEngine fix came after that run and is not yet re-verified.
- Running: runGameTest in background (bv3bmccfa, log scratchpad gametest.log).
- Not verified: client mixins (incl. rail multi-target on client, Indigo face hiding), client smoke tests, 1.21.2.

### Update 2
- Gametests green on 1.21.3: `runGameTest` BUILD SUCCESSFUL, 1002 tests, only 27 optional (known) failures. Test structure positions shifted by y-1 (1.21.2 relative coordinates).
- Running: `quickTest` (gametests + client, Indigo), background bs6wl7y2b, log scratchpad quick.log. Client not verified yet.
- Left: client result, Sodium run, message lead, 1.21.2 server start.
