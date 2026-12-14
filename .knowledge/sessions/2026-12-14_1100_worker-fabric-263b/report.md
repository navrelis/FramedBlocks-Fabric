# fabric-263b: 26.1 client half
## Waiting for fabric-262's access widener/build commit (nothing compiled yet, all UNVERIFIED)
Branch claude/busy-lederberg-1a7844 (fast-forwarded to c7b12262f, commits 13d9dcdf9, 84d5e2212).
Done by reading: FBClient conflicts; camo/dynamic tints via Fabric BlockColorRegistry + ClientBlockEffects.TINTS_FACTORY
(no emitQuads change needed); ghost renderer with level context; item model via layer.emitter(); fluid tints via vanilla
FluidModel.tintSource(); LevelRenderEvents bridge; fluid overlay mixin (FluidRenderer); neoforged imports in my folders gone.
Left: compile errors (GuiGraphics rename, FabricBlockModelRenderer in DoubleBlockPartDebugRenderer,
MixinIndigoBlockRenderInfo, others), clienttest.
## Open points
- DiagonalBlocksCompat (common, fabric-262): register colors with BlockColorRegistry.register(ClientBlockEffects.TINTS_FACTORY, block).
- Also edited outside my folder list: common/data/camo/fluid/FluidCamoContentClientHandler (client tint code).
- Dropped force_solid pipeline modifier (no Fabric counterpart): block preview in GUI may show camo transparency.
- Ghost block now uses upstream's single buffer instead of one per render layer.

## Stopped at the limit (2026-12-14T09:01:12.953Z)

Reason: early | branch claude/busy-lederberg-1a7844 | context 280,849 tokens

**Git status**

clean

**Last commits**

```
a3ea8d599 WIP 26.1 client: fix compile errors (fluid model, mixins, tints, collectParts)
126ca4ec7 Merge commit '89046f084' into claude/busy-lederberg-1a7844
89046f084 26.1: access widener, injected interfaces, mixin configs, mod version 1.1.6+mc26.1
ecebe90cb fabric-263b report: client half, waiting for the build
84d5e2212 WIP 26.1 client: fluid overlay mixin, render layers, key mappings, unused fluid helpers
```

**Diff stat**

no changes

**Progress**

1/3, about 6 calls left

### Done

- The port above, plus merge of fabric-262's setup 89046f084 and commit a3ea8d599: FluidCubeModel bakes quads directly (FaceBakery), FaceCullingHooks and the Indigo mixin (now AltModelBlockRendererImpl.shouldCullFace), ModelHelper calls, BlockModelResolver, small renames.
- One compile ran (before most fixes): 408 error lines, client and common together. The fixes since are UNVERIFIED; no recompile.

### Left

- AW entries requested from fabric-262, not confirmed: GuiGraphicsExtractor guiRenderState, scissorStack, class ScissorStack, ScissorStack.peek (needed by FramedSignScreen, BlockPreviewTooltipComponent).
- Not yet fixed: BlockInteractOverlayLayer (render -> extractRenderState); BlockInteractOverlayWrapper (GuiGraphics import, player at :120, renderDetailed args); SpinningItemPictureInPictureRenderer (submitNodeCollector, featureRenderDispatcher fields); FramedTankRenderer/TankItemRenderer (ItemBlockRenderTypes -> fluidModel.layer()); FramedFlowerPotGeometry:20 import; TargetColor import in TargetGhostRenderBehaviour (common side).
- Recompile: `bash F:/wt/fb-gradle.sh compileJava -q --init-script F:/wt/f263b-maxerr.gradle`, then `bash F:/wt/f263b-err.sh` (reads F:/wt/f263b-build.log). The init script excludes DiagonalBlocksCompat.java (conflict markers, fabric-262's file); remove that once resolved.
- AccessorModelManager/DefaultedAccessorModelManager are now unused (mixin json is fabric-262's). BARE_MODEL fluid registrations in FBClient are now unused.
- clienttest sources not touched; runtime untested.

### State of the files

Everything committed on claude/busy-lederberg-1a7844; the tree does not compile. No background tasks running.
