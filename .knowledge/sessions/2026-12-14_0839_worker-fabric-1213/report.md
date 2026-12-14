## Stopped at the limit (2026-12-14T07:39:18.354Z)

Reason: early | branch mc/1.21.3 | context 275,812 tokens

**Git status**

clean

**Last commits**

```
c07172d6d 1.21.3: gametest sources compile, face hiding hooks moved to the callers of shouldRenderFace
700e8c72b 1.21.3 step 3: client code compiles (GUI, models, quad capture, frame graph leftovers)
b8f53a4a9 1.21.3 step 2 (wip): adapt common code to 1.21.2/1.21.3 APIs
49b11ac6b 1.21.3 step 1: build setup, remove JEI and EMI integrations
3aea56093 New mod icon, v1.1.6+mc1.21.1
```

**Diff stat**

no changes

**Progress**

3/7, about 40 calls left

### Done

- Step 1: gradle.properties (MC 1.21.3, FAPI 0.114.1, Parchment 1.21.3 2024.12.07 exists, forgecfg 21.3.5, REI 17.0.807, Jade 16.0.4, Sodium 0.6.13, Athena 4.1.1), JEI/EMI code, entrypoints and `jei_camo` serializer removed. `mod_version` and `fabric.mod.json` range `>=1.21.2 <=1.21.3` already set.
- Steps 2 and 3: `compileJava` BUILD SUCCESSFUL (0 errors). `compileGametestJava` BUILD SUCCESSFUL after that. Nothing has been run.
- Lead was told at 700e8c72b that the 1.21.4 port can start. c07172d6d is newer and matters for it too (face hiding).

### Left

- Guide (from the lead): use `git show ba56c148e -- <path>` first, the author's pure 1.21.1 → 1.21.3 step on upstream/1.21.3; the full branch diff also holds unrelated features. Steps 1-3 were ported against the full diff.

- Step 4 resources: not looked at. Recipe JSON format (ingredients as strings / `#tag`, no `{"item":..}`), datagen output in `src/generated`, tags, models. Any `jei_camo` data would now fail (none found in `src`).
- Step 5: merge `mc/1.21.1` if test-speed landed, `assemble`, server "Done", gametests. Step 6: client smoke test (Indigo, `-Pcompat_runtime=sodium`). Step 7: 1.21.2 server start with the same jar (version and range already set).
- Unverified runtime risks: all mixins (none checked for targets); new ones `MixinBlockFaceHiding` (ModelBlockRenderer), `MixinIndigoFaceHiding`, `AccessorModelBakerImpl` (`field_40571`), `MixinSerializableChunkData`; `AccessorModelBakery` now `topModels`; Sodium mixins untouched; `MixinClientPacketListener` removed, saw recipes now sync via `ClientboundFramingSawRecipesPayload`.
- Open points: `ExtendedBakedQuad` passes `lightEmission` 0 (camo models' `light_emission` is dropped); `DevMixinLevelRenderer` removed, debug renderers run on `WorldRenderEvents.AFTER_ENTITIES` without the forced outline post effect (dev only); `FramingSawRecipe.placementInfo` is NOT_PLACEABLE, no recipe displays; GUI changes (blit, sign screen, tooltip) need a visual check; `ShapeRotationRecipe` kept (upstream removed it); Amendments has no 1.21.3 build, compileOnly stays on the old one; README/listing texts may still mention JEI/EMI for this branch.

### State of the files

All committed on `mc/1.21.3` (checked out in this worktree, not merged, not pushed). No background tasks were started. Temporary port scripts are only in the session scratchpad.
