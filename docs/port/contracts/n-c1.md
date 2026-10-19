# N-C1 contract: registration and lifecycle

Status: implemented and verified on a dedicated server (`./gradlew runServer`, "Done" reached, no error/exception from `io.github.xfacthd.framedblocks` / `framedblocks_fabric`). Client paths (menu screens, creative tab position, client-side `TAGS_LOADED`) were NOT run.

N-0B had already carried over the registration layer (`platform/registry/**`, `FBContent`, `FramedRegistries`, `DynamicRegistrySetup`, `common/util/registration/**`, `MenuHelper`). N-C1 verified it at runtime, fixed what the run exposed, and added the rail construction mixin, `MixinSystemReport` and the lifecycle checks. No frozen signature of `platform.registry` / `platform.net.MenuHelper` / `IContainerFactory` changed.

## 1. Init order as implemented (`FramedBlocks#onInitialize`)

1. `ClientConfig.init()`, `ServerConfig.init()`, `DevToolsConfig.init()` (N-C2)
2. `CompatHandler.initEarly()` (Diagonal Blocks block factories; must not touch `FBContent`) (N-K)
3. `FramedRegistries.init()` (creates the synced `framedblocks_fabric:camo_container` registry), `DynamicRegistrySetup.init()` (`DynamicRegistries.registerSynced` for `framedblocks_fabric:block_overlay`)
4. `FBContent.init()`, `registerAll()` in this order: data components, camo container factories, blocks, items, block entity types, menu types, recipe types, recipe serializers, recipe book categories, recipe display types, creative tabs, particle types, loot condition types, loot function types, loot number provider types; then `CustomIngredientSerializer.register(JeiCamoApplicationDummyIngredient.SERIALIZER)`
5. `ModEvents.addListener(...)` for the own add-on events, `TransferSetup/NetworkSetup/DataMapSetup/LightSetup.init()` (lane hooks, unchanged), `extendPoiTypes()`
6. BE load queue, `AttackBlockCallback`/`UseBlockCallback`, `FramingSawRecipeCache.init()` (N-C4b / N-C2, unchanged)
7. Non-production only: `ResourceLoader(SERVER_DATA)` registers `ShapeReloader` and `StateCacheBuilder.CacheReloader`; **new:** `addReloaderOrdering(ShapeReloader, CacheReloader)` (the state caches depend on the shapes, NeoForge ran them in registration order)
8. `*.PREDICATES.initialize()`, `CompatHandler.init()` (N-K)
9. `CommonLifecycleEvents.TAGS_LOADED` -> `onCommonSetup()`: `StateCacheBuilder.ensureStateCachesInitialized()`, `FramedBlueprintItem.init()` (fires `RegisterBlueprintCopyBehavioursEvent`), `CompatHandler.commonSetup()`, `CamoContainerFactories.registerCamoFactories()`
10. `initialized = true`

### `onCommonSetup` timing (measured, dedicated server)

- Runs exactly once, on the `main` thread, after the data pack reload (recipes, advancements, `ShapeReloader`, `CacheReloader` are done) and before the `Server thread` starts (`SERVER_STARTING`), i.e. before any world, chunk or block entity exists.
- The first chunk load already sees initialized state caches (`framedblocks$getCache()` non-null). The cache field is `null` before the setup and `framedblocks$getCache()` throws "called too early", it never silently returns defaults.
- `/reload` fires `TAGS_LOADED` again; the `commonSetupDone` guard turns it into a no-op (verified: "done=true" on the second call).
- Client: `TAGS_LOADED` fires with `client=true` when tags are received on join (and for the integrated server first). Anything that needs the state caches before that must call `StateCacheBuilder.ensureStateCachesInitialized()` itself (already done in `FramedBlockModelDefinition`). Not run on a client.
- In non-production the `CacheReloader` also (re)builds the state caches during every reload.

## 2. Registry ids and namespace

Our mod id is `framedblocks_fabric`; `FramedConstants.MOD_ID` and `Utils.id(...)` already use it, so all registry entries and both custom registries live in that namespace. This is also what the 1.21.1 port did.

| What | Id |
|---|---|
| Camo container factory registry (`FabricRegistryBuilder.createSimple`, `RegistryAttribute.SYNCED`) | `framedblocks_fabric:camo_container` (entries: `empty`, `block`, `fluid`) |
| Block overlay registry (`DynamicRegistries.registerSynced(key, DIRECT_CODEC, DIRECT_CODEC)`) | `framedblocks_fabric:block_overlay`; data path `data/<ns>/framedblocks_fabric/block_overlay/*.json` (24 entries load from `src/generated`) |
| All blocks, items, BE types (52), menus, recipe types/serializers, tab, particles, loot types | `framedblocks_fabric:<name>` |
| Creative tab | `framedblocks_fabric:framed_blocks` (title key `itemGroup.framed_blocks`) |

Both custom registries must be created before `FBContent.init()` (`FramedRegistries.init()` / `DynamicRegistrySetup.init()` come first). Addons register their camo factories into `framedblocks_fabric:camo_container` in their own initializers; `registerCamoFactories()` runs at `TAGS_LOADED` (after all mod initializers) so it sees them.

## 3. Rail construction mixin (`mixin/MixinRailBlockConstruction`, registered in `framedblocks_fabric.mixins.json`)

Cause found by running the server without any probe: `FBContent` registration threw `IllegalStateException: Failed to construct block of type FRAMED_POWERED_RAIL_SLOPE` <- `IllegalArgumentException: Cannot set property EnumProperty{name=shape ...} as it does not exist`. Vanilla 1.21.11 hard-codes the static `SHAPE` property in two places which NeoForge patches to be overridable; the framed rail slopes use `PropertyHolder.ASCENDING_RAIL_SHAPE` (returned from `getShapeProperty()`) instead:

1. The constructors of `RailBlock`, `PoweredRailBlock`, `DetectorRailBlock` register a default state with `SHAPE`/`POWERED`/`WATERLOGGED` via `BlockState#setValue`. The mixin wraps every `setValue` call in these constructors and skips it if the state does not have the property (`state.hasProperty(property)`), so the shape property keeps the first value of its value set, `POWERED` is set by the framed constructors, `WATERLOGGED` and the framed properties by `BlockUtils.configureStandardProperties`. Vanilla and `FramedFancy*RailBlock` (which have all properties) are unaffected.
2. `createBlockStateDefinition()` of the same three classes does `builder.add(SHAPE, ...)`. The mixin wraps the `StateDefinition.Builder#add(Property[])` call and replaces the first entry with `getShapeProperty()`. This only matters for subclasses that call `super.createBlockStateDefinition` with a different shape property (`FramedDetectorRailSlopeBlock`; the powered slope overrides the method without `super`).

The mixin does NOT touch rail behaviour. The probe's `TempMixinRailCtor` was removed (it did the same for step 1 and an unconditional version of step 2).

What N-C4b must know:
- Still open and owned by N-C4b: the `shape` property is still hard-coded in `PoweredRailBlock#findPoweredRailSignal`/`isSameRailWithPower` (`state.getValue(SHAPE)` fails for slopes; see `MixinPoweredRailBlock`/`IPoweredRailBlock.getRailKind` in the 1.21.1 port), in `RailState` (`isValidRailShape` checks, see `MixinRailState` there), `DetectorRailBlock`'s `SHAPE` reads, and in minecart movement. Vanilla `PoweredRailBlock` has no `isPoweredRail` flag; the rail kind has to come from the block class/identity.
- The leftover no-arg `protected void registerDefaultState() { }` methods in `FramedPoweredRailSlopeBlock` and `FramedDetectorRailSlopeBlock` are dead code (no vanilla caller, they lost `@Override`); the default state is fixed by this mixin. They can be deleted.
- Mixin style: mixinextras `@WrapOperation`, targets by name only (no `@Local`), covered by `defaultRequire: 1`.

## 4. Crash report section

`mixin/MixinSystemReport` (kept from the stopped attempt after review): `@Inject(<init>, RETURN)` on `net.minecraft.SystemReport` adds the "FramedBlocks BlockEntity Warning" detail when `FramedBlocks.isInitialized() && ServerConfig.VIEW.allowBlockEntities()`. Verified by creating a `SystemReport` with the flag on (section present) and off (absent). The `isInitialized()` flag is a plain static so the mixin loads no config or registry class before the mod is initialized (`SystemReport` is also created during bootstrap).

## 5. Other N-C1 resolutions

- `FramingSawRecipeAdditive` (TODO N-C1): the AW access to `Ingredient#values` works; 31 tag-based additives are detected from the shipped recipes, `getCustomIngredient()` replaces `isCustom()`. TODO marker removed.
- `FramedCreativeTab`: no Fabric API positions a tab (`ItemGroupHelper` appends mod tabs after all vanilla category tabs in registration order), `withTabsBefore(SPAWN_EGGS)` cannot be restored. Accepted deviation, documented in the Javadoc (same as the 1.21.1 port).
- `BlockEntityType.OP_ONLY_CUSTOM_DATA` replacement (AW) verified: framed sign type is contained, vanilla entries kept. POI (`extendPoiTypes`) verified: `PoiTypes.forState(framed lightning rod)` is the lightning rod POI.
- Menus: `MenuHelper.createPosMenuType`/`openMenu` (`ExtendedScreenHandlerType<BlockPos>`) register without error; the open flow itself needs a client and was not run. `IContainerFactory` unchanged.
- Dev-only warning "Untranslated Item Tags" for `framedblocks_fabric:complex_wrench` fixed with a lang entry.

## 6. What other lanes must know

- N-C2: nothing in `FBContent` depends on configs beyond what step 1 loads first; keep config registration before step 4. `NetworkSetup`/`DataMapSetup` hooks are called after `FBContent.init()` (step 5).
- N-C3: `TransferSetup.init()` runs after content registration. `CamoContainerFactories.registerCamoFactories()` (at `TAGS_LOADED`) already calls `ItemCapabilityHelper.getCapability(...)` only lazily inside predicates.
- N-C4b: see section 3; the BE load queue and event registrations were not touched.
- N-K: `CompatHandler` call order is unchanged (`initEarly` -> registries/content -> `init` -> `commonSetup` at `TAGS_LOADED`). `DiagonalBlocksCompat.commonSetup` uses `RegistryEntryAddedCallback.allEntries`, which is safe at `TAGS_LOADED` (all mods initialized).
- Dedicated-server testing: the default port 25565 is shared between parallel worktrees; set `server-port` in `run/server.properties` of your worktree. Send console commands only after the "Done" line (a command sent during startup fails with "unexpected error").
