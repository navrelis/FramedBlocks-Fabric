# N-C5 contract: per-position light emission

Owner: N-C5. Fabric 1.21.11 replacement for NeoForge's `AuxiliaryLightManager` (`level.getAuxLightManager(pos)`) and the NeoForge light hooks `IBlockExtension#getLightEmission(state, level, pos)`, `#hasDynamicLightEmission(state)` and `#onBlockStateChange(level, pos, old, new)`. Port of the 1.21.1 port's `platform/light` + `mixin/light` (decisions: "Light" and session 7 O1 in `.knowledge/decisions.md` of the 1.21.1 checkout), re-targeted to 1.21.11 and cross-checked against the NeoForge 21.11.13 patched sources (`F:/wt/nf12111/build/moddev/artifacts/neoforge-21.11.13-beta-sources.jar`).

## 1. Design

- The cached `BlockState#getLightEmission()` of framed blocks stays at the value declared by the block (0, torches/lanterns their own value). Every vanilla reader in the light path is adjusted by a mixin to ask `IFramedBlock#getLightEmission(state, level, pos)` instead (NeoForge does the same with its patched readers).
- `IFramedBlock#getLightEmission` (unchanged upstream code) returns 0 unless the state has `GLOWING`, otherwise the value stored for the position through `AuxLightAccess.get(level, pos).getLightAt(pos)`.
- The store is per chunk: `AuxLightMap`, a volatile field on every `ChunkAccess` (`MixinChunkAccess`), null while the chunk has no emission. One `byte[4096]` per section with at least one emitting position, allocated lazily, released when the section count drops to 0.
- `AuxLightAccess.get(level, pos)` returns the chunk's `ChunkAuxLightManager` (one stateless instance per chunk, no allocation per call). Resolution: `ChunkAccess` directly (light engine), `Level` via `getChunkSource().getChunkNow()` (never loads or blocks; on the server only from the server thread, otherwise null), any other `LevelReader` via `getChunk(x, z, EMPTY, false)`, `AuxLightLevelSource` (client `RenderSectionRegion`) via its level. `ImposterProtoChunk` delegates to its wrapped `LevelChunk`.
- `setLightAt` is only accepted on full chunks (`LevelChunk`, as in NeoForge). On a change it marks the chunk unsaved and queues `getLightEngine().checkBlock(pos)` after the write (identical to NeoForge's `LevelChunkAuxiliaryLightManager#setLightAt`).
- Light engine side: block light sources are found by the `findBlockLightSources` predicate (now also `hasDynamicLightEmission`), their emission comes from `IFramedBlock#getLightEmission(state, lightChunk, pos)`. A change of `hasDynamicLightEmission` (GLOWING) counts as a light property change, so `LevelChunk#setBlockState` queues the light check.
- Removal: `LevelChunk#removeBlockEntity` and the replacement of a block entity by another instance in `LevelChunk#setBlockEntity` clear the stored value (exactly the two places NeoForge does). Breaking the block additionally changes the state to a non-dynamic one, which queues a check on its own.
- Load: the server rebuilds the store from the chunk's framed block entities in `registerAllBlockEntitiesAfterLevelLoad` (block entities are authoritative; mismatches, e.g. structure templates placed during world generation, get their light re-checked). The client rebuilds it after `replaceWithPacketData` without light checks (the server sends light data). NeoForge syncs its store with a payload instead; rebuilding from the synced block entities gives the same result without a packet. `DelegatingFramedBlockEntity`s are unwrapped.
- Persistence: the store is saved with the chunk (needed when a stored chunk with invalid light is lit again before its block entities exist, e.g. after an upgrade).

## 2. Threading (decision O1, unchanged from 1.21.1)

| Actor | Thread | Access |
|---|---|---|
| `setLightAt`, `AuxLight.set/rebuild`, removal hooks, `copyOf` snapshot | server thread / client thread (owner of the level) | write / read |
| `SerializableChunkData#write` | IO worker | reads only the immutable snapshot taken by `copyOf` on the server thread |
| `SerializableChunkData#parse/read` | chunk load workers | installs the store into a chunk that is not yet published |
| `BlockLightEngine`, ScalableLux engines | server light worker(s), client thread | read |
| Section compile (`RenderSectionRegion`, `getLightColor`) | client compile threads | read |

- Single writer per chunk (owner thread). Readers never lock: single bytes cannot tear, a racing read sees the old or the new value. Section arrays are published with `setRelease`/`getAcquire`, the store itself through the volatile chunk field.
- Every write is followed by a `checkBlock` queued by the writer; the queue hand-off orders the write before the check, so the engine settles on the new value.
- No write path runs on a light worker: the light mixins only read. Off-thread writes on the server are dropped (`getChunkNow` returns null off the server thread); the chunk-load rebuild repairs anything missed.
- `MixinBlockLightEngine` and the ScalableLux mixins keep a scratch `MutableBlockPos` per engine instance; an engine instance is used by one thread at a time.

## 3. Data format on disk

Chunk NBT root key `framedblocks_fabric:aux_light` (same key and layout as the 1.21.1 Fabric port, so its worlds keep their data), only written when the chunk has an emission:

```
"framedblocks_fabric:aux_light": {
    pos:   LongArray  // absolute BlockPos#asLong() of each emitting position
    light: ByteArray  // emission 1..15, same index as pos
}
```

On load, positions outside the chunk or its height range and values <= 0 are dropped, values are clamped to 15; mismatched array lengths use the shorter one. If the key is missing or broken, the store stays empty until the block entity rebuild. Not compatible with NeoForge's `neoforge:aux_lights` (ListTag of `{pos: long, level: byte}`), irrelevant because the mod ids differ.

## 4. Mixins (`framedblocks_fabric.light.mixins.json`, `required: false`, `defaultRequire: 1`)

Targets verified with `javap -p -c` against the 1.21.11 named jar `.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-98f85d3dde/1.21.11-loom.mappings.1_21_11.layered+hash.1829584439-v2/*.jar` (method descriptors, private lambda names, that each `@At` target occurs in the method and its argument order). Loom 1.18 remaps mixins with tiny-remapper (no refmap is generated), so the compile does not check targets; runtime application has not been run (see risks).

| Class | Target | Injection | Why | Required |
|---|---|---|---|---|
| `InvokerLightEngine` | `LightEngine#getChunk(II)LightChunk` | `@Invoker` | cached chunk lookup for the emission mixins | yes |
| `MixinBlockLightEngine` | `BlockLightEngine#getEmission(JLBlockState;)I` | `@ModifyExpressionValue` on `BlockState#getLightEmission()I` | per-position emission in `checkNode`/`propagateDecrease` | yes |
| `MixinBlockLightEngine` | `BlockLightEngine#method_51532(BlockPos, BlockState)V` (lambda in `propagateLightSources`) | `@ModifyExpressionValue` on `getLightEmission()I` | per-position emission when a chunk is lit from scratch | yes |
| `MixinChunkAccess` | `ChunkAccess` | `implements AuxLightHolder`, `@Unique` volatile store + manager | per-chunk store | - |
| `MixinChunkAccess` | `ChunkAccess#method_51523(BlockState)Z` (static predicate of `findBlockLightSources`) | `@ModifyReturnValue` | `hasDynamicLightEmission` states are light sources (NeoForge patch) | yes |
| `MixinImposterProtoChunk` | `ImposterProtoChunk` (`@Shadow wrapped`) | `implements AuxLightHolder` (delegation) | engine and serializer see full chunks through the wrapper | - |
| `MixinLightEngine` | `LightEngine#hasDifferentLightProperties(BlockState, BlockState)Z` (static, 2 args since 1.21.2) | `@ModifyReturnValue` | GLOWING change queues a light check (`LevelChunk/ProtoChunk#setBlockState`) | yes |
| `MixinLevelChunk` | `LevelChunk#<init>(ServerLevel, ProtoChunk, PostLoadProcessor)` | `@Inject TAIL` | carry the store over on proto -> full promotion | yes |
| `MixinLevelChunk` | `LevelChunk#removeBlockEntity(BlockPos)V` | `@Inject TAIL` | clear on removal (NeoForge patch) | yes |
| `MixinLevelChunk` | `LevelChunk#setBlockEntity(BlockEntity)V` | `@Inject` after `BlockEntity#setRemoved()V` (only call in the method: replaced instance) | clear on replacement (NeoForge patch) | yes |
| `MixinLevelChunk` | `LevelChunk#registerAllBlockEntitiesAfterLevelLoad()V` | `@Inject TAIL` | server rebuild + light re-check of differences | yes |
| `MixinLevelChunk` | `LevelChunk#replaceWithPacketData(FriendlyByteBuf, Map, Consumer)V` | `@Inject TAIL` | client rebuild | yes |
| `MixinSerializableChunkData` | `SerializableChunkData` (record) | `@Unique` snapshot field (same pattern as Fabric API's attachment `SerializableChunkDataMixin`) | carry the store from `copyOf` (server thread) to `write` (IO worker), from `parse` to `read` | - |
| `MixinSerializableChunkData` | `copyOf(ServerLevel, ChunkAccess)`, `write()CompoundTag`, `parse(LevelHeightAccessor, PalettedContainerFactory, CompoundTag)`, `read(ServerLevel, PoiManager, RegionStorageInfo, ChunkPos)ProtoChunk` | `@Inject RETURN` each | persistence | yes |
| `MixinLevelBlockStateChange` | `Level#setBlock(BlockPos, BlockState, II)Z` | `@WrapOperation` on `Level#updatePOIOnBlockStateChange(BlockPos, BlockState, BlockState)V` | calls `IFramedBlock#onBlockStateChange(level, pos, old, new)` right after the POI update, where NeoForge calls `newState.onBlockStateChange(...)` (both sides, after neighbor/shape updates) | yes |
| `compat.MixinBlockStarLightEngine` | `@Pseudo ca.spottedleaf.starlight.common.light.BlockStarLightEngine`: `checkBlock`, `calculateLightValue`, `getSources` (2x), `lightChunk` (2x) | `@WrapOperation`/`@ModifyExpressionValue`, `remap = false` | ScalableLux engine reads `getLightEmission()` directly | no (`require = 0`) |
| `compat.MixinStarLightEngine` | `@Pseudo ca.spottedleaf.starlight.common.light.StarLightEngine#performLightDecrease` | `@WrapOperation` + `@Local(name = offX/offY/offZ)` | re-propagation of framed sources on decrease | no (`require = 0`) |
| `client.MixinLevelRendererLight` | `LevelRenderer#getLightColor(LevelRenderer$BrightnessGetter, BlockAndTintGetter, BlockState, BlockPos)I` (static) | `@ModifyExpressionValue` on `getLightEmission()I` | packed light raised to the per-position emission (NeoForge patch); used by vanilla and Indigo terrain | yes |
| `client.MixinRenderSectionRegion` | `RenderSectionRegion` (`@Shadow level`) | `implements AuxLightLevelSource` | render regions do not copy chunks, the store is read from the level (NeoForge: `getAuxLightManager` on the region) | - |

Compat decisions:
- ScalableLux: has Fabric builds for 1.21.11 (Modrinth: `0.1.6+fabric.c25518a` for 1.21.9-1.21.11, `0.3.0-alpha.0.3+1.21.11`), so the 1.21.1 compat mixins are kept. Their target names and descriptors were checked against the cached 1.21.1 builds 0.1.0.1 and 0.3.0-alpha.0.7 (identical signatures in both); the 1.21.11 jars were not downloaded. All injectors are `require = 0`: if they do not match, framed blocks only lose their camo light under ScalableLux.
- Starlight: no 1.21.11 Fabric build exists, its package is the one ScalableLux uses, nothing extra.
- Sodium: not covered (no 1.21.11 Sodium jar available to verify against). Sodium reads light from the level light engine, which is correct; only its render-time `PlatformBlockAccess#getLightEmission` (Fabric impl `FabricBlockAccess`, returns the cached `getLightEmission()`) is not per-position, which matters only while client light data lags behind and for its AO luminance flag. Candidate follow-up (N-K): `@Pseudo` `@ModifyReturnValue` on `net.caffeinemc.mods.sodium.fabric.block.FabricBlockAccess#getLightEmission` plus an `AuxLightLevelSource` mixin on Sodium's `LevelSlice`.

## 5. N-C5 contract for N-C4b (and anyone changing camo / glowing / block entities)

Light is correct as long as these hold:

1. **Camo or glowing change on the server**: go through `FramedBlockEntity#setCamo(...)` / `setGlowing(...)` (they call `doLightUpdate()` when `getLightValue()` changed, then `updateDynamicStates(..., updateLight = true, ...)` so `GLOWING` matches). Any new path that changes what `getLightValue()` returns must do the same two steps on the server thread. `GLOWING == false` forces emission 0 whatever the store holds.
2. **BE load (server)**: `FramedBlockEntity#onLoad()` must be driven by `FreshBlockEntityQueue` (next tick start). It calls `doLightUpdate()` for glowing blocks and camos with light (`forceLightUpdate`), which covers block entities placed by copying state + NBT into a loaded chunk (structure blocks, `/place`, schematic mods). Chunk loads are additionally covered by the rebuild; do not rely on the rebuild for anything else.
3. **BE load (client, chunk packet)**: the camo and glowing flag must be applied synchronously while `LevelChunk#replaceWithPacketData` runs (vanilla's `loadWithComponents` call inside it, i.e. the `handleUpdateTag` dispatch). The store is rebuilt at the end of that method from `getAuxLightEmission()`; data applied later is not picked up until the next `doLightUpdate()`.
4. **BE update packet (client)**: dispatch `ClientboundBlockEntityDataPacket` to `FramedBlockEntity#onDataPacket`/`NetworkValueInput.handleUpdatePacket` so `finishUpdatePacket()` calls `doLightUpdate()` when the light value changed (client-side light check).
5. **Removal / replacement**: nothing to call; `removeBlockEntity` / `setBlockEntity` replacement and the state change are handled by the mixins. Do not clear the store by hand from other threads.
6. **Delegating BEs** (`DelegatingFramedBlockEntity`): must delegate NBT loading to the wrapped BE before `registerAllBlockEntitiesAfterLevelLoad` (vanilla order: `runPostLoad` first), the rebuild reads `unwrap().getAuxLightEmission()`.
7. **Threads**: `setLightAt`/`removeLightAt`/`doLightUpdate()` only on the server or client thread. Reading (`getLightAt`, `IFramedBlock#getLightEmission`) is safe anywhere.
8. **onBlockStateChange**: `IFramedBlock#onBlockStateChange` is now called after every successful `Level#setBlock` with a framed new state (both sides). Do not add a second dispatcher (the 1.21.1 port had one on `LevelChunk#setBlockState` in the main config; it must not be ported).
9. `IFramedBlock#hasDynamicLightEmission` / `getLightEmission` are now invoked from the light worker thread and from `hasDifferentLightProperties` for every framed state: overrides must not touch level state beyond reading and must not throw (the default reads `GLOWING`, which `BlockUtils.REQUIRED_STATE_PROPERTIES` guarantees on every framed block).

### Notes for other lanes
- N-B1: `AuxLight.isGlowing(state)` is the non-throwing GLOWING check (the 1.21.1 `ModelBridge`/`FramedDoubleBlockModel` used it). Indigo's AO switch (`BlockRenderInfo#defaultAo`) and vanilla `ModelBlockRenderer#tesselateBlock` use the cached emission (0), so glowing framed blocks keep AO, while NeoForge turns AO off for them unless the client config `forceAoOnGlowingBlocks` is set; honouring that config is render-side work (e.g. part AO off when glowing and not forced).
- N-T: `AuxLightStoreTests` and `LightSourceTests` are ported to the Fabric 1.21.11 game test API (`net.fabricmc.fabric.api.gametest.v1.GameTest`). `LightSourceTests` is now a single test (`allNonEmittingBlockTypes`, structure `framedblocks_fabric:lightsourcetests.box`, one block type per tick, failures collected) because the API has no test generators; self-emitting types are excluded by cached emission > 0 (now also the copper torches/lanterns). They use the public `TestUtils.applyCamo/clickWithItem/assertBlockLightEmission` and `AuxLight.getEmission/get/set/save/load`. The rest of the game test source set did not compile at the time of writing (old `FabricGameTest` API, about 630 errors in other files).

## 6. Manual in-game checklist

Run in a dev client (Indigo) and once with `-Pcompat_runtime=sodium`; optionally with ScalableLux in the mods folder.

1. Glowing camo: place a framed cube in a dark room, apply glowstone: light 15 at the block, falls off by 1 per block; F3 shows block light 15 next to it. Repeat with a framed slab, a double block (both halves, one glowing), a framed door (two halves).
2. Camo change: glowstone -> sea lantern (15 -> 15), -> crying obsidian (10), -> magma block (3), -> stone (0): light follows every step, no leftovers.
3. Glowstone dust (glowing modifier) without camo: 15; then non-solid camo (glass) and solid camo (granite): stays 15; removing the camo keeps 15.
4. Break the glowing block: light disappears completely (no dark/bright ghost spot). Replace it directly with another framed block (e.g. `/setblock ~ ~ ~ framedblocks_fabric:framed_slab`) and with a vanilla block: no residual light.
5. Relog (singleplayer save and quit, reopen): all lights identical, no flicker on load.
6. Chunk reload: walk out of render/simulation distance and back (or `/forceload` off + teleport away and back): lights identical. Also with a world where light data is invalidated (open the world with an older save of the same chunks or delete a region's light by `--forceUpgrade --eraseCache`): framed lights are recomputed.
7. Neighboring sources: put a torch next to a glowing framed block, remove the torch: the framed block's light stays (decrease re-propagation).
8. Multiplayer (dedicated server dev run or LAN): second client sees the same light; client-side block changes next to the glowing block do not darken it.
9. Sodium: steps 1, 4, 5 with Sodium; rendering brightness of the glowing block and its neighbors matches Indigo (known difference: AO on the glowing block itself).
10. Log check: no `FramedBlocks light mixins were not applied` error and no mixin apply warnings for `framedblocks_fabric.light.mixins.json` in the log.
