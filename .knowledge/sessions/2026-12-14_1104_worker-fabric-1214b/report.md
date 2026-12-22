# Worker fabric-1214b (branch port/1.21.4)

## Task: finish 1.21.4 (blocked)
- Done: merged mc/1.21.3 120146fe7 (a963cac2f) and mc/1.21.4 0b023a6dc; `assemble compileGametestJava` exit 0; dedicated server "Done (4.902s)"; item model files for 241 items; blueprint overrides removed.
- Gametests: "All 1002 required tests passed", 27 optional failed (run before the last client fixes).
- Committed, NOT verified: removed MixinItemRenderer (no target in 1.21.4), item transform now applied around the block center, MixinIndigoFaceHiding retargeted to `shouldDrawSide`.
- Blocked: a `quickTest` run was stopped mid-way; the background retry was denied by the auto mode classifier ("Undermining Oversight"). Needs the user's OK.
- Left: `quickTest` (Indigo), again with `-Pcompat_runtime=sodium`, fix what fails; runtime checks listed in fabric-1214's report.
- Background tasks: none started by me are running (no Java process of this worktree).
- `run/eula.txt` and `run/server.properties` (port 25714) are local, untracked.

## Task 2 (p1214): finish 1.21.4, release prep 2.0.0+mc1.21.4
- Merged mc/1.21.3 (tag 2.0.0+mc1.21.3, ef97bcda) into the branch; conflicts only in gradle.properties/fabric.mod.json, resolved to 2.0.0+mc1.21.4 and minecraft 1.21.4; README/NOTICE say 1.21.4.
- Client fixes: FluidModel looked up the standalone bare model via vanilla getModel(MRL) (missing under 1.21.4) -> FAPI getModel(ResourceLocation); bare_single.json had `particle: #end` (unresolved) -> `#all`; added particle textures to framed_tank, framed_cube, target_overlay, chiseled bookshelf slot models and a new framed_chiseled_bookshelf_base model (was minecraft:block/block).
- `quickTest` Indigo: GAMETEST PASS 975/975 (earlier runs 975/1002: optional tests skipped), CLIENT PASS. `-Pcompat_runtime=sodium`: GAMETEST PASS 975/1002, CLIENT PASS. One Indigo run failed once with beacon_beam_through_framed_glass "no beam sections" (timing flake, next run PASS).
- Screenshots viewed (01 overview, 05 camo items, 10 beacon): blocks and items render. Not viewed: the others.
- Jar: build/libs/FramedBlocksFabric-2.0.0+mc1.21.4.jar (LICENSE, LICENSE.GPL, NOTICE.md inside, fabric.mod.json minecraft "1.21.4"). javap -p on the 4 interface-implementing mixins: only interface methods public, rest private/prefixed.
- Integrations: JEI, REI, EMI, Jade, Diagonal Blocks, Amendments, Searchables, Additional Placements, AtlasViewer, Team Reborn Energy as in the 1.21.3 README; only REI/Jade/Sodium loaded in the dev client here (JEI/EMI plugin load not re-run on 1.21.4: unverified).
- No background tasks left running.
