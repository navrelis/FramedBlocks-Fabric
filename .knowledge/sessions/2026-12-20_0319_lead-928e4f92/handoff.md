# Handoff: FramedBlocksFabric lead #5: resume ports, release

Written 2026-12-20T02:19:33.001Z | branch mc/1.21.1 | last commit 46fe5888d S25: block sync done for all green versions | context 246,454 tokens

## Facts (written by Handoffer, do not edit)

**Git status**

```
 M handoff-2026-10-19-8a25e915.md
?? .knowledge/sessions/2026-12-14_1103_lead-1d9da47f/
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
46fe5888d S25: block sync done for all green versions
04a840da2 S25: 26.2 uploaded
9afb5377f Docs: description, template, listing and README for 2.0.0 on 1.20.6 to 26.2
032c639ab S25: 2.0.0 uploaded for 1.21.1, 1.20.6, 1.21.3
ffdc90ec0 Release 2.0.0+mc1.21.1: version, 1.21.1-only range, store texts
```

**Diff stat**

```
 handoff-2026-10-19-8a25e915.md | 5 ++---
 1 file changed, 2 insertions(+), 3 deletions(-)
```

**Team**

| name | stage | tokens | branch | progress |
|------|-------|--------|--------|----------|
| s1201 | retired | 313,352 | - | 6/6, about 1 calls left |
| sync-119 | idle | 152,718 | - | 2/2 |
| f262 | idle | 142,879 | - | 3/4 |
| lic | cleaned | 172,553 | - | 4/4 |
| sync-26 | idle | 276,275 | - | 2/2, about 1 calls left |
| f264 | idle | 99,268 | - | 1/3 |
| f1192 | idle | 212,719 | - | 2/6 |
| sync-120 | idle | 130,704 | - | 2/2 |
| f1214 | idle | 126,158 | - | - |
| sync-new | idle | 285,011 | - | 2/2, about 2 calls left |
| rel | idle | 212,741 | - | - |
| f263 | idle | 148,996 | - | 1/3 |
| f1204 | idle | 91,234 | - | 4/4 |
| f1215 | idle | 110,667 | - | - |
| f1218 | idle | 98,097 | - | 1/3 |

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
… and 44 more

**Progress of this session**

not available

## 1. Goal

The user wants the Fabric versions that work released on CurseForge (project 1744977) as `2.0.0+mc<ver>`, each with the full 1.21.1 block set and with LGPL-3.0 followed on GitHub and CurseForge. The upstream author (XFactHD) declined any involvement: credit him, never imply he takes part or endorses the port. The 8 unfinished ports are PAUSED by the user ("stop them for now, work on the ones that already work and upload"). Board: `.knowledge/plan.md` "Session 25"; requirements S25 in `requirements.md`.

## 2. In progress when stopped

Nothing is running. No worker has a task in flight. The uncommitted files in Facts predate this session (old handoff files, an untracked older lead folder, `docs/curseforge/dist/curseforge-description.md`); none belong to S25 work. Old worktree `.claude/worktrees/fervent-newton-e50273` (on mc/1.20.4) has an unrelated local `build.gradle` change; leave it.

## 3. Done since the last handoff (verified / unverified)

- LGPL audit (worker lic) merged into mc/1.21.1 (d6cf8f763): license files in every jar, XFactHD credited only as original author, non-endorsement lines, tags. Verified by diff and jar listing. Pushed.
- Tags for the released files pushed (1.0.0..1.0.3+mc1.20.1, 1.0.1, 1.1.0..1.1.6+mc1.21.1). No tag for the 1.21.1 1.0.0 file, because its commit is unknown.
- **Uploaded 2.0.0 (verified, uploader output):** 1.21.1 file 10456837, 1.20.6 10456839, 1.21.3 10456841, 26.2 10457035. Tags `2.0.0+mc<ver>` pushed for those plus 26.1. Changelogs in `F:/Coding/CurseForgeUpload/local/changelog-framedblocks-fabric-2.0.0+mc<ver>.md`; plans in `local/curseforge-plan-1744977-2.0.0+mc<ver>.json`.
- **26.1 2.0.0:** built, tagged, merged to mc/26.1 (f4e4278d9), plan resolved, NOT uploaded. Jar at `F:/Coding/FramedBlocksFabric/.claude/worktrees/recursing-greider-67a914/build/libs/FramedBlocksFabric-2.0.0+mc26.1.jar`.
- Block sync merged and pushed (each gate green per worker report, diffs fast-forward checked): 26.1 and 26.2 have 271 types. 1.21.11 and 1.21.10 have 269 (no floor/wall board). 1.20.1, 1.20.2, 1.20.4, 1.19.4 and 1.19.3 have 264. Lead reran 1.20.1 Sodium quickTest: 961/961, CLIENT PASS.
- 1.20.4 port finished (mc/1.20.4, range 1.20.4 only) and 26.2 port finished (mc/26.2). Both gates are green per report, and both are pushed.
- Docs for 2.0.0 multi-version merged (9afb5377f): `docs/curseforge/dist/curseforge-description-final.md`, summary, listing, README. Not pasted on CurseForge.

## 4. Open work, in order

1. **User answer needed:** upload 26.1 with CF tags 26.1, 26.1.1, 26.1.2 (jar range >=26.1 <=26.1.2), or only 26.1.2. Earlier files used one MC tag each. Then `pwsh curseforge-upload.ps1 -Upload -Yes -ProjectId 1744977 -Plan local\curseforge-plan-1744977-2.0.0+mc26.1.json` (edit the plan first if only one tag).
2. **User answer needed:** add the missing blocks first (rows BOARDS, T1201 in plan.md), or release 1.21.11, 1.21.10, 1.20.1, 1.20.2, 1.20.4, 1.19.4 and 1.19.3 as they are.
   - BOARDS: one Sonnet worker adds `framed_floor_board` and `framed_wall_board` on a branch from mc/1.21.11 (source 26.1 cb8180fad or mc/1.21.1, pattern c62660f65), runs the gate, then merges into a branch from mc/1.21.10 and runs the gate. Target: 271 types.
   - T1201: one Sonnet worker ports FRAMED_TANK, FRAMED_HOPPER and FRAMED_STACKED_CORNER_SLOPE_EDGE to mc/1.20.1 (see `.knowledge/sessions/2026-12-20_0140_worker-s1201/report.md`), then merges into 1.20.2, 1.20.4, 1.19.4 and 1.19.3. Can run in parallel with BOARDS.
3. Release pass via worker `rel` (local_ff75eb12-6fab-41cf-a3ef-52284953bee5, has the context, ~213k tokens, maybe a fresh worker instead): lic carry-over per `.knowledge/sessions/2026-12-19_2340_worker-lic/handover.md`, `mod_version=2.0.0+mc<ver>`, changelog, assemble, jar checks, quickTest. Then the lead tags, pushes and uploads with the `curseforge-upload` skill (display name = file name with `.jar`, no relations, one MC tag per file).
4. Final report `report.md` in `.knowledge/sessions/2026-12-19_2326_lead-resume-ports/` (folder exists, empty).
5. Paused ports (resume only on the user's word): 1.21.4 (claude/xenodochial-gagarin-c01587 123e7e918), 1.21.8 (claude/affectionate-brahmagupta-1be6eb 9b892ae55), 26.3 (claude/vibrant-mayer-10c5c5 89f489e87), 1.19.2 (claude/goofy-aryabhata-f30a94 096e5d6c5), 1.21.5 (claude/determined-goodall-b87a33 1b6d2fae9, does not compile), 26.4 (change list bace56114). Each has a state report in its worker folder.

## 5. Known problems

- The `beacon_beam_through_framed_glass` client check is flaky on all versions (fails once, passes on rerun).
- New block types are not checked in game on any synced version. Floor/wall board item models on 26.1 may look wrong (sync-26 report).
- 1.20.x and 1.19.x: 26 optional gametests fail on Indigo (961/987), same as 1.20.1 before. Cause not checked.
- s1201 saw a dedicated server crash once with an old client toml ("Cannot load class HudRenderCallback", ClientConfig nested enum). Not reproduced with fresh configs.
- Card pictures on CurseForge still show 1.21.1 (only the alt text is updated).
- Handoffer `cleanup` refuses workers merged into other mc/* branches ("not merged into mc/1.21.1"). Worktrees of f1204, s1201, sync-26, sync-new, sync-120, sync-119 and lic remain (sessions archived). List them in the report; don't remove by hand.
- User must do on CurseForge: paste the description and summary, add the Issues link, archive old 1.1.x/1.0.x files once 2.0.0 is up. GitHub About text: all versions + "not affiliated".

## 6. Decisions not yet in decisions.md

- 26.1/26.2 CF Java tag is Java 25 (per rel; 26.x needs Java 25).
- Lead uploaded 26.2 but held 26.1 because its 3 MC tags break the one-tag convention (skill rule: ask on any difference).

## 7. How to resume

1. Run `node "C:/Users/nikol/.claude/handoffer/cli.js" team`; archive old leads it lists.
2. Read `.knowledge/plan.md` Session 25 and this file. Check that `git log -1 origin/mc/<ver>` matches the hashes above.
3. Ask the user the two questions in section 4 (26.1 tags; missing blocks or release as is).
4. Start BOARDS and T1201 workers in that user turn if wanted (sessions start only in a user turn), plus a release worker.
5. Credentials: the CurseForge token is in `F:/Coding/CurseForgeUpload/local/` (the tool reads it; never open it).

### Task text for the next session

Continue the work described in the handoff file at F:\Coding\FramedBlocksFabric\.knowledge\sessions\2026-12-20_0319_lead-928e4f92\handoff.md. Read it fully, check it against the repo state first, then continue with section 4.

## Start of the next lead (written by Handoffer)

No new session was opened for this handoff: the prompt cache of the old lead was about to expire while the user was away. The user starts the next lead in a new session with `/lead F:\Coding\FramedBlocksFabric\.knowledge\sessions\2026-12-20_0319_lead-928e4f92\handoff.md`. If that is you, do this first:

1. Name this session now: run node "C:/Users/nikol/.claude/handoffer/cli.js" lead-name, then call set_session_title with session_id "self" and the printed name, a colon and a 2 to 4 word topic. Then retire the session you replace, local_a7afa434-173d-4748-814e-78d4e5eac51b: read its title with get_session, set its title to "(old) " plus that title unless it already starts with "(old)", and run node "C:/Users/nikol/.claude/handoffer/cli.js" old-lead local_a7afa434-173d-4748-814e-78d4e5eac51b. Archive it with archive_session only if that command prints "archive". The user allows this in every session. If it prints "keep", leave it; the team command lists it once it can go.
2. Run node "C:/Users/nikol/.claude/handoffer/cli.js" team --take local_a7afa434-173d-4748-814e-78d4e5eac51b: this session becomes the lead of team local_a7afa434-173d-4748-814e-78d4e5eac51b and Handoffer tells each worker its new lead. Then run node "C:/Users/nikol/.claude/handoffer/cli.js" team and read any new worker reports. If the take is refused because the old lead is not archived, the user wrote in the old lead again after this handoff and it is still the lead: tell the user that and wait.
3. Continue from section 7 of this file.
