# N-B3 contract: overlays, outlines, ghost block, debug renderers, fluid camo models (Fabric 1.21.11)

Paths are relative to `src/main/java/io/github/xfacthd/framedblocks/` (`…/`). Nothing here was run in game (the lead tests in the client).
State: `compileJava` + `validateAccessWidener` green, no `TODO N-B3` left in `src/`. One mixin added (`framedblocks_fabric.render.mixins.json`).

## 1. Event mapping (upstream NeoForge event -> Fabric)

Bridge class: `platform/client/event/WorldRenderBridge` (new), registered by `RenderingSetup#initWorldRendering()` (called from `FBClient#onInitializeClient`, step 7). It posts the existing plain event objects (`platform/client/event/*`) through `ModEvents`, so all subscribers (`FBClient`, `GhostBlockRenderer.init()`, `FramedBlockDebugRenderer.init()`) stay as they were. `ModEvents.post` does not stop on `isCanceled()`, so listeners registered later (the collapsible indicator) still run for cancelled events.

| Upstream event | Fabric source | Where it fires (1.21.11 `LevelRenderer`) | Subscribers (order) |
|---|---|---|---|
| `ExtractBlockOutlineRenderStateEvent` (post + cancel) | `WorldRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION` | `extractBlockOutline` RETURN (extraction phase). Only posted if vanilla created an outline state (`blockOutlineRenderState != null`, i.e. block hit, not air, inside the world border) and the hit is a `BlockHitResult`. Event data: `isInTranslucentPass` = `state.isTranslucent()`, `isHighContrast` = `state.highContrast()` | 1. `BlockOutlineRenderer`, 2. `CollapsibleBlockIndicatorRenderer` (registration order in `FBClient`, kept) |
| …`cancel` | same | `isCanceled()` and the state is still the vanilla one -> `blockOutlineRenderState = null` (no vanilla outline). If a listener replaced the state (occlusion shape debug rendering of `BlockOutlineRenderer`) the replacement is kept | |
| …custom renderers, pass of the outline state | `WorldRenderEvents.BEFORE_BLOCK_OUTLINE` | in `renderBlockOutline`, after vanilla's pass check (`state.isTranslucent() == translucentPass`), before the vanilla outline is drawn. Called with `translucentPass = state.isTranslucent()`, `PoseStack` = `context.matrices()`, buffer = `context.consumers()` (= `renderBuffers.bufferSource()`). Any renderer returning `true` -> callback returns `false` -> Fabric ends the batch and cancels the vanilla outline (this is how custom outlines replace the vanilla one) | custom renderers in the order they were added |
| …custom renderers, translucent pass of non-translucent states | `WorldRenderEvents.END_MAIN` | `INVOKE:LAST BufferSource#endBatch()` of the main pass lambda = directly after the translucent `renderBlockOutline(…, true)`. NeoForge runs the custom renderers in both passes, Fabric's `BEFORE_BLOCK_OUTLINE` only in the matching one, so the missing combination (`translucentPass == true`, state not translucent: the collapsible indicator, which only draws in the translucent pass) is run here with `translucentPass = true`; the result (suppress flag) is ignored, the buffer is flushed with `endLastBatch()` | |
| `ExtractLevelRenderStateEvent` | `WorldRenderEvents.END_EXTRACTION` | after the world border extraction, before anything is drawn | `GhostBlockRenderer#onExtractRenderState`, `FramedBlockDebugRenderer#onExtractRenderState` (order of `init()` calls in `FBClient#onInitClientRegistries`) |
| `RenderLevelStageEvent.AfterEntities` | `WorldRenderEvents.AFTER_ENTITIES` | after `OutlineBufferSource#endOutlineBatch` of the entity submission, `PoseStack` = `context.matrices()` | `FramedBlockDebugRenderer#onRenderLevelStage` |
| `RenderLevelStageEvent.AfterParticles` | **no Fabric event -> mixin** `MixinLevelRendererParticlePass` | RETURN of the particle pass lambda `LevelRenderer#method_62213`, i.e. after `ParticlesRenderState#submit`, `renderAllFeatures()` and `reset()`, with the frame graph still executing (view matrix pushed on the model view stack, same state as NeoForge's stage). `PoseStack` = fresh identity stack | `GhostBlockRenderer#onRenderLevelStage` |

Render state transport: `RenderStateData` (Fabric `RenderStateDataKey` on `LevelRenderState`, cleared by Fabric on `LevelRenderState#reset`). The bridge stores the custom outline renderers of the frame under the key `framedblocks_fabric:custom_outline_renderers`.

Why `END_MAIN`/`BEFORE_TRANSLUCENT` were not used for the ghost: both are before the particle pass, the ghost would be drawn under the particles and, with fabulous graphics, into the particles target before it gets cleared/copied; upstream renders after the particles, so the mixin keeps the order.

## 2. Mixin (javap-verified against the Loom merged jar `minecraft-merged-34084f03ab`, 1.21.11)

| Class | Target | Injection | Why |
|---|---|---|---|
| `MixinLevelRendererParticlePass` (`framedblocks_fabric.render.mixins.json`, client) | `net.minecraft.client.renderer.LevelRenderer`, `private void method_62213(Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lcom/mojang/blaze3d/resource/ResourceHandle;Lcom/mojang/blaze3d/resource/ResourceHandle;)V` (synthetic lambda of `addParticlesPass`, bootstrap method #4 `REF_invokeVirtual LevelRenderer.method_62213`, body: `setShaderFog`, optional `copyDepthFrom`, `particlesRenderState.submit`, `featureRenderDispatcher.renderAllFeatures`, `particlesRenderState.reset`) | `@Inject(method = "method_62213", at = @At("RETURN"))` + `@Shadow @Final private LevelRenderState levelRenderState` (`Lnet/minecraft/client/renderer/state/LevelRenderState;`, verified) | posts `RenderLevelStageEvent.AfterParticles`. Same lambda naming convention as Fabric API's own `LevelRendererMixin` (`method_62214`); lambda names are not remapped between named and intermediary, `defaultRequire: 1` makes a mismatch fail loudly |

Relevant vanilla signatures the bridge relies on (all verified): `extractBlockOutline(Camera, LevelRenderState)V`, `renderBlockOutline(MultiBufferSource$BufferSource, PoseStack, Z, LevelRenderState)V` (called twice: opaque and translucent pass; `BlockOutlineRenderState` has the 4-arg and the 7-arg constructor, the former, used by `BlockOutlineRenderer`, replaces NeoForge's `List.of()` argument, the 4-arg one passes `null` for the collision/occlusion/interaction shapes, which vanilla only reads for debug shape rendering).

## 3. What each part does

| Area | Implementation |
|---|---|
| Custom outlines (`BlockOutlineRenderer`, `api/render/outline/**`) | unchanged logic; the event now reaches it (see §1). `ModelBasedOutlineRenderer` already reads positions/normals through `BakedQuadHelper` (no vertex buffer involved, nothing to change). `BlockOutlineRenderer` `BlockOutlineRenderState` ctor arg: the NeoForge `List.of()` (custom renderers) does not exist, the 4-arg vanilla constructor is correct |
| Collapsible block indicator | unchanged; runs after the outline renderer, also when the event was cancelled (occlusion debug), in the translucent pass (`BEFORE_BLOCK_OUTLINE` for translucent states, `END_MAIN` otherwise) |
| Ghost block (`GhostBlockRenderer`) | extraction at `END_EXTRACTION`, render at the particle pass mixin. Single-buffer issue fixed: the model is rendered through the Fabric Renderer API (`ModelBlockRenderer.render(level, model, state, pos, poseStack, BlockVertexConsumerProvider, cull=false, seed, overlay)`, the FRAPI path of `DelegateBlockStateModel` with the fake level's render data, per-quad render layer incl. explicit colors/normals, `BakedQuadHelper` data goes through `MutableQuadView`). Quads are buffered per layer into three `BufferBuilder`s (SOLID, CUTOUT, TRANSLUCENT+TRIPWIRE) wrapped in a `GhostVertexConsumer`, drawn in that order with one draw call each through the unchanged ghost pipeline/target config; only the translucent buffer is sorted back-to-front (the opaque parts keep their depth-written order, translucent camo no longer sorts into/over the frame). `GhostVertexConsumer` now also scales `setColor(int)` (was a pass-through) and returns itself from `setColor(r,g,b,a)` |
| Debug renderers | `FramedBlockDebugRenderer` hooked into `END_EXTRACTION` + `AFTER_ENTITIES`; fixed an NPE when a framed BE type has no debug renderer attached. `DoubleBlockPartDebugRenderer` uses `FabricBlockModelRenderer.render(Pose, BlockVertexConsumerProvider, model, r, g, b, light, overlay, level, BlockPos.ZERO, partState)` (the fake level with the part's camo is used again, the single-consumer vanilla `renderModel` ignored it) |
| Overlay generation | `OverlayQuadBaker` (new, package-private, in `client/model/overlaygen`) replaces the NeoForge-style `QuadBakingVertexConsumer` stand-in in `OverlayQuadGenerator` and `BlockOverlayGenerator`: collects 4 positions + UVs and calls `BakedQuadHelper.create` with the packed normals of the key as they are (no unpack/re-pack round trip), white colors, shade/AO off and light emission 15 for emissive overlays. `platform/model/QuadBakingVertexConsumer` is now unused (left in place, not my file) |
| Fluid client properties (`platform/client/IClientFluidTypeExtensions`) | `of(Fluid)` reads the `FluidRenderHandlerRegistry`: still sprite = `getFluidSprites(…)[0]`, flowing = `[1]`, converted to the atlas id via `sprite.contents().name()` (level/pos/state aware overloads pass them to the handler); tint = `0xFF000000 | handler.getFluidColor(level, pos, state)` (vanilla water: biome water colour with level, `0x3F76E4` without; lava/untinted: white). Fluids without handler, handlers whose sprites are not loaded yet and short/`null` sprite arrays fall back to the vanilla water/lava textures with white tint. `FluidSpriteCache` unchanged (block atlas lookup, already correct) |
| Fluid camo model (`client/model/FluidModel`) | the six faces are baked directly with `FaceBakery.bakeQuad` (end texture on up/down, flowing texture with UV 0,0,8,8 on the sides, the whole still texture on all faces if both ids are equal, tint index 0, cull faces, `shade = true`, rotated with the same `BlockModelRotation` table to the flow direction of the camo) and wrapped in a `CapturedBlockModelPart` (AO off, particle = still sprite, render layer = `ItemBlockRenderTypes.getRenderLayer(fluidState)`: water translucent, lava solid) inside a vanilla `SingleVariant`. No model bakery access needed; `framedblocks_fabric:fluid/bare(_single)` JSONs are still loaded as standalone models by `FBClient` (harmless) but no longer baked. Cache: `FluidCamoClientHandler`, cleared by `CacheCleaner` on `BakingCompleted` as before |
| Tank block + item | `FramedTankRenderer` / `TankItemRenderer` unchanged, they get sprites and tint from `IClientFluidTypeExtensions` (modded fluids now show their own texture; the tank block asks with level + pos so water is biome-tinted, the item without context) |
| Sprite sources, particles, pipelines | `anim_splitter` / `area_mask` (`AtlasSourceRegistry`), the two particle providers and `FramedRenderPipelines.register()` were already registered by `FBClient` (steps 3/4), nothing to add; the atlas JSON uses `framedblocks_fabric:anim_splitter` / `area_mask`. `FramedRenderPipelines` / `FramedRenderTypes` unchanged (compile against 1.21.11) |

## 4. Files

| File | Change |
|---|---|
| `platform/client/event/WorldRenderBridge.java` | **new** event bridge (§1) |
| `mixin/client/render/MixinLevelRendererParticlePass.java` | **new** mixin (§2) |
| `src/main/resources/framedblocks_fabric.render.mixins.json` | appended `MixinLevelRendererParticlePass` (sorted position) |
| `platform/client/RenderingSetup.java` | body of `initWorldRendering()` (`WorldRenderBridge.init()`) + import, only that method |
| `platform/client/IClientFluidTypeExtensions.java` | Fabric `FluidRenderHandlerRegistry` backed implementation |
| `client/model/FluidModel.java` | direct bake of the bare fluid cube |
| `client/model/overlaygen/OverlayQuadBaker.java` | **new** quad baker |
| `client/model/overlaygen/OverlayQuadGenerator.java`, `BlockOverlayGenerator.java` | use the baker, unused imports removed |
| `client/render/special/GhostBlockRenderer.java` | per-layer buffers + FRAPI rendering, TODO comment resolved |
| `client/render/util/GhostVertexConsumer.java` | `setColor(int)` scaled, chaining fixed |
| `client/render/debug/FramedBlockDebugRenderer.java` | NPE fix, TODO comment resolved |
| `client/render/debug/impl/DoubleBlockPartDebugRenderer.java` | FRAPI render with level context |
| `client/FBClient.java` | **shared-file edit (N-E1)**: the single `// TODO N-B3` comment line above the two `ExtractBlockOutlineRenderStateEvent` listeners replaced by a comment naming `WorldRenderBridge`. No code change |
| `docs/port/contracts/n-b3.md` | this file |

No change in `platform/model/**`, no access widener change, no new Gradle dependency (`fabric-rendering-v1`, `fabric-rendering-fluids-v1`, `fabric-renderer-api-v1` are part of the existing Fabric API dependency).

## 5. Risks / open points

- Not run in game. Biggest unknowns: the particle pass mixin (target is a synthetic lambda name, same assumption as Fabric API's own mixin), Indigo's `TerrainLikeRenderContext` honouring the ghost pose stack and the fake level light, the translucent moving block pipeline drawing the cutout layer (transparent frame texels write depth like before, only the order changed).
- Mods that replace the frame graph / `renderBlockOutline` (e.g. some shader mods) may change which Fabric events fire; the vanilla outline fallback is simply the unmodified outline.
- If another mod's `BEFORE_BLOCK_OUTLINE` listener returns `false`, the FramedBlocks custom renderers still run (Fabric calls all subscribers).
- `AFTER_BLOCK_OUTLINE_EXTRACTION` is not posted when vanilla extracted no outline (air, outside the world border, `renderBlockOutline` off, e.g. F1). NeoForge posted the event at the same point (right before vanilla would create the state).
- The `END_MAIN` pass for the indicator flushes with `endLastBatch()` on the shared buffer source.
- Fluid camos: a modded fluid without any `FluidRenderHandler` renders with water textures (lava for lava).
- `GhostVertexConsumer` is only used with the FRAPI path; a non-Indigo `Renderer` implementation must write vertices through `VertexConsumer#addVertex(11 args)` or `setColor`.

## 6. In-game checklist (N-F, with Indigo; repeat with Sodium 0.8.15)

1. Custom outlines: put the cursor on every shape family with a special outline (`hasSpecialOutline`: slopes, corners, prisms, pyramids, stairs variants, panels, doors, fences, walls, pane, layered cube, interactive blocks, rails, collapsible block): the custom lines replace the vanilla box, thin lines in the default colour; with "High contrast block outline" on in the accessibility settings: black wide outline + diamond coloured line; check outlines also under water/behind glass (translucent state, e.g. glass camo) and in the opaque case. Disable "Fancy selection boxes" in the client config -> vanilla outline everywhere.
2. Occlusion shape debug rendering (dev tools config): vanilla-style outline of the occlusion shape replaces the custom outline.
3. Collapsible block + framed hammer in the main hand: red no-depth indicator lines (section overlay + corner marker) over the target face, visible through other blocks, also with a cutout/solid and a glass camo, not drawn without hammer.
4. Ghost block: hold framed slab/stairs/door/double blocks/rail slopes/panel/flower pot/blueprint/layered cube/collapsible: ghost renders at the placement position with the held camo (stone, grass with tint, leaves/cutout, stained glass/translucent, ice, mixed double block with two camos), uniform opacity, no cutout holes drawn as solid, translucent camo blends over the frame correctly from all view angles, particles (walk through breaking particles) draw over/under the ghost like upstream (ghost after particles). Test fast, fancy and fabulous graphics, "alternative ghost renderer" config on/off, opacity setting, spectator mode (none), ghost on top of snow layers (no z-fighting).
5. Overlays: block overlays (e.g. snow/mossy/etc.) on camo blocks, with emissive overlay and tinted overlay; the overlay is generated after F3+T and with camo changes.
6. Fluid camo: apply water bucket, lava bucket and a modded Fabric fluid (with `FluidRenderHandlerRegistry` handler, e.g. Create-like/TechReborn oil) to a framed cube: water tinted with the biome colour and translucent, lava bright solid, modded fluid with its textures, no missing/purple model; different flow directions (place a fluid-camo block in each facing/orientation) rotate the flowing texture; particles when hitting/breaking use the fluid sprite and tint.
7. Tank: framed tank block with water/lava/modded fluid: fluid box uses the correct textures and tint (water tinted), item form in GUI/hand/ground/item frame with the same fluids; solid camo hides the fluid, glass camo shows it.
8. Debug renderers (dev environment, dev tools config switches): connection predicate lines, collapsible debug text, quad winding arrows/labels, double block part highlight (outlined part with its camo, red/green for primary/secondary).
9. F3+T reload (twice) and the "clear caches" command: ghost, outlines, fluid camos and overlays still render; no `BufferBuilder` / pipeline errors in the log; no log spam from `WorldRenderBridge`.
10. Startup log: no mixin error for `MixinLevelRendererParticlePass`.
