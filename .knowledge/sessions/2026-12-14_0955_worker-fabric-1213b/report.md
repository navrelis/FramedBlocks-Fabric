# Worker fabric-1213b

## Task: finish 1.21.2/1.21.3 (done, branch claude/nostalgic-dijkstra-bf0dc7, contains mc/1.21.3 8415d17df; code at 120146fe7)
- Changed: merge mc/1.21.1; 306 recipe JSONs to 1.21.2 ingredient strings; redstone torch models (upstream ba56c148e); mixins retargeted (LivingEntity, minecart behaviors, AbstractBoat, LevelEventHandler, ItemRenderer, dragon/wither, DelegateBakedModel, LightEngine); item ids for tool items; gametest structure positions y-1.
- `assemble` exit 0 (jar FramedBlocksFabric-1.1.6+mc1.21.3.jar).
- `quickTest`: "GAMETEST PASS 975/1002" (other 27 optional known failures), "CLIENT PASS", Indigo.
- `runClientTest -Pcompat_runtime=sodium`: result PASS, renderer Sodium.
- Dedicated server 1.21.3 (`runServer`): "Done (1.376s)", no mixin warning.
- Dedicated server 1.21.2 (Fabric server launcher, FAPI 0.106.1+1.21.2, same jar): "Done (1.324s)"; only error "No key layers in MapLike" (test server.properties: flat without generator settings).
- Block set equals mc/1.21.1: 269 `BLOCK_` holders and blockstate file list, identical md5.
- No background tasks left running.

## Open points
- Forge Config API Port has NO build for 1.21.2 (21.3.0 to 21.3.5 require minecraft "1.21.3"). The 1.21.2 run only worked with a `fabric_loader_dependencies.json` override. Real 1.21.2 users cannot load the mod: narrow the range in fabric.mod.json and listings to 1.21.3, or document it. Not changed (brief sets the range).
- 1.21.2 checked by server start only (no gametests or client).
- Not checked visually: sign screen, tooltip, GUI blits (screenshots seen: world overview, camo item page).
- From the previous report, unchanged: camo `light_emission` dropped in ExtendedBakedQuad; no recipe displays for the framing saw; README/listings may still mention JEI/EMI.
- Commits are on this worktree's branch; mc/1.21.3 (worktree hopeful-mendeleev-dd1774) was not moved.

## Task: narrow range to 1.21.3 (done)
- fabric.mod.json "minecraft": "1.21.3" (not ~1.21.3, that would match 1.21.4); `assemble` exit 0, range checked inside the jar. Supersedes the 1.21.2 open point. No background tasks.
