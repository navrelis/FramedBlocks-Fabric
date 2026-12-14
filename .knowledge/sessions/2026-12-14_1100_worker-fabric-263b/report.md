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
