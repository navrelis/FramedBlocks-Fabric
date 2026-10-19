# N-K contract: compat integrations

Owner: N-K. Fabric 1.21.11 integrations of the optional mods. Every integration is gated by `Platform.isModLoaded(<id>)` (or by being reached only from the other mod's own entrypoint), nothing is a hard dependency (`fabric.mod.json` only has `suggests`), all compile-only (`modCompileOnly`). EMI, REI, Amendments, AE2, Building Gadgets and Create are dropped on this version (no 1.21.11 Fabric builds / not in scope), Team Reborn Energy is N-C3.

All API members below were read from the real jars in the Gradle cache (`javap -p` on the intermediary jars, sources jars where published), not guessed. The mod ids and versions were read from each jar's `fabric.mod.json`, the version ids were checked against the Modrinth API (2026-10-19).

## 1. Overview

| Integration | Mod id | Version (gradle.properties) | Artifact | fabric.mod.json hook of OUR mod | Side |
|---|---|---|---|---|---|
| JEI | `jei` | 27.48.0.107 | compile `mezz.jei:jei-1.21.11-fabric-api`, dev runtime `mezz.jei:jei-1.21.11-fabric` + `net.mezzdev.config:mezz_config-1.21.11-fabric:0.6.6` | entrypoint `jei_mod_plugin` -> `FramedJeiPlugin`; `JeiCompat.init()` from `CompatHandler.init()` | client (the recipe sync listener is registered on the client only) |
| Jade | `jade` | 21.1.6+fabric (Modrinth `swJhAyak`, the newest release for 1.21.11, `minecraft >=1.21.11`) | `maven.modrinth:jade` | entrypoint `jade` -> `FramedJadePlugin` | client (`registerClient` only) |
| Diagonal Blocks | `diagonalblocks` (+ `diagonalfences`, `diagonalwindows`) | 21.11.1 (needs Puzzles Lib >= 21.11.4) | compile `fuzs.diagonalblocks:diagonalblocks-fabric` (`transitive = false`) | none (code, `CompatHandler.initEarly/init/commonSetup`) | common + client |
| Additional Placements | `additionalplacements` | 3.0.1.1 (Modrinth `6wz25hXc`, the plain number is shared by several MC versions) | `maven.modrinth:additional-placements-fabric` | entrypoint `additional-placements-generators` -> `AdditionalPlacementsCompat` | common |
| AtlasViewer | `atlasviewer` | 15.0.0 (Modrinth `bLKnG1bO`, Fabric) | `maven.modrinth:atlasviewer` | none (code, `AtlasViewerCompat.init()`) | client |
| Searchables | `searchables` | 1.0.4 | `com.blamejared.searchables:Searchables-fabric-1.21.11` | none (code, `SearchablesCompat.init()`) | client |

Dev runtime: `-Pcompat_runtime=true` (all of them) or a comma separated subset of `jei,jade,diagonalblocks,additionalplacements,atlasviewer,searchables` (`sodium` stays opt-in only). `diagonalblocks` puts the library, Puzzles Lib 21.11.4, Diagonal Fences (Modrinth `bfHGiDIS`) and Diagonal Windows (`ho1J3cSF`) on the runtime classpath, because the library alone registers no block types. They are `modLocalRuntime`, never bundled, never part of the published artifact. Versions of the Modrinth based artifacts are Modrinth version ids (the group `maven.modrinth` is `exclusiveContent`).

## 2. Per integration

### 2.1 JEI 27.48.0.107

- Entrypoint: key `jei_mod_plugin` (JEI's own `fabric.mod.json` lists the same key for its plugins), class `common/compat/jei/FramedJeiPlugin` (`@JeiPlugin`, `IModPlugin#getPluginUid`). Never loaded when JEI is absent.
- Verified API: `mezz.jei.api.{IModPlugin,JeiPlugin}`, `registration.{IRecipeCategoryRegistration,IVanillaCategoryExtensionRegistration,IRecipeRegistration,IRecipeTransferRegistration,IRecipeCatalystRegistration,IGuiHandlerRegistration,IAdvancedRegistration}`, `recipe.types.IRecipeType`, `recipe.advanced.ISimpleRecipeManagerPlugin`, `gui.handlers.{IGuiContainerHandler,IGhostIngredientHandler}`, `recipe.transfer.*` (the whole import list of `common/compat/jei` compiles against `jei-1.21.11-fabric-api`).
- Recipe sync: `ClientRecipeSynchronizedEvent.EVENT` (Fabric `fabric-recipe-api-v1` 8.2.4) replaces NeoForge's `RecipesReceivedEvent`. JEI itself (re)starts its plugins from its own default-phase listener of this event (`JustEnoughItemsClient`, line 33 of the sources jar), so the camo recipe has to be captured first. `JeiCompat` registers in the phase `framedblocks_fabric:capture_camo_recipe` with `addPhaseOrdering(phase, Event.DEFAULT_PHASE)`, which makes the order independent of the entrypoint order.
- Camo dummy ingredient (NeoForge `ICustomIngredient` + `IngredientType` -> Fabric `CustomIngredient` + `CustomIngredientSerializer`): `JeiCamoApplicationDummyIngredient` implements `CustomIngredient` (`test`, `getMatchingItems`, `requiresTesting`, `getSerializer`, `toDisplay`), the serializer (`getIdentifier`, `getCodec`, `getPacketCodec`) is registered with `CustomIngredientSerializer.register` in `FBContent#registerAll()` UNCONDITIONALLY: the record touches no JEI class, and a registered serializer is harmless without JEI. `CustomIngredient#toVanilla()` returns `CustomIngredientImpl extends Ingredient`, whose `equals/hashCode` delegate to the record, which is what `CamoCraftingHelper#getCamoExampleStacks` etc. (`ingredient.equals(dummy)`) relies on (checked in the bytecode of `CustomIngredientImpl`). The dummy is only used for display in the JEI crafting extension, it is never part of a real recipe and never sent to a client by the server.
- Gating: `JeiCompat.init()` -> `Platform.isModLoaded("jei")`, `Platform.isClient()` inside `GuardedAccess`.
- Untested: everything at runtime with a client (plugin registration, the framing saw category, recipe transfer, the ghost ingredient handler, the camo crafting display / bookmarks, the camo recipe capture order). Two upstream JEI TODOs (`FramingSawTransferHandler`, JEI issue 3146) are inherited unchanged.

### 2.2 Jade 21.1.6+fabric

- Entrypoint: key `jade` (Jade's `CommonProxy#loadEntrypoints` reads `getEntrypointContainers("jade", IWailaPlugin.class)`), class `common/compat/jade/FramedJadePlugin` (`@WailaPlugin`, `IWailaPlugin#registerClient`).
- Verified API: `snownee.jade.api.{IWailaPlugin,WailaPlugin,IWailaClientRegistration#registerBlockIcon/registerBlockComponent/addRayTraceCallback,IBlockComponentProvider,BlockAccessor,ITooltip,Accessor,callback.JadeRayTraceCallback,config.IPluginConfig,ui.Element,ui.IDisplayHelper,ui.JadeUI}`.
- Gating: only Jade loads the plugin class. `JadeCompat` (constants only) has no Jade imports.
- Untested: client rendering of the camo tooltip / element (`FramedBlockElement` against the 1.21.11 `GuiGraphics` state API, N-E1), the one way window ray trace callback, the item frame provider.

### 2.3 Diagonal Blocks 21.11.1

- Packages used: `fuzs.diagonalblocks.api.v2.block.{DiagonalBlock,DiagonalFenceBlock,DiagonalGlassPaneBlock,StarCollisionBlock}`, `api.v2.block.type.{DiagonalBlockType,DiagonalBlockTypes}`, `api.v2.util.EightWayDirection` (sources jar `diagonalblocks-fabric-21.11.1-sources.jar` read).
- Block factories (`CompatHandler.initEarly()`, called from `FramedBlocks#onInitialize` BEFORE `FramedRegistries.init()/FBContent.init()`, so before the first framed block is registered; does not touch `FBContent`, the DB1 crash of the 1.21.1 port "block for item framed_fence is null" comes from this being wrong): `DiagonalBlockTypes.FENCE.registerBlockFactory(framedblocks_fabric:framed_fence, ...)`, `WINDOW.registerBlockFactory(framed_pane, ...)`, `WINDOW.disableBlockFactory(framed_bars)`, `WALL.disableBlockFactory(framed_wall)`. `DiagonalBlockTypeImpl#isTarget` honours the override map before the `targetType`/property count check; a disabled factory is the internal `NULL_FACTORY`.
- Timing: the variants are created by `DiagonalBlockHandler.onBlockAdded`, registered through Puzzles Lib's `RegistryEntryAddedCallback`. On Fabric the Puzzles Lib implementation (`FabricEventInvokerRegistryImpl#onRegistryEntryAdded`, sources read) registers the Fabric listener AND replays all existing registry entries, so it works whether Diagonal Fences/Windows initialize before or after this mod, as long as the factory overrides are registered first (they are). The server log of the dev run shows the three Puzzles Lib components being constructed in an unspecified order before the first world load.
- Block entity: `commonSetup()` (called from the `TAGS_LOADED` handler, `FramedBlocks#onCommonSetup`) uses Fabric's `RegistryEntryAddedCallback.allEntries(BuiltInRegistries.BLOCK, ...)` (existing + future entries) and `FabricBlockEntityType#addSupportedBlock` (fabric-object-builder-api-v1, valid blocks of `BlockEntityType` are mutable, no access widener or mixin needed) to add `diagonalfences:framedblocks_fabric/framed_fence` and `diagonalwindows:framedblocks_fabric/framed_pane` to `BE_TYPE_FRAMED_BLOCK`. Replaces NeoForge's `BlockEntityTypeAddBlocksEvent`.
- Client (`init()`, client only, guarded again by a try/catch that disables the integration): `RegisterModelWrappersEvent` wraps the two diagonal blocks with `FramedDiagonalFenceGeometry` / `FramedDiagonalPaneGeometry`, colours and block effects are registered on `ClientLifecycleEvents.CLIENT_STARTED` (`ColorProviderRegistry.BLOCK`, `ClientBlockEffects`).
- Gating: `Platform.isModLoaded("diagonalblocks")`, `loaded` flag set only if `initEarly` succeeded, every access to Diagonal Blocks classes sits in the nested `GuardedAccess` / `GuardedClientAccess` classes. `isFramedFence/isFramedPane` (used by `FramedFenceBlock`/`FramedPaneBlock` for the connection logic) fall back to the plain `instanceof` checks without the mod.
- Untested: client model wrapping / rendering / colour / break particles of the diagonal blocks, diagonal fence/pane connections and shape locking in game, creative tab / recipes for the diagonal items (the diagonal item is the framed item, DB converts it on placement).

### 2.4 Additional Placements 3.0.1.1

- Entrypoint: key `additional-placements-generators` (the key of AP's own `APGenerationTypes`), class `common/compat/additionalplacements/AdditionalPlacementsCompat implements RegistrationInitializer`. AP invokes it itself with `FabricLoader#invokeEntrypoints` (`RegistrationImpl#gatherTypes`), our mod never loads it, so no mod-loaded guard is needed.
- Verified API: `com.firemerald.additionalplacements.generation.{RegistrationInitializer#addGlobalBlacklisters(Consumer<IBlockBlacklister<Block>>),IBlockBlacklister#blacklist(T, Identifier): boolean}`. `Registration#tryApply` (bytecode) skips a block when ANY registered blacklister returns true (`noneMatch`). The blacklister is `block instanceof IFramedBlock`, so no additional placement variants are generated for framed blocks (stairs, slabs, buttons, pressure plates, fence gates, trapdoors, ... all of which extend the vanilla classes).
- Timing: AP's `FabricModEvents#loadRegistry` runs `tryApply` for every block already in the registry and registers `RegistryEntryAddedCallback.event(BLOCK)` for later ones, so the result is independent of the mod init order.
- Dev server proof (`-Pcompat_runtime=diagonalblocks,additionalplacements`): `additionalplacements:minecraft.oak_stairs` exists (AP ids are `<namespace>.<path>`), `additionalplacements:framedblocks_fabric.framed_stairs`, `.framed_pressure_plate` and `.framed_button` are `Unknown block type`; no `framedblocks` id in the generated tag datapack.
- Untested: the client side of AP with framed blocks (never generated, so nothing to render); framed blocks placed next to AP blocks.

### 2.5 AtlasViewer 15.0.0

- Verified API: `xfacthd.atlasviewer.client.api.RegisterSpriteSourceDetailsEvent.EVENT` (a Fabric `Event<RegisterSpriteSourceDetails>`, replaces the NeoForge mod bus event), registrars `PrimaryResourceGetterRegistrar#register(Class, Function)` and `TooltipAppenderRegistrar#register(Class, SourceTooltipAppender)`.
- Used for our sprite sources (`AnimationSplitterSource`, `AreaMaskSource`): primary resource getters and tooltip lines.
- Gating: `Platform.isModLoaded("atlasviewer")` + `Utils.CLIENT_DIST`, `GuardedClientAccess`, any throwable is logged as a warning.
- Untested: the AtlasViewer screen with our sources (needs a client).

### 2.6 Searchables 1.0.4

- Verified API: `com.blamejared.searchables.api.SearchableType.Builder#defaultComponent/build`, `SearchableType#filterEntries(List, String)`, `SearchableComponent.create(String, Function<T, Optional<String>>)`. Searchables has no entrypoints.
- Used for the framing saw screen search (`SearchablesCompat#createSearchHandler`, `SearchEditBox` no-delay flag).
- Gating: `Platform.isModLoaded("searchables")` + `Utils.CLIENT_DIST`, `loaded` flag, falls back to the vanilla search handler.
- Untested: the framing saw search in game.

## 3. Changes in this lane

- `build.gradle` / `gradle.properties`: `compat_runtime` extended with `diagonalblocks`, `additionalplacements`, `atlasviewer`, `searchables`; new version properties `puzzleslib_version`, `diag_fences_version`, `diag_windows_version`. Jade `21.1.6+fabric` kept (a real release for 1.21.11).
- `JeiCompat`: explicit event phase before JEI's own listener.
- `JeiCamoApplicationDummyIngredient`, `AdditionalPlacementsCompat`, `DiagonalBlocksCompat`: TODO markers resolved (documented against the real jars, no behavioural change in the last two besides log texts).
- `docs/port/platform-api.md`: the three `TODO N-K` rows resolved (52 markers left).

## 4. Verification record

| Check | Result |
|---|---|
| `./gradlew compileJava validateAccessWidener --offline --no-daemon` | `BUILD SUCCESSFUL` |
| `runServer` plain | `Done (3.148s)!`, `stop` -> `Stopping the server` ... `All dimensions are saved`, `BUILD SUCCESSFUL`. No `ERROR`; `WARN`: loader resolution (Forge Config API Port recommends modmenu), two `Error loading class: ca/spottedleaf/starlight/...` (optional ScalableLux compat mixins, expected), the offline-mode block |
| `runServer -Pcompat_runtime=diagonalblocks,additionalplacements` (server side mods: Diagonal Blocks, Fences, Windows, Puzzles Lib, Additional Placements) | `Done (1.958s)!`, clean stop, `BUILD SUCCESSFUL`, no `ERROR`. Console commands: `setblock diagonalfences:framedblocks_fabric/framed_fence` and `diagonalwindows:framedblocks_fabric/framed_pane` succeed and `data get block` shows a `framedblocks_fabric:framed_tile` block entity (so `addSupportedBlock` works), `diagonalfences:minecraft/oak_fence` exists (no block entity), `diagonalwindows:framedblocks_fabric/framed_bars` and `diagonalwalls:framedblocks_fabric/framed_wall` are `Unknown block type` (factories disabled as intended), AP: see 2.4. `WARN` of the compat mods: AP mixin targets of Create / client classes not found on a server (expected), AP "Found missing and/or extra tags on generated blocks" (AP's own generated tag datapack, no framed block id involved, AP rebuilds the tags automatically) |
| Bonus: `runServer -Pcompat_runtime=true` (JEI, Jade, AtlasViewer, Searchables and the above on the dedicated server classpath) | `Done (1.812s)!`, clean stop, no `ERROR`, all dev dependencies resolve offline |
| Client behaviour of every integration | NOT run (no client in this lane, belongs to N-F) |

## 5. Manual test checklist (client, N-F)

Dev client with `-Pcompat_runtime=true`.

1. JEI: open the recipe view for the framing saw (category + catalysts: framing saw, powered framing saw), `+` transfer into the saw (the saw transfer handler reports "not implemented" as upstream does), drag a ghost ingredient into the powered saw's slots, look up a framed block's uses / the copy tool (camo crafting display: frame + camo examples, double frames, the cycling camo slots and tooltips), bookmark a camo result. Join a world, reload resources with `F3+T`, rejoin a server: no `NullPointerException` in the camo helper (recipe capture runs before JEI starts its plugins).
2. Jade: point at a framed cube, double block, item frame and a one way window: camo name / double camo lines and the block icon; with Shift (details) if configured; config entries `config.jade.plugin_framedblocks_fabric.*` exist.
3. Diagonal Blocks (+ Fences / Windows): `/give` a framed fence and a framed pane (glass pane), place them diagonally next to each other (no crash, framed diagonal fence/pane block placed, not the vanilla/diag base), camo works, overlay / colours / particles / break effects like the normal framed fence, shape lock toggles, connections between diagonal and normal framed fences / panes, waterlogging, break and re-place. Framed bars and framed wall stay without a diagonal variant. Sneak + empty hand converts to the diagonal variant as Diagonal Blocks does for other blocks.
4. Additional Placements: place a framed stair / slab / button / pressure plate / trapdoor / fence gate: normal framed behaviour, no additional placement variant, none of them rotates to a vertical state. AP's own stairs and slabs still work next to them.
5. AtlasViewer: open the atlas viewer, find the animation splitter and area mask sprite sources of the framed blocks: the tooltip lists texture / frames / sprite / area / offset.
6. Searchables: in the framing saw search field type e.g. `result:cube`-style queries (default component `result`) and a plain text: list filters without the edit box delay; without Searchables the vanilla search behaviour is unchanged.
7. Log: no `Failed to initialize Diagonal Blocks integration`, no `An error occured while initializing AtlasViewer/Searchables integration`, no mixin or class loading errors of `framedblocks_fabric` in the client log with all of the above installed AND with none of them installed (plain client).

## 6. Risks

- The Diagonal Blocks block factory timing was verified on the dev server with the three Diagonal mods in the unspecified Fabric init order of the dev environment. Because the Puzzles Lib listener replays existing registry entries, both orders should work, but only the dev order was run.
- Jade, JEI, AtlasViewer and Searchables are validated at compile time and by loading them on a dedicated server only; none of their client code ran.
- `JeiCamoApplicationDummyIngredient#toDisplay` returns `SlotDisplay.Empty`: the dummy ingredient is always compared with `equals` first by `CamoCraftingHelper`, but a JEI code path that calls `Ingredient#display()` on it directly would see an empty slot.
