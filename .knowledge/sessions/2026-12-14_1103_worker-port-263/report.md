# port-263: 26.3 main sources (branch port/26.3, from 0a5c9884c)

## Done
- Build setup: Minecraft 26.3, Fabric API 0.169.4, FCAP 26.3.1, integrations, range, version (commit "26.3: build setup").
- Main sources ported for most 26.3 changes (WIP commit after it).

## Not verified / left
- Main does NOT verifiably compile. Last completed compile: 6 errors (LootTableSubProvider, MatchBlock, ContextIntProviders
  imports in FramedBlockLootSubProvider; Prediction is net.minecraft.util.Prediction in Utils). Import fixes applied by sed,
  the compile after them was interrupted. javac may show further errors once imports resolve.
- Recompile: `bash F:/wt/f263p-c.sh` (log F:/wt/f263p-build.log).
- Merge def057f44 (port/26.2) at the next clean commit: not done.
- Dedicated server, gametests, client: not run. clienttest sources untouched.
- The interrupted Gradle run may still be running; not checked. This session started no other background task.
