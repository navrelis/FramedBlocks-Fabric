# N-B2 contract: item models (Fabric 1.21.11)

Paths are relative to `src/main/java/io/github/xfacthd/framedblocks/` (`…/`). Nothing here was run in game (the lead tests in the client).
State: `compileJava` + `validateAccessWidener` green, no `TODO N-B2` left in `src/`. No mixin added.

## 1. Registrations (`platform/client/RenderingSetup#initItemModels()`, called from `FBClient#onInitializeClient` step 7)

The 1.21.11 item system has no Fabric API for new item model types; the vanilla `ExtraCodecs.LateBoundIdMapper`s are private static and written through the access widener (`framedblocks_fabric.accesswidener`, section "Item model type registries", all five mappers were already widened and are verified by `validateAccessWidener`).

| Mapper | Key | Value |
|---|---|---|
| `ItemModels.ID_MAPPER` | `framedblocks_fabric:block` | `FramedBlockItemModel.Unbaked.CODEC` (192 item JSONs) |
| `ItemModels.ID_MAPPER` | `framedblocks_fabric:tank` | `TankItemModel.Unbaked.CODEC` (`items/framed_tank.json`, JSON `base` + `renderer`) |
| `ConditionalItemModelProperties.ID_MAPPER` | `framedblocks_fabric:blueprint_has_data` | `BlueprintProperty.TYPE` (`items/framed_blueprint.json`, `minecraft:condition`) |
| `SpecialModelRenderers.ID_MAPPER` | `framedblocks_fabric:tank` | `TankItemRenderer.Unbaked.CODEC` |

- `ItemTintSources.ID_MAPPER` and `SelectItemModelProperties.ID_MAPPER` stay widened but get no entries: FramedBlocks has no own tint source or select property (the shipped item JSONs use neither `tints` nor `minecraft:select`). Framed items are tinted by the `DynamicItemTintProvider`s of the `framedblocks_fabric:block` model type (`single` / `double` / `target`, registered through `RegisterItemTintProvidersEvent` in FBClient as before).
- The registration moved out of `FBClient.registerItemModelTypes()` (method and its call + 7 imports removed, a comment points to `RenderingSetup`). The mappers are late bound and only read when the client item JSONs are decoded at resource load, which happens after `onInitializeClient`.
- `DynamicItemTintProviders.init()` / `BlockItemModelProviders.init()` (add-on event posting) are unchanged in FBClient.

## 2. Emission path (`client/model/item/FramedBlockItemModel`)

1. `update()` and `clearCache()` run `ModelHelper.unwrap(modelSupplier.get())` before the `instanceof AbstractFramedBlockModel` checks (2 in the file; the third check of the NeoForge version was the `extents` supplier which is gone, see below). `FramedChestLidModel.clearCache()` also unwraps.
2. Cache fill (`getOrCreateModelSet`, once per camo/overlay/user-data key): `ModelHelper.collectParts(model, fakeLevel, ZERO, state, random)` → for every part and every face (incl. `null`) → tint baked (below) → `ModelHelper.emitQuad(emitter, quad, null, partLayer, partAo)` into a fresh `Renderer.get().mutableMesh()` → `immutableCopy()` stored in the `ModelSet`. Cull face is passed as `null` (culling does not apply to items), render layer = `ModelHelper.getRenderType(part, state)`, AO = `ModelHelper.ambientOcclusion(part)`. `emitQuad` carries the explicit per-vertex colors and normals of the quads (`BakedQuadHelper.applyExtras`), which the vanilla `prepareQuadList()` path would have dropped.
3. `update()`: one `LayerRenderState` for the whole item (was: one layer per part): `mesh.outputTo(layer.emitter())`, default render type `Sheets.cutoutBlockSheet()`, `layer.setRenderTypeGetter((atlas, chunkLayer) -> chunkLayer == null ? null : RenderUtils.getEntityRenderType(chunkLayer))` (solid → `solidBlockSheet`, translucent → `translucentBlockItemSheet`, else `cutoutBlockSheet`; same mapping as before per part), foil `STANDARD` if `stack.hasFoil()` (new, vanilla `BlockModelWrapper` parity), then `ModelRenderProperties#applyToLayer` (block light flag, particle, GUI/hand/ground/frame transforms from the `base_model`, unchanged).
4. Extents: no `setExtents` anymore. Indigo's `ItemStackRenderStateMixin` adds the mesh vertices of every layer to `visitExtents`, so the memoized extents supplier (which re-ran the model with empty camo) was removed.
5. `animated` is still derived from the sprites of all quads (`renderState.setAnimated()`), `appendModelIdentityElement` calls unchanged (model, camos, overlay, user data), error model path unchanged (vanilla `BlockModelWrapper` of `framedblocks_fabric:item/error`).

## 3. Tint mapping

Upstream baked the item tints into the quads and the same is done here, which removes the Indigo limitation noted in the N-B1 contract (Indigo's `ItemRenderContext` tints only `0 <= tintIndex < tints.length`, and the layers of this model have no tint array):

- `bakeTint` asks the `DynamicItemTintProvider` (`FramedBlockItemTintProvider`: tint index `>= 0` → camo 0, `< -1` → secondary index of double blocks decoded via `ModelUtils.decodeSecondaryTintIndex` → camo 1, `BlockOverlay.OVERLAY_TINT_INDEX` → overlay tint source, target block: `FramedTargetItemTintProvider` overlay colour) once per tint index and stores the result as `BakedColors` via `QuadUtils.setBakedColors(..., clearTintIndex = true)`.
- Change vs. before: the tint index is now cleared also when the provider returns `-1` ("no tint"), so no left-over (possibly negative or out of range) tint index reaches the renderer (vanilla's `ItemRenderer` would index the empty tint array).
- Result: both halves of double blocks, the overlay and the target overlay are tinted independent of the renderer's tint-array handling.

## 4. Tank item (`client/model/item/TankItemModel`, `client/render/item/TankItemRenderer`)

- `TankItemModel` renders the base `FramedBlockItemModel` (the emission path above) and, if the camo is not solid and the stack has `DC_TYPE_TANK_CONTENTS`, a second layer with the special renderer (`setupSpecialModel`, `setAnimated`, `usesBlockLight`, transform from the base model). The special renderer submits vanilla vertices through `SubmitNodeCollector#submitCustomGeometry` (`FramedTankRenderer.renderContents`), so it needs no FRAPI.
- `TankItemModel` now extends `AbstractFramedBlockItemModel` and forwards `clearCache()` to the base model, otherwise `CacheCleaner` (filters on `AbstractFramedBlockItemModel`) never cleared the cache of the tank base model.
- Open (not N-B2): fluid textures/tint come from `IClientFluidTypeExtensions.of(fluid)`, which is still the N-B3 stub (`TODO N-B3`, only water/lava textures, white tint). The tank item (and tank block) therefore shows water/lava textures for every fluid and untinted water until N-B3 queries the `FluidRenderHandlerRegistry`.

## 5. Blueprint

`BlueprintProperty` (`ConditionalItemModelProperty`, no changes) is registered under `framedblocks_fabric:blueprint_has_data`; `true` when `DC_TYPE_BLUEPRINT_DATA` is non-empty, selects `item/framed_blueprint_written` vs. `item/framed_blueprint`.

## 6. Files changed

| File | Change |
|---|---|
| `client/model/item/FramedBlockItemModel.java` | FRAPI emission (mesh + layer emitter + render type getter), `ModelHelper.unwrap`, tint index clearing, foil, extents supplier removed |
| `client/model/item/TankItemModel.java` | extends `AbstractFramedBlockItemModel`, `clearCache()` forwarding |
| `client/model/special/FramedChestLidModel.java` | `ModelHelper.unwrap` before the `instanceof` check |
| `platform/client/RenderingSetup.java` | body of `initItemModels()` (only that method + imports) |
| `client/FBClient.java` | **shared-file edit**: `registerItemModelTypes()` and its call removed (replaced by a comment), 7 now unused imports removed. Nothing else |
| `docs/port/contracts/n-b2.md` | this file |

No access widener change (all five mappers were already widened), no mixin, no change in `platform/model/**`.

## 7. Risks

- Not run in game. Biggest unknowns: FRAPI item emission with Indigo for the whole item (one layer with per-quad render layers), and the render type getter result for `SOLID` quads (`Sheets.solidBlockSheet()` as before).
- Rendering mods that replace Indigo's item path (Sodium has none for items, Iris should follow vanilla `submitItem`) are untested.
- `Renderer.get()` is read when a model set is first built (render thread, first use of an item), not at class load.
- `ItemRenderTypeGetter` is only honoured by renderers that implement `setLayerRenderTypeGetter` (Indigo does); without it all quads would use `cutoutBlockSheet` (translucent camo items would lose blending).
- Item tint sources / select properties: none shipped. If upstream add-ons need them, the mappers are widened.

## 8. In-game checklist (N-F, with Indigo; repeat with Sodium 0.8.15)

1. Creative inventory (GUI): framed cube, slab, stairs, slope, panel, door, pane, fence, wall, chest, tank, sign, framing saw: frame texture visible, correct GUI angle/scale, no black/white quads, consistent lighting with vanilla blocks.
2. Hand (first/third person), dropped item on the ground (bobbing, size), item frame, armor stand/dispenser: transforms match the NeoForge build (compare `base_model` transforms).
3. With camo (stone, grass block, leaves, glass, stained glass, ice, glowstone): item shows the camo, tinted camos (grass, leaves, water-coloured) are tinted; translucent camo blends in GUI and hand. Camo removed → frame again. Config `render item models with camo` off → plain frame.
4. Double blocks (double slab, slope slab, stairs+panel, adjustable double slab/panel, double copycat variants) with two different tinted camos (grass + leaves): both halves tinted individually (second half is the negative tint index path).
5. Block overlays (e.g. snow/mossy) on an item with camo: overlay shows, tinted overlay uses its tint source.
6. Framed target: item shows the target colour overlay (dyed target stack vs. default red).
7. Framed tank item: empty, with water, with lava (see section 4: other fluids use the stub textures), with solid camo (no fluid drawn) and with a glass camo (fluid drawn inside); GUI/hand/ground.
8. Framed blueprint: empty vs. written (data component) switch the model.
9. Animated camo item (water, lava, magma, fire as camo): GUI animates (`setAnimated`).
10. Enchant glint on a framed block item (`/give … enchantments`): glint drawn.
11. F3+T reload (twice), config reload and "clear caches" command: no stale item model (the tank base model cache is cleared too), no log errors from `ItemModels`/codec decode.
12. Framed chest lid still renders and animates (unwrap check).
13. Log: no "Failed to load item model" / unknown item model type `framedblocks_fabric:block|tank`, no unknown conditional property `framedblocks_fabric:blueprint_has_data`.
