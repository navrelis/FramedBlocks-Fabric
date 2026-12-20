# spare-new: 1.21.11 shapes into 26.1 (branch port/26.1-shapes, from fe0c1ade4)
## Done
- Merged f66ac78ad and mc/1.21.11 (9de026787), then adapted: commit b749abdc0.
- Adapted: BakedQuad package, QuadData -> ExtMutableQuad (CurvedQuads), WrapHelper mergers, block state properties
  (26.1 adds SOLID/WATERLOGGED itself), level.getRandom, "count": 1 dropped from 19 new recipes.
- `assemble compileGametestJava` BUILD SUCCESSFUL (F:/wt/spare-new-build.log).
- Dedicated server `Done (0.802s)` (F:/wt/spare-new-server.log); server process stopped by PID, no background tasks left.
## Open / UNVERIFIED
- No client run, no quickTest, gametests not run: new shapes are unseen in game (arch/crown molding quad cutting uses new quad API).
- Only ERROR in the server log is "No key layers in MapLike[{}]", from my run/server.properties level-type=flat.
