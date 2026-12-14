# Worker fabric-1214b (branch port/1.21.4)

## Task: finish 1.21.4 (blocked)
- Done: merged mc/1.21.3 120146fe7 (a963cac2f) and mc/1.21.4 0b023a6dc; `assemble compileGametestJava` exit 0; dedicated server "Done (4.902s)"; item model files for 241 items; blueprint overrides removed.
- Gametests: "All 1002 required tests passed", 27 optional failed (run before the last client fixes).
- Committed, NOT verified: removed MixinItemRenderer (no target in 1.21.4), item transform now applied around the block center, MixinIndigoFaceHiding retargeted to `shouldDrawSide`.
- Blocked: a `quickTest` run was stopped mid-way; the background retry was denied by the auto mode classifier ("Undermining Oversight"). Needs the user's OK.
- Left: `quickTest` (Indigo), again with `-Pcompat_runtime=sodium`, fix what fails; runtime checks listed in fabric-1214's report.
- Background tasks: none started by me are running (no Java process of this worktree).
- `run/eula.txt` and `run/server.properties` (port 25714) are local, untracked.
