# Project: FramedBlocks Fabric (Unofficial)

Fabric port of FramedBlocks by XFactHD (LGPL-3.0-only). Mod id `framedblocks_fabric`, Java package `xfacthd.framedblocks` (unchanged from upstream). Public repo: github.com/navrelis/FramedBlocks-Fabric (remote `origin`, HTTPS). CurseForge project 1744977.

## Branches and versions
| Branch | Checkout | MC | Java | Current version |
|---|---|---|---|---|
| mc/1.21.1 | main checkout F:/Coding/FramedBlocksFabric | 1.21.1 | 21 | 2.0.0+mc1.21.1 (CurseForge) |
| mc/<version> | per-version branches on origin (1.19.2 to 26.4, 18 releases) | 1.19.2 - 26.4 | 17 / 21 / 25 | 2.0.0+mc<version> (CurseForge) |
Other port branches (1.21.11, 26.3, 1.19.2, 1.18.2, 1.16.5) and their bases: plan.md "Session 11+".
1.21.1 stack: Loom 1.15.5, Gradle 9.2.1, Loader 0.19.5, Fabric API 0.116.17+1.21.1, Mojang mappings + Parchment 2024.11.17. Port base = upstream 1.21 10.5.3 (fad36bad1) plus the upstream bug fixes up to 10.6.3 ported in session 23.

## Structure
- `src/main`: the mod. `xfacthd.framedblocks.platform.*` stands in for NeoForge types; loader hooks via mixins; rendering on the Fabric Rendering API (`ModelBridge`, `QuadCapturer`).
- `src/gametest`: server gametests (`gametest/tests/*`) and the client smoke test (`gametest/clienttest/*`, `ClientTestHarness` phases, showcase scenes).
- `src/generated`: generated resources. `tools/skippreds-codegen`: skip predicate generator (zero-diff check after shape/predicate changes).
- `docs/listing`, `docs/curseforge`: store listing texts with "Fixed in" notes per version.

## Commands (run in the branch's checkout)
- All Gradle runs go through `bash F:/wt/fb-gradle.sh <args>` (shared slots, see decisions S24).
- Build: `assemble` (no game). `quickTest` = gametests + client smoke test, about 1.5 min, two summary lines; add `-Pcompat_runtime=sodium` for Sodium. Single: `runGameTest`, `runClientTest`.
- `-Pperf=true` adds the render benchmarks, `-Pall_tests=true` the known failing occlusion tests.
- Release jar: `build/libs/FramedBlocksFabric-<version>.jar` (`assemble`).
- CurseForge: the `curseforge-upload` skill (F:/Coding/CurseForgeUpload), one MC version tag per file, display name = file name.

## Conventions
- Release tests run in a fresh worktree per version: a reused run folder fails the client test on a stale config.
- Resource rules: fewer than 8 Java processes before any Gradle/game run; shared lock file `F:/wt/.locks/fb-gradle.lock` (create before, delete after, wait while it exists); `--no-daemon`; never `gradlew --stop`.
- Push to `origin` only, never force. Commit identity is repo-local config.
- Never let one class implement two vanilla types whose methods share a mojmap name but not an intermediary name (e.g. `SimpleContainer` + `RecipeInput`): it works in dev and crashes in the remapped jar (issue #5). Check with `javap -p` on the release jar.
