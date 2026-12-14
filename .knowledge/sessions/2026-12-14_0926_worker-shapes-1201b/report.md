# shapes-1201b: 1.21.1 shapes on 1.20.1 (interim, task still running)
## Done
- Step 0: merged mc/1.20.1 (merge commit on this branch).
## In progress
- Step 1: compile of the unfinished barrel/crafting table/redstone lamp runs in the background (task byf1xncv5). No result yet.
## Open
- Steps 1-7 of the brief. Nothing compiled or tested yet in this session.
- Tooling: copies of the step scripts in the session scratchpad (s/), originals in %TEMP%\s\.

## Update
- Step 1 fixes committed (6858e1510): use(), public getMenuProvider, lamp ctor, barrel BE (level, stat in open()), RegisteredBE.
- NOT verified: the recompile (task bxce6jvsg) is still running.
- Open: steps 2-7.

## Update
- Previous compile: main sources OK, 6 errors in FunctionalBlockTests; fixed and committed (020a0d099).
- NOT verified: recompile b9pqlxn2b still running.

## Update
- Step 1 (barrel/table/lamp) compiles: exit 0, 0 errors (task b9pqlxn2b).
- Step 2 (boards) ported and committed (9153e3633); NOT verified: compile bvkg1tl5w still running.
- Open: arches/moldings, banners, pillar/brace, 1.1.1-1.1.6 fixes, tests/lang/version.

## Update
- Boards compile had 14 errors (generic double BE missing on 1.20.1); added two BE classes and double models (03265c347).
- NOT verified: recompile bcb7n2l7f still running.

## Update
- FBClient double board models committed (4e582adf9). NOT verified: compile bj8aawuna still running.

## Update
- Compile had 100 errors from missing PaneDirs board tables; added (e7c84d0ab). NOT verified: compile b8fzjnn7l still running.

## Update
- Boards compile verified: exit 0, 0 errors (b8fzjnn7l).
- Arches/crown moldings ported (33774944c). NOT verified: compile bbxdlsnyx still running.
- Open: banners, pillar/brace, quickTest, 1.1.1-1.1.6 fixes, tests/lang/version.

## Update
- Arches compile had 11 errors (QuadData, Java 21 list methods); adapted (a953897ba). NOT verified: compile bpwlvv5y2 still running.

## Update
- Main sources compile after the curved-quad fix; one gametest syntax error fixed (dc20d6470). NOT verified: compile bwejs6siz still running.

## Update
- Arches/moldings compile verified (bwejs6siz: exit 0, 0 errors).
- Banners ported, item renderer reads camo from BlockEntityTag NBT (1fe2d6e47). NOT verified: compile blc6noum5 still running.
- Lead is now local_1752dd60-174c-4d39-9c78-d95edc874895.
- Open: pillar/brace, quickTest, 1.1.1-1.1.6 fixes, tests/lang/version.

## Update
- Fixed misplaced banner registrations (172b41097). NOT verified: compile bnylpk2pp still running.

## Update
- Banner renderer/BE adapted to 1.20.1 (ffccce328). NOT verified: compile still running.

## Update
- Removed the Jade override from the banner block (be9a7eeed). NOT verified: compile bf18ir5vt still running.

## Update
- First quickTest: client crashed (banner item renderer registered per block), barrel had 36 slots; both fixed (3d9a5ddf2). 26 optional occlusion fails were the known list: "Skipped 0" (mod init order, pre-existing skip code). Rerun running, NOT verified.

## Update
- quickTest run 2: GAMETEST PASS 887/887; CLIENT FAIL from 4 advancement parse errors (item predicate format). Fixed; run 3 (b93442t34) still running, NOT verified.

## Update
- quickTest run 3 (up to banners): GAMETEST PASS 887/887, CLIENT PASS.
- Pillar and brace ported (4b8af52a8). NOT verified: compile b0zpj62em still running.

## Update
- First pillar/brace apply only added the skip predicate (ShowcaseScenes.java absent); reapplied (58c9f76cf). NOT verified: compile bx9hmz62j still running.

## Stopped at the context limit
- Pillar/brace compile (bx9hmz62j): exit 1 7 (exit 0 and 0 errors = compiles).
- Done: merge, steps 1-5 of the brief; quickTest green up to the banners (887/887, client PASS). Pillar/brace not yet in a test run.
- Left: brief step 6 (1.1.1-1.1.6 fixes of mc/1.21.1), step 7 (gametests, lang incl. tag framedblocks_fabric:disable_intangible, loot/recipes/tags check, mod_version=1.1.6+mc1.20.1), final quickTest incl. -Pcompat_runtime=sodium, skip predicate zero-diff check, list of missing BlockTypes.
- Note: quickTest can fail randomly: the known-failing-test skip sometimes skips 0 (mod init order in dev).
- Tooling: session scratchpad s/step.sh (EXCL= for files absent on 1.20.1, check that nothing is silently skipped), adv.js fixes advancement item predicates.
- No background tasks of this worker are running.

## Last compile
- After the pillar/brace adaptation (8bf6ab264): exit 0 0 . exit 0 = compiles.
