# sync-old: finish the 1.21.8 port (paused 2026-12-14)

Branch port/1.21.8 (from fabric-1218 b9f559073).

## Done
- Merged mc/1.21.10 (7422ed8d5), hanging sign recipes use minecraft:chain: e78bcb58f
- Gametests adapted to 1.21.8: d2edfab4f. `assemble compileGametestJava` BUILD SUCCESSFUL
- Dedicated server: "Done (28.137s)!", no recipe errors in the lines checked
- quickTest (Indigo): "All 712 required tests passed"; client crashed: MixinClientLevelBlockEffects found no target in ClientLevel

## Unverified
- 0de29837a (WIP): mixin moved to ParticleEngine (`crack`, `destroy`) as MixinParticleEngineBlockEffects; not compiled or run. javap could not confirm the signatures (jar lookup failed).

## Left
- quickTest Indigo, send hash to lead (fabric-1215 merges it), then `-Pcompat_runtime=sodium`
- Server start with the same jar on 1.21.6 and 1.21.7, else narrow the range in fabric.mod.json
- Newer shapes come later by a separate merge

## Background tasks
- The runServer background run finished; no java process of this worktree was found. F:/wt/.locks/gradle-4 is stale (dead pid), fb-gradle.sh clears it.
