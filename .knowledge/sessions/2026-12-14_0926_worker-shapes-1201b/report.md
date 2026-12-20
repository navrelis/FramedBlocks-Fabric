# shapes-1201b: 1.21.1 shapes on 1.20.1 (stopped at context limit; shapes-1201c takes over)
## Done
- Merged mc/1.20.1. Brief steps 1-5: barrel (27 slots), crafting table, lamp, boards, arches/moldings, banners, octagonal pillar, diagonal brace.
- Last compile (main + gametest) exit 0, 0 errors, at 8bf6ab264.
- quickTest up to banners: GAMETEST PASS 887/887, CLIENT PASS. Pillar/brace: compiled only, not in a test run.
## Open
- Brief step 6: fixes 1.1.1-1.1.6 of mc/1.21.1 (list those that don't apply, with reason).
- Brief step 7: gametests, lang incl. tag framedblocks_fabric:disable_intangible, loot/recipes/tags check, mod_version=1.1.6+mc1.20.1.
- quickTest, also -Pcompat_runtime=sodium; skip predicate generator zero-diff; list of 1.21.1 BlockTypes still missing.
## Traps
- Gradle only via `bash F:/wt/fb-gradle.sh`, in the background (slot waits can pass 10 min); a `timeout` kills it silently.
- git apply of a 1.21.1 diff is atomic: one file absent on 1.20.1 applies nothing (use EXCL=). *Dirs.java need their own apply.
- Port script can misplace registrations or lose list commas: always compile.
- 1.20.1 differences: use() not useWithoutItem, public rotate/mirror, each double block needs its own BE class,
  RegisteredBE not DeferredBlockEntity, GeometryModel instead of WrapHelper, NBT camo, no Jade hooks, no Java 21 list methods.
- New advancements need "items": ["..."] (scratchpad adv.js), else the client test fails.
- quickTest can fail randomly: the known-failing skip sometimes skips 0 (mod init order in dev); rerun.
- Tooling: C:/Users/nikol/AppData/Local/Temp/claude/s/152130096668/scratchpad/s/ (step.sh A B, c.sh, post.js, gen.sh, conv.sh).
## Background tasks
- None running.
