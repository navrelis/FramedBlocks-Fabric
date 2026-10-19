# N-C2 contract: config, networking, data maps, recipe sync

Status: implemented, compiles (`compileJava validateAccessWidener` green). Runtime check limited to `./gradlew runServer` up to the EULA prompt (the EULA is not accepted, `run/eula.txt` stays `eula=false`): mod init completes without error, the three config files are created by FCAP (`run/config/framedblocks_fabric-client.toml`, `-devtools.toml`; the SERVER config file is created per world and was not reached), payload types register, both data map types register with the paths below. **Unverified, needs a world (gametest) or a client:** data map loading/resolution counts, `/reload`, sync to a remote client, recipe cache fill (server and client), culling update and sign payload round trips, config screen.

No frozen signature changed. Behavioural changes in `platform.net`: `IPayloadContext.enqueueWork` now runs the task immediately when already on the main thread (as documented) instead of always deferring via `execute`.

## 1. Configs

`ClientConfig`, `ServerConfig`, `DevToolsConfig` were already ported by N-0B and are unchanged: `ModConfigEvents.loading/reloading(MOD_ID)` registered, then `ConfigRegistry.INSTANCE.register(...)` (FCAP v5, the config loads on registration). FCAP 21.11.1 is bundled (`include` in build.gradle line 125, nothing to fix). Server config sync is done by FCAP itself (no own sync payload).

| File | Type | Location |
|---|---|---|
| `framedblocks_fabric-client.toml` | CLIENT | `config/` (also created on a dedicated server by FCAP, harmless) |
| `framedblocks_fabric-devtools.toml` | CLIENT, registered only if `!Utils.PRODUCTION` | `config/` |
| `framedblocks_fabric-server.toml` | SERVER | `<world>/serverconfig/`, loaded when the server starts, synced by FCAP |

Config screen: `FBClient` registers `ConfigScreenFactoryRegistry` (FCAP v5) -> `new ConfigurationScreen(modId, parent)` (unchanged, needs a client to verify).

## 2. Payloads

All registered through `PayloadRegistrar` (`PayloadTypeRegistry.playS2C()/playC2S()`), handlers run on the receiving main thread (Fabric play handlers always do). The AE2 encoder payload is intentionally gone. Ids use `Utils.payloadType(path)` -> `framedblocks_fabric:<path>`.

| Id | Class | Direction | Sender | Handler thread |
|---|---|---|---|---|
| `open_sign_screen` | `ClientboundOpenSignScreenPayload(pos, frontText)` | S2C | the four sign blocks' `useWithoutItem` via `PacketDistributor.sendToPlayer` | client thread, `ClientNetworkHandler` (opens `FramedSignScreen`) |
| `culling_update` | `ClientboundCullingUpdatePayload(chunk, positions)` | S2C | `CullingUpdateTracker.onServerLevelTick` (`START_WORLD_TICK`) via `PacketDistributor.sendToPlayersTrackingChunk` = `PlayerLookup.tracking(level, chunk)` | client thread, `ClientCullingUpdateTracker` |
| `select_framing_saw_recipe` | `ServerboundSelectFramingSawRecipePayload(containerId, recipeIdx)` | C2S | `FramingSawScreen`, `PoweredFramingSawScreen`, JEI `FramingSawTransferHandler` via `ClientPacketDistributor.sendToServer` | server thread (`ServerPlayNetworking` global receiver) |
| `sync_data_maps` | `platform.datamap.DataMapSyncPayload(maps)` | S2C | `DataMapSetup` on `SYNC_DATA_PACK_CONTENTS` | client thread, registered in `DataMapSetup.ClientHooks` |

Notes:
- The chunk z bug of the 1.20.1 culling code is not present: the client uses `ChunkPos.getX(chunk)` / `ChunkPos.getZ(chunk)`, the server `new ChunkPos(long)` / `ChunkPos.asLong(pos)`.
- `ClientPacketDistributor.sendToServer` is client only. A payload sent from `ServerPlayNetworking.send` to a client that cannot receive it is not checked (the mod is required on the client because of the synced camo registry).
- Handler registration for new S2C payloads: `RegisterClientPayloadHandlersEvent#register` (posted by `NetworkSetup.initClient()`); for C2S the handler is passed to `PayloadRegistrar#playToServer`.

## 3. Data maps

Generic loader in `platform/datamap` (`DataMapManager`, `DataMapSetup`, `DataMapAccess`, `DataMapSyncPayload`). NeoForge file format and lookup rules, ids use the mod id namespace:

| Type id | Registry | File (every pack, merged lowest to highest priority) | Value |
|---|---|---|---|
| `framedblocks_fabric:block_camo_rotators` | `minecraft:block` | `data/framedblocks_fabric/data_maps/block/block_camo_rotators.json` | `BlockCamoRotatorPrototype.CODEC` (string or list of property names). No file is committed, datapacks/addons supply it |
| `framedblocks_fabric:sound_event_groups` | `minecraft:sound_event` | `data/framedblocks_fabric/data_maps/sound_event/sound_event_groups.json` (committed in `src/generated/resources`) | `SoundEventGroup.CODEC` (`{type, group}`) |

General path rule: `data/<type namespace>/data_maps/<registry path>/<type path>.json`, with `<registry path>` = registry id path for `minecraft:` registries, `<ns>/<path>` otherwise. Only the type's own namespace is read (the 1.21.1 port read every namespace). A pack written for NeoForge `framedblocks:` must be moved to `framedblocks_fabric`.

File content: `{ "replace": bool, "values": { "<id>" | "#<tag>": value | {"value": value, "replace": bool} }, "remove": ["<id>", "#<tag>"] | {...} }`. Explicit entries win over tag entries within a file, removals run after additions, `replace: true` drops everything from lower priority packs, the per-entry `replace` flag is ignored (entries always replace). Unknown entries are dropped (debug log). Parse errors are logged and the entry or file is skipped.

Lifecycle:
1. `DataMapSetup.init()` (FramedBlocks step 6): posts `RegisterDataMapTypesEvent`, registers the S2C payload, the reload listener `framedblocks_fabric:data_maps` (`ResourceLoader` `SERVER_DATA`, reads the raw files), a `CommonLifecycleEvents.TAGS_LOADED` listener in the phase `framedblocks_fabric:resolve_data_maps` (ordered after the default phase, which runs `onCommonSetup` and registers the camo factories), `SYNC_DATA_PACK_CONTENTS`.
2. TAGS_LOADED on the server (start and every `/reload`): resolve entries and tag entries against the registries, publish the maps, log `Loaded data map '<id>' with N entries` (INFO), then post `DataMapsUpdatedEvent(registryKey)` once per registry with data maps -> `DataMapsSetup.onDataMapsUpdated` -> `BlockCamoRotators.reload()` for `Registries.BLOCK`.
3. `SYNC_DATA_PACK_CONTENTS` (join and after every reload): the cached `DataMapSyncPayload` (values encoded with the type's network codec to NBT) is sent to every remote player. The singleplayer owner is skipped (in-JVM shared static state). Client handler decodes, replaces the maps and posts `DataMapsUpdatedEvent`.
4. TAGS_LOADED on a client: only posts `DataMapsUpdatedEvent` (tags changed, the maps come from the server or the integrated server).

Limits: state is static (one active map set per JVM); not cleared on disconnect. The S2C payload must stay below the vanilla 1 MiB limit (the committed file has 8 sound entries). `DataMapType.isMandatorySync()` is not enforced (the mod is required on both sides anyway).

API for other lanes: `DataMapAccess.getData(holder, type)`, `DataMapAccess.getDataMap(registry, type)` (map keyed by `ResourceKey`); register more types by listening to `RegisterDataMapTypesEvent` before `DataMapSetup.init()`.

## 4. Framing saw recipe sync

Unchanged from N-0B and verified by review (no runtime test possible without a world): `FramingSawRecipeCache.init()` (FramedBlocks step 9) calls `RecipeSynchronization.synchronizeRecipeSerializer(FBContent.RECIPE_SERIALIZER_FRAMING_SAW_RECIPE)`; the server cache is filled on `SERVER_STARTING` and `END_DATA_PACK_RELOAD` (success only) from `RecipeManager#getRecipes`; on a remote client `ClientRecipeSynchronizedEvent` fills the client cache with `getAllOfType(RECIPE_TYPE_FRAMING_SAW_RECIPE)`. Join sync is done by Fabric API itself (recipe-api-v1 8.2.4).

## 5. Shared files touched

None of `FramedBlocks.java`, `FBClient.java`, lang, `fabric.mod.json`, access widener or build.gradle needed an edit. `docs/port/platform-api.md`: the `platform.datamap` rows, the TODO list (three N-C2 entries removed), the per-lane TODO count and the "Entrypoints" step 6 note were updated.

## 6. What other lanes must know

- N-C3: nothing; `ClientPacketDistributor`/`PacketDistributor` signatures are unchanged. JEI transfer handler still sends `ServerboundSelectFramingSawRecipePayload` through `ClientPacketDistributor.sendToServer`.
- N-E1: `FBClient` step 6 (config screen) and step 7 `NetworkSetup.initClient()` need no change. New client S2C handlers go through `RegisterClientPayloadHandlersEvent`.
- N-K: `JeiCompat` / `FramingSawRecipeCache.get(true)` is valid once `ClientRecipeSynchronizedEvent` fired (`isPopulated()`).
- Testers: the data map resolve runs at TAGS_LOADED, i.e. only with a loaded world/server. Verify with a gametest or client: log lines `Loaded data map ... with N entries` (expect `sound_event_groups` = 8, `block_camo_rotators` 0 unless a datapack adds the file), `/reload` repeats them without errors.
