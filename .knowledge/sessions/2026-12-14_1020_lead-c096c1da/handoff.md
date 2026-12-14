# Handoff: FramedBlocksFabric lead #3: port all versions

Written 2026-12-14T09:20:52.401Z | branch mc/1.21.1 | last commit a98d0ddf0 S24: 1.20.6 done | context 300,012 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
 M handoff-2026-10-19-8a25e915.md
?? docs/curseforge/dist/curseforge-description.md
?? handoff-2026-10-19-0f0ef77c.md
?? handoff-2026-10-19-18a47a03.md
?? handoff-2026-10-19-2c5466b7.md
?? handoff-2026-10-19-5c903302-b.md
?? handoff-2026-10-19-9bf4dc3a.md
?? handoff-2026-10-19-dd5e648e.md
?? handoff-2026-10-19-e7e3e1.md
?? handoff-2026-10-19-old-fabric.md
```

**Last commits**

```
a98d0ddf0 S24: 1.20.6 done
e5f9407ae S24: 1.21.11 tests green
5ae3b5996 S24: 26.1 client half compiles
1234e8390 S24: 26.1 client half goes to fabric-264
612c5abc0 S24: 1.19.3 compiles, 1.19.2 started
```

**Diff stat**

```
 handoff-2026-10-19-8a25e915.md | 5 ++---
 1 file changed, 2 insertions(+), 3 deletions(-)
```

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| fabric-263b | retired | 280,849 | - | 1/3, about 6 calls left |
| fabric-1213b | idle | 172,531 | - | 3/5 |
| fabric-1215 | idle | 60,557 | - | - |
| fabric-262 | working | 214,042 | - | 2/3 |
| fabric-1214 | working | 221,116 | - | 2/6 |
| fabric-1218 | working | 103,073 | - | - |
| fabric-1213 | retired | 275,812 | - | 3/7, about 40 calls left |
| fabric-1192 | working | 170,682 | - | 1/5 |
| fabric-12110 | working | 223,658 | - | 4/4 |
| fabric-261 | retired | 294,710 | - | 0/6, about 250 calls left |
| fabric-1202 | idle | 235,556 | - | 6/6 |
| shapes-1201 | retired | 278,210 | - | 2/11, about 8 calls left |
| shapes-1201c | idle | 59,046 | - | - |
| sync-old | idle | 58,964 | - | - |
| fabric-1204 | idle | 99,999 | - | 1/5 |
| fabric-1206 | idle | 268,017 | - | 6/6 |
| fabric-12111 | retired | 280,501 | - | 0/5, about 80 calls left |
| fabric-263 | retired | 300,118 | - | 1/6, about 250 calls left |
| fabric-264 | working | 103,304 | - | 1/3 |
| fabric-1194 | idle | 286,145 | - | 6/6, about 2 calls left |
| shapes-1201b | idle | 189,007 | - | 3/9 |
| fabric-1193 | working | 212,875 | - | 3/4 |
| fabric-12111b | idle | 118,798 | - | 2/5 |
| test-speed | cleaned | 192,891 | - | 6/6 |

**Open plan rows**

| H3, H5 | Lazy beacon occlusion, ItemHandlerStorage toStack hoist | Skipped: benefit unmeasured/negligible, H5 dupe-sensitive | - | - | skipped |
| 1.21.11 | upstream/1.21.11 8c38a156c (11.0.0 WIP) | mc/1.21.11 | F:/wt/m12111 | 21 | 0.141.6+1.21.11 | FRAPI rewritten (FabricBlockStateModel), FCAP 21.11.1 v5 API, no EMI; Beta |
| 26.3 | upstream/26.3 6b0aa6303 (12.0.0 dev) + merge mc/1.21.11 | mc/26.3 | F:/wt/m263 | 25 | 0.163.0+26.3 | unobfuscated, plugin fabric-loom, FRAPI pkg renderer.v1, FCAP 26.3.1; Beta |
| 1.20.1 | upstream/1.20 5dc540401 (9.4.3) | mc/1.20.1 | F:/wt/m1201 | 17 | 0.92.12+1.20.1 | FRAPI FabricBakedModel, model-loading-api-v1, PacketByteBuf networking, FCAP 8.0.3 (ForgeConfigSpec) |
| 1.19.2 | upstream/1.19.x f2962c3b7 (6.8.6) | mc/1.19.2 | F:/wt/m1192 | 17 | 0.77.0+1.19.2 | models-v0, rendering-data-attachment, FCAP 4.2.11; JEI only |
| 1.18.2 | upstream/1.18.x 8c361d427 (5.11.5) | mc/1.18.2 | F:/wt/m1182 | 17 | 0.77.0+1.18.2 | as 1.19.2, FCAP 3.2.4; JEI only |
| 1.16.5 | upstream/1.16.x 557ff653b (2.16.3) | mc/1.16.5 | F:/wt/m1165 | 8 | 0.42.0+1.16 | no gametest API, FCAP 1.0.2 (Modrinth maven), core only |
| M | Port map: NeoForge/Forge API surface of the upstream branch, matching solution in mc/1.21.1, MC/Fabric API deltas, task split -> `docs/port/map.md` | Report covers every non-vanilla import package with file counts and a Fabric target | Sonnet long |
| A | Build setup, mod id rename, identity files (license, README, icon) | Loom build reaches Java compilation | Sonnet long |
| B | Rendering core on that version's FRAPI | Model/camo rendering compiles against platform types | Opus long (precision override, as B1) |
| C | Platform layer, registration, configs, networking, BE sync, storage, hooks, light | No Forge/NeoForge imports left outside client | Sonnet long (split as the map says; light to Opus if per-position light exists) |
| E | Client wiring + compat | Client compiles | Sonnet long |
| F | Compile fix, server + client run, game tests, client smoke test | Build green, tests green, server Done, client PASS | Sonnet + lead |
| R | Version `1.0.0+mc<ver>`, CurseForge upload, push | Uploaded, branch pushed | Sonnet short + lead |
| N-B1 | 1.21.11 rendering core (precision override) | N-0B | Opus long | open (interrupted again at session 14 handoff; partial uncommitted work in F:/wt/nb1) |
| N-C5 | 1.21.11 light (precision override) | N-0B | Opus long | open (interrupted at session 14 handoff, nothing on disk; restart in F:/wt/nc5) |
| N-C1 | 1.21.11 registration/lifecycle, MixinSystemReport; done = dev server Done | N-0B | Sonnet long | open (interrupted at session 14 handoff, tiny partial incl. temp file TempMixinRailCtor; restart in F:/wt/nc1) |
| N-C2..C4, N-B2, N-B3, N-E1/E2, N-K, N-T, N-F, N-R | 1.21.11 lanes per map.md section 8 (B1, C5 Opus precision overrides) | N-0B | see map | open |
| O-C4a | 1.20.1 non-light/non-render mixins + BlockHooks + plant design + docs/port/hooks-contract.md (C4b implements the IFramedBlock side) | O-C1 | Sonnet long | open (interrupted at session 14 handoff; o-c4a fast-forwarded to 4cd357ce3, partial uncommitted work in F:/wt/oc4a) |
| O-C4b, O-N, O-L, O-E1..E3, O-T1, O-F1..F3, O-R | 1.20.1 tasks per map.md section 9 (L Opus short) | O-A | see map | open |
| P-M, S-M, V-M | port maps 1.19.2 (P, F:/wt/m1192), 1.18.2 (S, F:/wt/m1182), 1.16.5 (V, F:/wt/m1165); worktrees created session 12 | O-A (reuse 1.20.1 solutions) | Sonnet long each | open |
| W-M | 26.3 port map + worktree F:/wt/m263 (merge mc/1.21.11) | N-F | Sonnet long | open |
| S-F | Merge all, full build + gametests + server Done + client smoke, manual checklist | all | Sonnet + lead | open |
| S-R | Version 1.1.0+mc1.21.1, CurseForge upload, merge into mc/1.21.1, push | S-F | lead | open |
| Q1 | DONE a470eaac5: S23-N12111 lead build + commit (shapes batches 2+3 on NeoForge 1.21.11) | F:/wt/nf12111 | `gradlew --no-daemon build` green, 85 files committed, hash on new-fabric + forge boards | lead |
… and 36 more

**Progress of this session**

4/19, about 300 calls left

## 1. Goal

User task (2026-12-14, original words): "I need you to port FramedBlocks Fabric to all versions from 1.19.x to 26.4 for Fabric. use as many workers for sonnet and opus as you need and please do it as fast as possible. also the current auto test is very slow and bad. you need to make it faster and dont test after every single little change. trust your capabilities and test after major changes and fix if you found any issues there"

Success: one branch `mc/<ver>` per code group, each with `assemble` green, gametests green, dedicated server "Done", client smoke test PASS (Indigo and Sodium), the full 1.21.1 block set where Minecraft allows it, version `1.1.6+mc<ver>`, merged and pushed to `origin`. Then listing texts, README and the final report. Defaults and scope: `requirements.md` "Session 24". Board: `plan.md` "Session 24" (the older plan rows in the Facts are history, ignore them).

## 2. In progress when stopped

Workers keep running. Their work is in worktrees under `F:/Coding/FramedBlocksFabric/.claude/worktrees/`; run `team` for the current state. "idle" often means waiting for a background Gradle run. All are Sonnet.
- **fabric-12111b** (local_c9360ca2-ae63-45db-9c9a-f9f45fd3e74d): 1.21.11. Steps 1-2 done (5445a389d = mc/1.21.11, pushed). Now step 3: 14 missing shapes from `refs/backup/mc-1.21.11-neoforge`; then step 4 fixes 1.1.1 to 1.1.6 and Fabric API 0.141.7; step 5 final tests. 1.21.10, 1.21.8, 1.21.5 and 26.x need the shapes by merge.
- **fabric-12110** (local_6a8eaee3-697d-49b2-ba98-262544c4caa4, about 224k tokens): 1.21.10 on branch claude/lucid-sinoussi-558b3a. Compiles, server Done, saw screen crash fixed (4deb87355). Last task sent: merge mc/1.21.11 at 5445a389d, `quickTest`, Sodium run, server start on 1.21.9, report the hash. The facts show 4/4, so its report may already be on the way.
- **fabric-1218** (local_07b1449a-8c27-48ef-99fc-91302f9a0bc5): 1.21.8, began with 273 compile errors. Reports when the client compiles; then start fabric-1215.
- **fabric-1215** (local_276ff13f-a4ef-4e5e-9aa0-0971a6f3b488, fresh): 1.21.5, WAITING for the start commit from 1.21.8.
- **fabric-1213b** (local_606f3152-c506-4c83-94de-ca2c72d01915): 1.21.3, 3/5: resources committed (dae037520), then server, gametests, client. Reports when green; 1.21.4 then merges it.
- **fabric-1214** (local_efc1436a-a741-4383-942b-03e0fe58b6d1, about 221k): 1.21.4, 2/6, needs the merge of 1.21.3 when green. Probably needs a successor.
- **fabric-1204** (local_42120ffa-7231-4013-94bb-eb44056359cd): 1.20.4 on mc/1.20.4, 1/5 (9b21da625).
- **fabric-1193** (local_04512895-b7af-4b7c-b48b-a69fe6385686, about 213k): 1.19.3 on mc/1.19.3, compiles at c8f651b56, 3/4, tests next.
- **fabric-1192** (local_cc80b055-6b2a-4230-81ba-e7ff6d35a82a, about 171k): 1.19.2, started from c8f651b56, 1/5.
- **shapes-1201b** (local_14ac1f9b-0b16-4946-9e93-0ed52e4baaa0, about 189k): 1.20.1 shapes, 3/9, started from branch mc/1.20.1-shapes (3ee1b94e9), works on claude/vibrant-lalande-8c9abe.
- **shapes-1201c** (local_b6b3ee84-50c6-4dd5-8d74-526e00e4e077, fresh): WAITING, gets the remaining 30 or so block types after shapes-1201b.
- **sync-old** (local_05737018-8a9b-4611-8f4c-c096a5de2b47, fresh): WAITING, merges the finished shapes from mc/1.20.1 into 1.20.2 and 1.19.4, then 1.20.4, 1.19.3, 1.19.2.
- **26.1** (branch mc/26.1 = c7b12262f, does not compile): **fabric-262** (local_6b4d27d5-9839-4624-afa8-3bcf0e168926, about 214k) owns the common half and later the dedicated server. **fabric-264** (local_601f6836-947a-49bf-8951-8a68cd44f389, about 103k) owns the client half: 0 compile errors in the client folders at 1f5414807 (branch claude/fabric-264-client-261). It was asked to take about half of the 318 remaining common errors from fabric-262, then the client start and `runClientTest`. Their session titles say 26.2 and 26.4; the task is 26.1.

Uncommitted files in the Facts: old handoff files and `curseforge-description.md` from October, not from this session. Leave them.

## 3. Done since the last handoff (verified / unverified)

Verified by me (diff read in the parts named, block ranges or pushes checked; test results are the workers' own output, I re-ran nothing):
- Fast tests: `quickTest`, build.gradle diff read, merged into mc/1.21.1 (83846074b) and mc/1.20.1 (2bb04fbb0), both pushed. Worker's numbers: gametests 3m19s to 52 s, client test 5m26s to 1m22s of Gradle time.
- 1.20.6: mc/1.20.6 0395a2403, pushed. Worker: 1002 gametests, client PASS, full 1.21.1 block set, release jar started on a production server. Mixin and platform diff read.
- 1.20.2: mc/1.20.2 fada285bc, pushed. Worker: 797 gametests, client PASS with Indigo and Sodium. Block set of 1.20.1 only. Most of the main diff read.
- 1.19.4: mc/1.19.4 03834a0f7, pushed. Worker: 823 gametests, client PASS. Block set of 1.20.1 only; `quickTest` (2bb04fbb0) not merged. Mixin diff read.
- 1.21.11: mc/1.21.11 5445a389d, pushed. Worker: gametests and client green with Indigo and Sodium; 14 shapes missing.
- `F:/wt/fb-gradle.sh`: 5 Gradle slots, 2 client slots, starts only with 10 GB of free memory. The user approved replacing the old limit of 8 Java processes.

Unverified (claimed, or compile only): 1.21.10 server Done and saw fix, 1.21.3, 1.21.4, 1.21.8, 1.19.3, 1.19.2, 1.20.4, 1.20.1 shapes, 26.1 client half.
My work is committed on mc/1.21.1; e5f9407ae is pushed, a98d0ddf0 (plan update) is not.

## 4. Open work, in order

Rows in `plan.md` "Session 24". Model Sonnet unless noted.
1. For each worker report: review, fast-forward `mc/<ver>` to the reviewed commit, push, update `plan.md`, message the next worker in the chain.
2. Chains, all can run in parallel:
   - 1.21.8 compiles -> message fabric-1215 with the hash.
   - 1.21.3 green -> tell fabric-1214 to merge it.
   - 1.21.11 shapes and fixes done -> merge into 1.21.10, then 1.21.8, then 1.21.5, and into 26.1.
   - shapes-1201b done -> fast-forward mc/1.20.1, start shapes-1201c with the hash, then sync-old for 1.20.2, 1.19.4, 1.20.4, 1.19.3, 1.19.2.
3. 26.1 compiles and runs -> 26.2 (guide commit 46200d175), 26.3 (1f18a0e39), 26.4 (20ec9e6b1), step by step from our own code, no upstream merge. Versions: 26.2 Fabric API 0.161.2, FCAP 26.2.1, JEI 30.48.0.244, Jade 26.2.11; 26.3 Fabric API 0.169.4+26.3, FCAP 26.3.1, JEI 31.25.0.136, Jade 26.3.5; 26.4 Fabric API 0.169.4+26.4, FCAP 26.4.2, JEI 32.3.0.7, Jade 26.4.1; Sodium 0.9.4 for all. Branches mc/26.2, mc/26.3 and mc/26.4 are stale copies of 1.21.11 (0e80af661): move them to the real base first. They have no worker left.
4. Before the final report: start each release jar on a production server (steps at the end of `.knowledge/sessions/*_worker-fabric-1206/report.md` on mc/1.20.6), the remapped-jar check from the `project.md` conventions for versions below 26.1, and a manual checklist (sign editor, saw and storage screens, overlays, sign text, recipe viewers).
5. REL: versions table in `README.md`, `docs/listing`, `docs/curseforge` (Haiku); update `project.md` (its branch table lists only 1.21.1 and 1.20.1); `report.md` in `.knowledge/sessions/2026-12-14_1200_lead-all-versions/`; clean-up of workers and helper branches.
CurseForge and Modrinth uploads only after an explicit yes from the user; not asked yet.

## 5. Known problems

- New sessions can only be started in a turn the user begins; worker messages do not count ("Start sessions only on the user's own words"). In such a turn, start every worker you can foresee, also waiting ones.
- Workers stop themselves at about 275k to 300k tokens. 26.x used up two Opus and one Sonnet worker: keep briefs narrow, compiler-driven, no full logs.
- Two Gradle calls at once in one worktree store a broken compile result in the shared build cache (symptom "package ...api... does not exist"); repair with `compileJava --rerun`.
- EMI logs "Untranslated tag #framedblocks_fabric:disable_intangible", which fails the smoke test with JEI, REI, EMI and Jade loaded (seen on 1.20.2 and 1.19.4). shapes-1201b was told to add the lang entry on 1.20.1; check the other versions.
- `cleanup <worker>` refused fabric-1206: "branch mc/1.20.6 is not merged into mc/1.21.1". Expect the same for other workers that sit on a version branch. Do not remove by hand; list them in the report.
- Retired or finished, their open work is already handed on: fabric-263, fabric-261, fabric-263b, fabric-12111, fabric-1213, shapes-1201, fabric-1194, fabric-1202, fabric-1206.
- 1.20.5 is not supported (no Forge Config API Port build). Whether 1.19, 1.19.1, 1.20.3, 1.21.2, 1.21.6, 1.21.9 and 26.1 start is still to be proven by the workers.
- Integrations missing because the other mod has no build: Supplementaries and Diagonal Fences/Windows on 1.20.2, Diagonal Windows on 1.19.4, Amendments on 1.20.6. 1.20.6 also has no in-game config screen.
- Questions waiting for the user: none now; later the yes for uploads.

## 6. Decisions not yet in decisions.md

- mc/1.20.1-shapes is only a hand-over branch for shapes-1201b; delete it after the merge.
- 1.20.2 and 1.19.4 were pushed before the new shapes are in, because each state builds and passes its tests.
- fabric-264 took the 26.1 client half after fabric-263b reached its limit; fabric-262, 263b and 264 were meant for 26.2 to 26.4, so those three need new workers.

## 7. How to resume

1. Read this file, then `plan.md` from "## Session 24" to the end and the S24 lines of `decisions.md`. Run `node "C:/Users/nikol/.claude/handoffer/cli.js" team`.
2. Look for new commits: `git for-each-ref --sort=-committerdate --format='%(committerdate:format:%H:%M) %(refname:short) %(objectname:short) %(subject)' refs/heads | head -25`, and the newest `report.md` of each worker that went idle.
3. Process finished steps in the order of section 4, point 2. First candidates: fabric-12110, fabric-1193, fabric-1213b.
4. If the user began the turn (a Handoffer prompt counts), start workers at once: 26.2, 26.3 and 26.4 (waiting), and successors for 1.21.4 and 1.19.3 if those are near their limit. The worker limit of this project is 24, Opus 3. Use `start_session` with `initiation: "user_asked"`, `use_worktree: true`, `source_branch: mc/<ver>`.
5. Push mc/1.21.1.

Other state: remote `upstream` has one branch per Minecraft version; `refs/backup/*` come from `F:/Coding/_backups/FramedBlocksFabric/FramedBlocksFabric-ports-backup.bundle`; unpacked sources in `F:/wt/f263-src` (26.3, 1.21.11) and `F:/wt/f261-src` (26.1.2). The author's version-step commits are the port guides: 1.21.3 ba56c148e, 1.21.4 3c13f4d0e, 1.21.9 339ee2bac, 1.21.6 eed7e52ad (backwards for 1.21.5), 1.20.3 da9914f0d, 1.19.4 cf36d01b8 and 1.19.3 8a6188e56 (backwards), 26.1 6926a7b5a.

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\FramedBlocksFabric\.knowledge\sessions\2026-12-14_1020_lead-c096c1da\handoff.md. Read it fully, check it against the repo state first, then continue with section 4.
