# N-B1 contract: rendering core (Fabric 1.21.11)

Paths are relative to `src/main/java/io/github/xfacthd/framedblocks/` (`…/`), platform classes to `…/platform/`.
State: `compileJava` + `validateAccessWidener` green, no `TODO N-B1` left in `src/`. Nothing here was run in game.

## 1. What N-B1 implemented

| Area | Implementation |
|---|---|
| Blockstate wrapping (`CustomBlockModelDefinition`) | `model/CustomBlockModelDefinitions`: registry of definition types + dispatching codec on the JSON key `neoforge:definition_type` (kept, resources are shared with upstream). `mixin.client.render.MixinBlockModelDefinition` replaces `BlockModelDefinition.CODEC` with the dispatching codec and redirects `instantiate()` to the carried custom definition (duck `model/BlockModelDefinitionExtension`). Vanilla's `BlockStateModelLoader` therefore loads the 246 wrapper blockstates and `specialstates/*.json` unchanged, resource packs keep working. `framedblocks_fabric:wrapper` → `FramedBlockModelDefinition.CODEC` is registered in `RenderingSetup.initRenderingCore()` |
| `FramedBlockModelDefinition` | codec: `CustomBlockModelDefinitions.VANILLA_MAP_CODEC` (inline `variants`/`multipart`, = NeoForge `VANILLA_CODEC`) or `base_model`; vanilla branch instantiates through vanilla `BlockModelDefinition#instantiate`; calls `FramedModelLoadingPlugin.ensureWrappersRegistered()` (state caches + wrapper registration) before looking up the handler (blockstates load on worker threads in parallel to the plugin init) |
| `InternalClientAPI#createFramedBlockDefinition` | implemented: `CustomBlockModelDefinitions.wrap(new FramedBlockModelDefinition(...))` (vanilla carrier, also encodes back with the type key). Nothing in the tree calls it (datagen API only) |
| Wrapper registration | `ModelWrappingManager.fireRegistration()` is idempotent and thread-safe (first call posts `RegisterModelWrappersEvent`, later calls return). Still fired eagerly by `FBClient.onInitClientRegistries()` (needed there: `BlockOutlineRenderer.init()` builds `ModelBasedOutlineRenderer`s which read state mergers); the blockstate instantiation and the model loading plugin call it again as no-op fallback. FBClient unchanged |
| Model loading plugin | `model/FramedModelLoadingPlugin` (registered in `RenderingSetup`): per reload posts `ModelEvent.RegisterStandalone` with registrar → `ModelLoadingPlugin.Context#addModel(key.fabricKey(), model)`; collects every baked block model from `modifyBlockModelAfterBake()` (phase `WRAP_LAST`) into a `ConcurrentHashMap` |
| `ModelEvent.BakingCompleted` | posted once per reload on the client thread from `MixinModelManager` (`ModelManager#apply` RETURN, same place as NeoForge), i.e. after the new models are installed and before any section is rebuilt with them. `BakingResult.blockStateModels()` = the collected map (all states) |
| Standalone models | `StandaloneModelKey` wraps `ExtraModelKey`, `UnbakedStandaloneModel extends UnbakedExtraModel`, lookup `ModelHelper.getStandaloneModel(modelManager, key)` = `FabricBakedModelManager#getModel` |
| Delegate model | `model/DelegateBlockStateModel` (base of `AbstractFramedBlockModel`) overrides FRAPI `emitQuads(QuadEmitter, BlockAndTintGetter, BlockPos, BlockState, RandomSource, Predicate)` → context-aware `collectParts(level,pos,state,random,out)` → `ModelHelper.emitParts`; `particleSprite(level,pos,state)` → `particleIcon(level,pos,state)`; `createGeometryKey` returns `null` (output depends on BE data + neighbours, `null` = "no key" per FRAPI contract) |
| Part emission | `ModelHelper.emitQuad`: `fromBakedQuad` (pos, UV, tint index, nominal face, diffuse shade, light emission as lightmap, emissive = emission 15), then explicit colors/normals (`BakedQuadHelper.applyExtras`), `cullFace(side)`, `renderLayer(part layer)`, `ambientOcclusion(part AO, FALSE if the quad's AO flag is off)`, `shadeMode(VANILLA for axis-aligned quads, ENHANCED otherwise)`. `FramedBlockModelPart.emitQuads(emitter, cullTest)` (part-level FRAPI entry) does the same with its `chunkLayer`; `getQuads(Direction)` unchanged. `ExtendedBlockModelPart` has a default part-level `emitQuads` for every other implementation (layer from `FixedLayerModelPart` or the block's layer) |
| BakedQuad extras | `mixin.client.render.MixinBakedQuad` adds `@Unique` normals / colors / no-AO fields to the vanilla record (duck `model/BakedQuadExtension`). `BakedQuadHelper.create/normals/colors/hasAmbientOcclusion` read/write them; quads of vanilla/other mods: no explicit normals (derived from positions on read), white colors, AO on. `FULL_EMISSIVE_PROCESSOR` quads keep AO=false (per-quad flag → emitted with `TriState.FALSE`), `QuadUtils.setBakedColors` keeps item tint colors in `BakedColors` |
| Camo part collection | `ModelHelper.collectParts`: own models (`DelegateBlockStateModel`, also behind pass-through Fabric `WrapperBlockStateModel`s) get the level context; vanilla `SingleVariant`/`WeightedVariants`/`MultiPartModel` → vanilla `collectParts`, parts holding a `MeshBakedGeometry` or foreign parts overriding `emitQuads` are captured; any other model overriding `emitQuads` (Continuity, CTM-style wrappers, FRAPI models) is captured with the full level context: `Renderer.get().mutableMesh()` (thread-local pool, re-entrant), quads converted with `QuadView#toBakedQuad` + `SpriteFinder` of the quad's atlas (+ colors/normals), grouped by (render layer, AO, emissive) into `CapturedBlockModelPart`s |
| ModelData | `ModelDataHelper.get` returns `ModelData.EMPTY` for server levels (`ServerLevelAccessor` or `Level#isClientSide() == false`), never computes BE render data there. BEs already provide `getRenderData()` (FRAPI `RenderDataBlockEntity`, snapshot taken by the section region on the main thread); `requestModelDataUpdate()` stays a no-op (all callers re-render explicitly). `CamoResolvingLevelReader` forwards `getBlockEntityRenderData` through `ModelDataHelper` |
| Shade (`getShade(nx,ny,nz,shade)`) | the removed overrides in `CamoResolvingLevelReader`/`SingleBlockFakeLevel` were pure delegation to the wrapped level; nothing to restore (FRAPI uses `getShade(Direction, boolean)` / its own enhanced shading) |
| Render layers | `BlockRenderLayerMap.putBlock(..., CUTOUT)` for every `IFramedBlock` and both framing saws (replaces the `render_type: cutout` key of the 55 frame/no-camo model JSONs; parts without camo take the layer of the framed cube state) |
| `RenderTypeHelper.getEntityRenderType` | verified mapping: `TRANSLUCENT`/`TRIPWIRE` → `Sheets.translucentBlockItemSheet()`, else `Sheets.cutoutBlockSheet()` (= vanilla `ItemBlockRenderTypes#getRenderType`); `RenderUtils.getEntityRenderType` still special-cases `SOLID` → `solidBlockSheet()` |
| `hidesNeighborFace` | reachable again through `model/FaceCullingHooks.hidesNeighborFace` (only for non-solid faces, as in the 1.21.1 port) from vanilla `ModelBlockRenderer`, Indigo `BlockRenderInfo#shouldDrawSide` and Sodium `FabricBlockAccess#shouldSkipRender` |
| `shouldDisplayFluidOverlay` | vanilla `LiquidBlockRenderer#tesselate`: framed blocks requesting the overlay are presented as glass to the overlay test (works with Fabric's fluid API redirect); Sodium `FabricBlockAccess#shouldShowFluidOverlay` |
| `RenderUtils.renderQuadList` | uses `BakedQuadHelper.putBulkData` (per-vertex colors + explicit normals, = NeoForge's patched `putBulkData`) |

## 2. API for the other lanes

All in `platform.model` unless noted. Signatures of `platform-api.md` are unchanged; additions only.

- `ModelHelper`
  - `collectParts(model, level, pos, state, random[, out])`: always use this instead of `model.collectParts(random)` for camo/framed models (level context, FRAPI capture).
  - `emitParts(List<BlockModelPart>, @Nullable BlockState, QuadEmitter, Predicate<Direction>)`, `emitPart(part, state, emitter, cullTest)`: FRAPI emission of collected parts (layer from `getRenderType(state)`, AO, per-quad flags). **N-B2** (item models through `Renderer#getLayerRenderStateEmitter`) and **N-B3** (ghost block, debug renderers) should emit through these instead of re-implementing.
  - `emitQuads(part, @Nullable ChunkSectionLayer, fabric TriState ao, emitter, cullTest)`, `emitQuad(emitter, quad, cullFace, layer, ao)`: lower level variants.
  - `particleIcon(model, level, pos, state)` (FRAPI `particleSprite` for foreign models), `getStandaloneModel(manager, key)`, `getRenderType(part, state)`, `ambientOcclusion(part)`.
  - `unwrap(BlockStateModel)`: peels Fabric `WrapperBlockStateModel`s, use it before `instanceof AbstractFramedBlockModel` checks (**N-B2**: `client/model/item/FramedBlockItemModel` has three such checks, `client/model/special/FramedChestLidModel` one; done here for `FramedBlockModel.collectCubeBaseModels` and `InternalClientApiImpl`).
  - `toFabricTriState` / `fromFabricTriState` (vanilla `net.minecraft.util.TriState` ↔ `net.fabricmc.fabric.api.util.TriState`).
- `BakedQuadHelper`: `create(...)` (16 args, stores normals/colors/AO), `normals/explicitNormals/colors/hasAmbientOcclusion/hasVertexData`, `setExtras(quad, normals, colors, ao)` (fresh quads only), `applyExtras(MutableQuadView, quad)` (after `fromBakedQuad`), `fromQuadView(QuadView, sprite, ao)` (mesh → quad incl. colors/normals), `putBulkData(consumer, pose, quad, r, g, b, a, light, overlay)`: replacement of `VertexConsumer#putBulkData` wherever quads may carry colors/normals (**N-B2** item/tank rendering, **N-B3** `GhostVertexConsumer`, `ModelBasedOutlineRenderer`, overlay quads).
- `CustomBlockModelDefinitions`: `register(Identifier, MapCodec)`, `wrap(custom)`, `getCustom(definition)`, `VANILLA_MAP_CODEC`, `TYPE_KEY`.
- `FramedModelLoadingPlugin.ensureWrappersRegistered()`: safe from any thread.
- `FixedLayerModelPart`: implement on own `ExtendedBlockModelPart`s whose layer does not depend on the state (part-level FRAPI emission without state).
- `FaceCullingHooks.hidesNeighborFace(level, state, adjState, adjPos, face)`, `shouldDisplayFluidOverlay(state, level, pos, fluid)`: for any further renderer integration.
- Add-on events unchanged: listeners of `ModelEvent.RegisterStandalone` / `ModelEvent.BakingCompleted` registered through `ModEvents.addListener` (FBClient step 1) keep working; `RegisterStandalone` is posted on a worker thread, `BakingCompleted` on the client thread.

### Hooks in `platform/client/RenderingSetup`

`init()` (called from `FBClient#onInitializeClient`, step 7) calls three private methods, each lane edits only its own body:

| Method | Owner | Content |
|---|---|---|
| `initRenderingCore()` | N-B1 | definition type, model loading plugin, render layers |
| `initItemModels()` | N-B2 | empty: item model types, tint sources, special renderers (FBClient `registerItemModelTypes()` may move here) |
| `initWorldRendering()` | N-B3 | empty: Fabric world render event bridges (outline/indicator/ghost/debug), overlays, pipelines, sprite sources, particles |

**N-E1**: the comment `TODO N-E1 … N-B1: ModelWrappingManager.fireRegistration() has to run before the models are loaded` in `FBClient.onInitClientRegistries()` is resolved on the N-B1 side (idempotent, with fallback before the first blockstate instantiation); the eager call must stay before `BlockOutlineRenderer.init()`. Caveat: add-ons whose client entrypoint runs after FramedBlocks' and registers a `RegisterModelWrappersEvent` listener there miss the event (NeoForge fired it after all mod constructors); firing from a later point (e.g. lazily on first use) would need the outline renderer init to move too.

## 3. Mixins (`framedblocks_fabric.render.mixins.json`, all `client`, `defaultRequire: 1`, no refmap key like the other configs)

| Class | Target | Injection | Why |
|---|---|---|---|
| `AccessorWrapperBlockStateModel` | Fabric `WrapperBlockStateModel` (`remap=false`) | `@Accessor("wrapped")` | `ModelHelper.unwrap` / pass-through unwrapping |
| `MixinBakedQuad` | `BakedQuad` (record) | 3 `@Unique` fields + duck `BakedQuadExtension` | NeoForge's `BakedNormals`/`BakedColors`/per-quad AO; record components, `equals`/`hashCode` untouched |
| `MixinBlockModelDefinition` | `BlockModelDefinition` (record) | `<clinit>` TAIL: `@Mutable` `CODEC` = dispatching codec; `instantiate` HEAD cancellable; `@Unique` custom definition field | NeoForge `CustomBlockModelDefinition` support |
| `MixinIndigoBlockRenderInfo` | Indigo `BlockRenderInfo#shouldDrawSide` (method `remap=false`, `require=0`) | `@WrapOperation` of `Block.shouldRenderFace` | `hidesNeighborFace` in Indigo terrain culling |
| `MixinLiquidBlockRenderer` | `LiquidBlockRenderer#tesselate` | `@WrapOperation` of `BlockAndTintGetter.getBlockState`, ordinal 7 (verified on the 1.21.11 bytecode: 6 neighbours, side occlusion test, overlay test) | `shouldDisplayFluidOverlay`: framed neighbour reported as glass; composes with Fabric's `FluidRendererMixin` `@Redirect` of `getBlock()` |
| `MixinModelBlockRenderer` | `ModelBlockRenderer#shouldRenderFace` (static) | `@WrapOperation` of `Block.shouldRenderFace` (+ `@Local(argsOnly)` level, neighbour pos) | `hidesNeighborFace` in the vanilla (non-FRAPI) path |
| `MixinModelManager` | `ModelManager#apply` | `@Inject` RETURN | post `BakingCompleted` on the client thread |
| `MixinSodiumFabricBlockAccess` | `@Pseudo` `net.caffeinemc.mods.sodium.fabric.block.FabricBlockAccess` (`remap=false`, `require=0`) | `@Inject` HEAD cancellable on `shouldSkipRender(BlockGetter, BlockState self, BlockState other, BlockPos selfPos, BlockPos otherPos, Direction)` and `shouldShowFluidOverlay(BlockState, BlockAndTintGetter, BlockPos, FluidState)` | Sodium's Fabric platform hooks return vanilla behaviour; argument order checked on Sodium 0.8.13 (1.21.1) bytecode, the 1.21.11 jar (0.8.15) was not available offline |

## 4. Known limitations / risks

- Nothing verified in game (no client run in this lane). Mixins into records (`BakedQuad`, `BlockModelDefinition`) are expected to work with Mixin 0.8 but are the first thing to check in the log.
- Custom FRAPI sub-models nested inside vanilla `WeightedVariants`/`MultiPartModel` (e.g. a `fabric:type` unbaked model as one entry of a weighted list) are collected through the vanilla `collectParts`; if they only implement `emitQuads` their geometry is lost as camo. Top-level FRAPI models, wrappers and mesh-backed vanilla parts are captured.
- Mesh capture costs one emit + conversion per call; cached parts (`FramedBlockModel` part cache) amortize it, uncached face masks and CT context pay it per section rebuild.
- `createGeometryKey` of framed models is always `null`. Connected-texture context of the camo (`needCtCtxCached`) relies on the camo model's own `createGeometryKey`; CT mods that return `null` there only connect on the uncached path.
- Shade mode: axis-aligned quads use `ShadeMode.VANILLA` (seamless next to vanilla blocks), others `ENHANCED` (closest to NeoForge's enhanced lighting); compare slopes against the NeoForge build.
- Items: Indigo's item context only tints `0 <= tintIndex < tints.length`; the secondary (negative) tint indices of double blocks must be mapped by N-B2's tint providers. Terrain tinting accepts any index `!= -1` (works).
- `hidesNeighborFace` is skipped for faces whose block renders in `SOLID` (1.21.1 port behaviour; NeoForge has no such filter).
- `BakingCompleted` carries every block state's model (map of all states), not only framed ones.
- Add-on wrapper registration timing, see §2 (N-E1 note).

## 5. In-game checklist for N-F (run with Indigo and with Sodium 0.8.15)

1. Startup log: no mixin apply errors for `framedblocks_fabric.render.mixins.json`, no "Failed to load blockstate definition" for `framedblocks_fabric:*`, no "Found … unwrapped models" warning (dev), `Registered model wrappers for … blocks`.
2. F3+T resource reload twice: no errors, framed blocks still render, no-camo frame cubes correct (`BakingCompleted` → `collectCubeBaseModels`).
3. Without camo: frame texture is cutout (see-through gaps), reinforced/alt/solid-background variants.
4. Camo solid (stone, weighted variants like stone/dirt), cutout (leaves with fancy+fast graphics), translucent (stained glass, ice, slime), tinted (grass block top, leaves, water-coloured blocks) on slab, slope, stairs, panel, door, pane.
5. Emissive: glowstone camo and glow paste (forced emissive: full bright, no AO darkening), light-emitting camo (sea lantern).
6. Double blocks (double slab, slope-slab, stairs-panel): both halves with different tinted camos; second half tint correct.
7. Face culling: two framed cubes with stone camo side by side (no inner faces), framed slab against glass (`hidesNeighborFace`: glass face hidden where the framed block covers it), framed glass-camo cube next to vanilla glass.
8. Fluid overlay: water next to a framed block with glass camo shows the "behind glass" overlay texture; with stone camo it does not.
9. AO: framed slopes/corners under a ledge, AO toggled in video settings; compare to the NeoForge build.
10. CT mod (Continuity + a CTM pack) with glass/bookshelf camo: framed cubes connect to each other and to vanilla blocks; no missing faces.
11. Item frame / piston-moved / falling framed blocks render (vanilla moving-block path through FRAPI).
12. Framed chest lid (standalone wrapper `specialstates/framed_chest_lid.json`) renders and animates.
13. Shader mod (Iris) optional: no crash, `getBlockAppearance` soft-override unused on Fabric.
