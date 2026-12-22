# fabric-12111: report, stopped at the context limit (2026-12-14)

Branch `claude/funny-noyce-9d5fa0`, based on `mc/1.21.11` (0ff48456d). Not merged, not pushed.

### Done
- Step 1 (client, Indigo): client starts without crash; `runClientTest` PASS on the final code, "Saw checks: OK", all behaviour checks OK.
  Screenshots looked at (earlier runs): blocks with and without camo, items, creative tab, night light, tool overlays, block overlays, ghost preview, both saw screens.
- Faults fixed:
  - cb2fe1c1d: framed chiseled bookshelf never sent its camo to the client (missing `getUpdatePacket`); tank items with different fluids shared one GUI cache entry (`TankItemModel` identity).
  - Last code commit "Fix framing saw crashes": crash in the powered saw screen (stale status), recipe cache null before `onLoad`, separate `RecipeInput` view (issue 5). These are ports of a07222e0b and 2d001e1a0 from `mc/1.21.1`.
- Client test: harness accepts `IFramedBlockEntity`; BehaviorChecks, SawChecks, JeiSearchCheck, JeiTestPlugin ported; new checks `tool_overlays`, `ghost_preview`, `block_overlays`.
- 726453913: `refs/backup/wip-n-t` taken over including its untracked files (third stash parent cc3b6b87e); `compileGametestJava` has 0 errors.

### Left
- Step 2: Sodium 0.8.15 on the final code is UNVERIFIED. The basic grid test passed with Sodium before the fixes and looked the same as Indigo; behaviour, overlay and saw checks have not been seen with Sodium.
  A run was still going when I stopped; result in `C:/Users/nikol/AppData/Local/Temp/claude/s/052292840056/scratchpad/sod3.log` and `sod3/report.md`, or rerun `runClientTest -Pcompat_runtime=sodium`.
- Step 3: gametests compile but were never run. `LayeredCubeTests` and `LayeredCubeModelCheck` are not ported (the check needs rewriting for the new quad/model API); the other 1.21.1 suites have not been compared.
- Step 4: missing shapes, not started.
- Step 5: only the two saw fixes above are in; other 1.1.1 to 1.1.6 fixes, version, Fabric API 0.141.7, icon and texts not started.
- JEI search check compiles, never run. `assemble` and dedicated server not run on the final code.

### State of the files
- All source changes are committed; nothing half-edited.
- The Sodium run was started as a detached shell process, not stopped by me (Bash is blocked); it ends by itself (watchdog in the harness) and frees its slots.
- Never run two Gradle calls at once in one worktree: it cached an incomplete `compileJava` output in the shared build cache. Repaired with `compileJava --rerun`. Symptom: "package ...api... does not exist".
