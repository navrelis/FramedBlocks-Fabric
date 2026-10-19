# N-C3 contract: item / fluid / energy transfer

Status: implemented. Verified by the ported game tests (section 7) and a mod-init run of the dedicated server up to the EULA prompt; no world-level run on a client or a full dedicated server was done (the EULA is not accepted).

## 1. Architecture

`platform.transfer` keeps NeoForge-named stand-ins (`ResourceHandler<ItemResource|FluidResource>`, `Transaction`, `ItemAccess`, `ItemStacksResourceHandler`, ...) so the upstream-derived mod code is unchanged. The stand-ins sit on top of the Fabric Transfer API; the Fabric side only ever sees stateless adapters.

| Stand-in | Fabric counterpart / how it is implemented |
|---|---|
| `Transaction`, `TransactionContext` | wrap `net.fabricmc.fabric.api.transfer.v1.transaction.Transaction/TransactionContext` (`fabric()` gives the Fabric context) |
| `ItemResource`, `FluidResource` | `ItemVariant`, `FluidVariant` (`of(variant)`, `toVariant()`) |
| `ItemStacksResourceHandler`, `FluidStacksResourceHandler`, `SimpleEnergyHandler` | **leaf handlers**: own the state, own the `SnapshotParticipant`s (one per slot/tank/energy buffer, via the package-private base `TrackedParticipant`) |
| `DelegatingResourceHandler`, `ExternalItemResourceHandler`, `CompoundStorageBlockItemResourceHandler` | pure delegation to leaf handlers, no state, no participants |
| `VanillaContainerWrapper` | stateless view over `InventoryStorage.of(container, side)` (Fabric owns the one participant per container slot and the special logic for hoppers, chiseled bookshelves, ...) |
| `ItemResourceHandlerStorage` | stateless Fabric `SlottedStorage<ItemVariant>` view of any item `ResourceHandler` (slot views forward to the indexed calls); returns the `InventoryStorage` directly for a `VanillaContainerWrapper` |
| `FluidResourceHandlerStorage` | stateless Fabric `Storage<FluidVariant>` view of a fluid `ResourceHandler` (floors droplets to millibuckets) |
| `FabricFluidStorageHandler` | the reverse: consumes any Fabric `Storage<FluidVariant>` (bucket, bottle, other mods) as a fluid `ResourceHandler` |
| `ItemAccess.forStack(stack)` (`StackItemAccess`) | leaf: modifies the given stack in place, own participant (snapshot = count + component patch) |
| `ItemAccess.forPlayerInteraction`, `ItemAccess.of(ctx)` (`ContextItemAccess`) | stateless view of a `ContainerItemContext` (`forPlayerInteraction`: overflow into the inventory, creative never consumes) |
| `ItemAccessContext` (package-private) | the reverse: an `ItemAccess` as a `ContainerItemContext`, used to query `FluidStorage.ITEM` for an access which is not Fabric-backed (crafting simulation, `forStack`) |
| `ItemAccessFluidHandler` | single tank in a data component; every change is an exchange (extract one item + insert the modified item) on the `ItemAccess` in a nested transaction. No state of its own, hence no participant: the `ItemAccess` is the leaf that rolls back |
| `FluidUtil.interactWithFluidHandler` | `FluidStorageUtil.interactWithFluidStorage(FluidResourceHandlerStorage.of(handler), player, hand)` |
| `ItemCapabilityHelper` | Fluid item capability: providers registered through `RegisterCapabilitiesEvent` first, then Fabric `FluidStorage.ITEM`; other item capabilities: an `ItemApiLookup` with the capability's id/type/context type |
| `RegisterCapabilitiesEvent` + `TransferSetup` | collector + binder, see section 3 |

### Transaction.open(null) / openRoot()

Fabric's `Transaction.openOuter()` throws while any transaction is active on the thread. NeoForge code (and this mod: saw tick, camo application, `Utils.extractOneFromItemAccess`) opens "root" transactions freely, including from within other transfer code. `Transaction.open(null)` and `openRoot()` therefore open an outer transaction if none is active and otherwise nest into `Transaction.getCurrentUnsafe()` (so a "simulation" `open(null)` + close rolls back only itself, and a committed one is committed/aborted with the enclosing transaction and notifies on the enclosing final commit). While a transaction is closing they throw (Fabric forbids opening one then, change notifications must not open transactions).

## 2. Transaction / snapshot rules

1. Snapshots only in leaf handlers (and `StackItemAccess`). Adapters (`ItemResourceHandlerStorage`, `FluidResourceHandlerStorage`, `RebornEnergyStorage`, `FabricFluidStorageHandler`, `ContextItemAccess`, `ItemAccessContext`) are stateless, so any number of adapters of the same handler in one transaction roll back correctly.
2. A leaf calls `participant.touch(tx.fabric())` before each modification of a slot. `touch` records a copy of the state at the first modification in the outermost transaction (`TrackedParticipant.original`) and takes the normal Fabric snapshot of the current nesting level.
3. Leaves never mutate stacks in place; they replace the entry (`stacks.set(index, newStack)`), so the snapshot copy and any stack handed out earlier stay valid.
4. `onContentsChanged(index, previous)` / `onEnergyChanged(previous)` are only called (a) from `SnapshotParticipant.onFinalCommit()` of the outermost transaction (once per slot, only if the state really differs from the state before the transaction, with that previous state), or (b) by the direct setters `set(index, resource, amount)` which bypass validation and transactions (menus, `clearContent`, loading).
5. Abort restores silently (`readSnapshot` just writes the state); nothing notifies. Notifications run in Fabric's `OUTER_CLOSING` phase: they must not open transactions (none of the mod's notification handlers do: `BlockEntity#setChanged`, recipe re-check, tank sync).
6. Index-less `insert(resource, amount, tx)` / `extract(resource, amount, tx)` are interface defaults which loop over the indexed calls (plain slot order as in NeoForge; an empty resource or a negative amount throws `IllegalArgumentException`). Per-slot restrictions (`isValid`, `ExternalItemResourceHandler#canExtract`, the powered saw result slot) are therefore enforced for every access path, including a Fabric pipe using `ItemResourceHandlerStorage.insert/extract`.
7. Direct modification inside an open transaction is not supported (as in Fabric).

## 3. Registered lookups (`CapabilitySetup` -> `TransferSetup.init()`, after `FBContent` registration)

Every block lookup returns nothing for a block entity with `isRemoved()`.

| Capability | Block entity / item | Sides | Bound to |
|---|---|---|---|
| `Item.BLOCK` | `BE_TYPE_FRAMED_SECRET_STORAGE` (`getItemHandler()`) | all, incl. null | `ItemStorage.SIDED` |
| `Item.BLOCK` | `BE_TYPE_FRAMED_CHEST` (`getChestItemHandler(true)`, resolves the single or double layout on every query) | all | `ItemStorage.SIDED` |
| `Item.BLOCK` | `BE_TYPE_POWERED_FRAMING_SAW` (`getExternalItemHandler()`: all slots insertable if valid, only the result slot extractable) | all except `UP` | `ItemStorage.SIDED` |
| `Item.BLOCK` | `BE_TYPE_FRAMED_CHISELED_BOOKSHELF`, `BE_TYPE_FRAMED_HOPPER` (`VanillaContainerWrapper.of(be)`) | all | `ItemStorage.SIDED` (the `InventoryStorage` itself) |
| `Fluid.BLOCK` | `BE_TYPE_FRAMED_TANK` | all | `FluidStorage.SIDED` |
| `Fluid.ITEM` | `BLOCK_FRAMED_TANK` item (`ItemAccessFluidHandler`, 16 buckets) | - | `FluidStorage.ITEM` (and direct provider for `ItemCapabilityHelper`) |
| `Energy.BLOCK` | `BE_TYPE_POWERED_FRAMING_SAW` | all except `UP` | Team Reborn `EnergyStorage.SIDED`, **only if `team_reborn_energy` is loaded** (`EnergyCompat` -> `RebornEnergyCompat`, the TR classes are never touched otherwise); insertion only, `supportsExtraction()` is false |

Powered saw: the internal energy buffer stays; the server config `poweredSawRequiresEnergy` (default false, added to `ServerConfig`/`ExtConfigView`, see section 8) decides whether crafting consumes/needs energy. With it false the saw works without any energy mod and the menu shows a full buffer. In non-production environments the saw still inserts energy into itself every tick (existing `INSERT_ENERGY_DEBUG`), so tests of the energy buffer run synchronously.

### `invalidateCapabilities` (chest)

`FramedChestBlockEntity#setBlockState` calls `ItemCapabilityHelper.invalidateCapabilities(this)` when facing or chest type change (NeoForge: drop the cached handler of the BE, because the double/single layout changed). It stays a no-op, which is correct on Fabric: `BlockApiLookup` providers are called on every query; `BlockApiCache` caches only the provider and the block entity (invalidated by Fabric itself when the block state or block entity changes), never the returned API. The chest provider is `getChestItemHandler(true)`, which recomputes the layout from the current block states on each call, and the `CompoundStorageBlockItemResourceHandler` it returns is never retained by the mod. A consumer that kept a returned storage across a change of the chest layout keeps the old layout, which is the same rule as for any Fabric storage.

## 4. Fluid unit rules

- Inside the mod everything is millibuckets (`FluidStack`, `FluidResource` handlers, `FluidType.BUCKET_VOLUME = 1000`). The Fabric API uses droplets, `FluidType.DROPLETS_PER_MB = 81`.
- Handler -> Fabric (`FluidResourceHandlerStorage`): requested droplets are floored to whole millibuckets (< 81 droplets => 0); the returned amount is `mB * 81`, so it is always an exact multiple. Views report `amount * 81` / `capacity * 81`.
- Fabric -> handler (`FabricFluidStorageHandler`): `mB * 81` is requested in a **nested** transaction; if the storage moved a number of droplets that is not a multiple of 81 (water bottle: 27000 droplets = 333.33 mB, nothing else is possible with a bottle), the nested transaction is aborted and 0 is returned: no fraction of a millibucket is created or destroyed. A bottle thus can never be drained into / filled from a millibucket handler.
- `FabricFluidStorageHandler` shape: at least one tank (empty if the storage has no view, e.g. an empty bucket), `isValid` always true (the storage decides on insert), a blank variant is never exposed (`FluidResource.EMPTY`; amounts below 81 droplets read as empty), index-less operations go directly to the storage, an indexed insert is forwarded as an index-less insert.
- Bucket interactions (`FluidUtil`) are a single Fabric transaction: the tank notifies exactly once on commit, a failed interaction changes nothing.

## 5. How the review findings are implemented

| # | Finding | Where |
|---|---|---|
| 1 | `DelegatingResourceHandler` must not forward index-less ops | `platform/transfer/DelegatingResourceHandler.java` (only the indexed methods are overridden, lines 58-67); the defaults in `ResourceHandler#insert/extract(resource, ...)` loop over the indexed calls, so `ExternalItemResourceHandler#extract(slot, ...)` (final, `canExtract`) cannot be bypassed; the Fabric adapter calls the same defaults / the indexed slot calls. Test: `TransferTests#sawExternalHandlerOnlyExposesTheResult` |
| 2 | `ResourceHandlerSlot` cache + `setChanged()` write-back | `platform/transfer/ResourceHandlerSlot.java` (`cachedStack`, `getItem()` line 41, `setChanged()` line 82). Test: `resourceHandlerSlotWritesBackInPlaceChanges`, `storageMenuShiftClickMovesWithoutLossOrDuplication` (real `FramedStorageMenu#quickMoveStack`) |
| 3 | snapshots only in leaf handlers, notify on final commit with the depth-0 previous state | `TrackedParticipant` (original recorded at the first modification of the outermost transaction, `onFinalCommit` line 67), used by `ItemStacksResourceHandler#SlotParticipant`, `FluidStacksResourceHandler#TankParticipant`, `SimpleEnergyHandler#EnergyParticipant`; `ItemAccess.StackItemAccess#Participant` is a plain `SnapshotParticipant`; `ItemAccessFluidHandler` has no own state (section 1). Adapters hold nothing |
| 4 | droplets = mB * 81, floor in, nested transaction + abort when not a multiple of 81, `FluidStorage.ITEM` wrapper rules | `FluidType`, `FluidResourceHandlerStorage`, `FabricFluidStorageHandler` (section 4). Tests: `tankDropletRounding`, `tankBucketInteractionNotifiesOnce` (bottle), `fluidCamoFromContainersDoesNotDupe` |
| 5 | `ItemAccess` <-> `ContainerItemContext` | `ItemAccess.forPlayerInteraction` -> `ContainerItemContext.forPlayerInteraction`; `ContextItemAccess` (Fabric -> stand-in), `ItemAccessContext` (stand-in -> Fabric); `StackItemAccess` = in-place `SnapshotParticipant`; tank item through `FluidStorage.ITEM.registerForItems` in `TransferSetup#bindItem` |
| 6 | `VanillaContainerWrapper` = `InventoryStorage.of`, `isRemoved` guard, TR only if loaded, init order, `Transaction.open(null)` | `VanillaContainerWrapper`; `TransferSetup#bindBlockEntity` (line 73/85) and `RebornEnergyCompat` (line 36); `EnergyCompat#init` checks `Platform.isModLoaded("team_reborn_energy")`; `FramedBlocks#onInitialize` calls `TransferSetup.init()` after `FBContent.registerAll()` (unchanged, N-C1 order); `Transaction#openRoot` nests into the current Fabric transaction (section 1) |

Additional fix found on the way: `ItemResource#toStack` built the stack with `Holder.direct(item)`, which fails all tag checks (`Ingredient` tests of the saw, recipe matching); it now uses `item.builtInRegistryHolder()`.

## 6. Fluid camo and tank item

- `FluidCamoContent` already had the 1.21.11 replacements (legacy block for explosion resistance and light emission, `Fluid#isSame` for the overlay, `FluidType.getDescription` for the name); verified by compile only (no TODO left).
- Application (`FluidCamoContainerFactory#applyCamo`): the handler comes from `itemAccess.getCapability(Fluid.ITEM)`; consumption is `handler.extract(tank, resource, 1000, tx)` in a transaction that is only committed server side, and the camo is only returned if exactly 1000 mB were extracted (a bucket, a tank item with >= 1000 mB). A water bottle, a tank item with 999 mB, a partially filled bucket-like container yield no camo and nothing is consumed (`fluidCamoFromContainersDoesNotDupe`).
- Removal puts exactly 1000 mB back (`handler.insert`) and fails for full containers. A bucket becomes a water bucket and not both (hand item checked after the operation).
- Crafting (`FluidCamoCraftingHandler`) keeps working on copies through `FluidCamoCraftingItemAccess` (`forStack` in-place access on a copy, foreign items such as the empty bucket are captured as the remainder).
- Tank item: `FramedTankBlockItem` has the empty `SimpleFluidContent` as component default, so `ItemAccessFluidHandler` writing the empty content restores a stack equal to a fresh tank item (tested).

## 7. What was verified and how

- `./gradlew compileJava validateAccessWidener --offline`: see the report.
- Game tests (`src/gametest/.../TransferTests.java`, `EnergyTests.java`, written for the Fabric `net.fabricmc.fabric.api.gametest.v1.GameTest` API): the gametest source set as a whole does not compile yet (other lanes' 1.21.1-style test files, ~590 errors in 30 files), so the tests were compiled and run with a throw-away init script (outside the repo) that includes only these two classes and a minimal `fabric.mod.json`; results in the report. Covered: tank notifications on final commit / nested / abort, droplet rounding, bucket and bottle interactions, tank item fill/drain, fluid camo dupe checks, item handler notifications and Fabric adapter transactions, `ResourceHandlerSlot` write-back, real shift-click through `FramedStorageMenu`, double chest rollback across halves, all lookups present (and absent for removed block entities), saw external handler restrictions (no extraction from input/additive slots through any path, result slot not insertable), bookshelf/hopper through `InventoryStorage`, a hopper chain (storage -> hopper -> storage) without loss or duplication over several hundred ticks, TR Energy sides, insert/abort/nested/two adapters, no extraction, config default.
- Not covered: menus on a real client (the open flow, `PoweredFramingSawMenu` client handler), Jade/JEI readers of the handlers, third-party pipes, the `poweredSawRequiresEnergy = true` branch at runtime, items with more than one stack in the hand being drained (`ItemAccessFluidHandler` with a stack > 1 relies on the inventory overflow of the player context).

## 8. Changes outside the owned files

- `common/config/ServerConfig.java`, `ExtConfigView.java` (N-C2 area): added `poweredSawRequiresEnergy` (`POWERED_SAW_REQUIRES_ENERGY_VALUE`, `doesPoweredSawRequireEnergy()`), default false, same text as the 1.21.1 port. Purely additive.
- `src/generated/resources/assets/framedblocks_fabric/lang/en_us.json`: two keys for that option.
- `docs/port/platform-api.md`: transfer rows updated, N-C3 TODO lines removed.
- `common/blockentity/special/FramedHopperBlockEntity.java`, `FramedChiseledBookshelfBlockEntity.java`: `isValidBlockState` override (see below). `PoweredFramingSawBlockEntity.java`: the `poweredSawRequiresEnergy` branches and a full energy bar when off. `EntityAwareEnergyHandler.java`: clamped internal consumption, `setEnergySilently`.
- No change to `FramedBlocks.java`, `FBClient.java`, the access widener, `fabric.mod.json` or `build.gradle`.

### Changes to the "frozen" `platform.transfer` signatures (all source compatible for current callers)

Added: `ItemResource.of(ItemVariant)`, `ItemResource#toVariant()`, `FluidResource.of(FluidVariant)`, `FluidResource#toVariant()`, `FluidType.DROPLETS_PER_MB/toMillibuckets/toDroplets`, `TransactionContext.of(fabricContext)`, `Transaction#abort()`, `ItemAccess.of(ContainerItemContext)`, `VanillaContainerWrapper.of(container, side)` / `storage()`, `EntityAwareEnergyHandler#setEnergySilently(int)` (common), new classes `ItemResourceHandlerStorage`, `FluidResourceHandlerStorage`, `FabricFluidStorageHandler`, package-private `TrackedParticipant`, `ContextItemAccess`, `ItemAccessContext`.
Removed/changed: `DelegatingResourceHandler` no longer overrides the index-less `insert/extract`; `ItemAccess.HandItemAccess` removed (nothing used it); `ItemAccess.StackItemAccess` constructor and fields changed; the index-less `ResourceHandler#insert/extract` defaults check their arguments like NeoForge (empty resource / negative amount throw); `ItemStacksResourceHandler#getCapacityAsLong` is 0 for a resource the slot does not accept; `VanillaContainerWrapper.of(container, side)` maps the handler index to the container slot for a `WorldlyContainer` with a side (`getSlotsForFace`); `Transaction.open(null)`/`openRoot()` nest into an active Fabric transaction instead of throwing.

### Fix outside the transfer code that the game tests exposed

`FramedHopperBlockEntity` and `FramedChiseledBookshelfBlockEntity` extend the vanilla block entities, whose constructors pass the vanilla type (`HOPPER`, `CHISELED_BOOKSHELF`) to `BlockEntity`. Vanilla validates the block state with `BlockEntity#isValidBlockState`, which reads the private `type` field, so placing a framed hopper or bookshelf failed with `Invalid block entity ... state at ...` (NeoForge validates against `getType()`). Both classes now override `isValidBlockState(state)` as `getType().isValid(state)`. Any other BE that extends a vanilla BE with a fixed type needs the same override (signs are fine, they use the constructor overload that takes the type).

### Known limitation: root transactions nest into an active Fabric transaction

`Transaction.openRoot()` / `open(null)` nest into an open outer Fabric transaction (section 1). A caller that drives an interaction inside its own Fabric transaction (a fake-player / deployer mod calling `useItemOn` and then aborting its transaction) can therefore have the item consumption by the interaction rolled back (the item is refunded) while the world change of the interaction stays. Nothing in this mod opens such a transaction around an interaction, and the nesting is what keeps simulated and committed sub-operations consistent inside Fabric pipes; no guard was added.

### Fixed after the precision review

1. **Stale components of an emptied stack (dupe).** `ItemAccess.StackItemAccess` reset the component patch of an emptied stack (count 0) with `setPatch`, but vanilla reports an empty patch for an empty stack (`ItemStack#getComponentsPatch`), so the old components (the fluid of a tank item) survived and a tank drained to exactly 0 was still full afterwards (infinite fluid camo through `FluidCamoCraftingHandler#getRemainder`). The same pattern was in `readSnapshot`. Now the only way to change patch and count is `StackItemAccess#setState(stack, patch, count)`: it sets the count to `max(count, 1)`, resets and applies the patch and sets the final `count` last, all in one helper. Both users (`insert` into an emptied stack with the new stack size, `readSnapshot` with the snapshot count, which is 0 for a snapshot of an empty stack) pass the final count, so the contract cannot be forgotten by a caller and a count of 0 still ends with an empty stack. The components of an empty stack are irrelevant (vanilla treats it as empty), but every later insert goes through `setState` again and resets them from the real patch. The alternative (keep `setPatch` and make callers restore the count) was dropped as fragile: a forgotten restore leaves a one-item stack.
2. `ResourceHandler#insert(resource, amount, tx)` fills plain slot order and validates its arguments exactly like NeoForge 21.11 (`ResourceHandler` default implementation with `TransferPreconditions.checkNonEmptyNonNegative`); the previous variant that filled slots holding the resource first was a deviation. No caller in `src/main` relies on stacking (the index-less insert is only used on fluid handlers with one tank and by the Fabric pipe adapter); a caller that needs stacking has to implement it itself.
3. `ItemStacksResourceHandler#getCapacityAsLong` returns 0 for a non-empty resource the slot does not accept (`isValid`), as `StacksResourceHandler` does in NeoForge.
4. `VanillaContainerWrapper.of(container, side)` for a `WorldlyContainer` with a side: Fabric re-indexes the slots to `getSlotsForFace(side)`, so `isValid` maps the handler index to the container slot the same way (sizes, amounts, insert and extract already go through the Fabric storage). Today the mod only creates unsided wrappers (`of(be)` for the framed hopper and chiseled bookshelf, neither is a `WorldlyContainer`).
5. `lang/en_us.json`: a raw line break inside a string (poweredSawRequiresEnergy.tooltip) made the file invalid JSON; it is the escaped `
` again.

Tests: `stackItemAccessDrainToEmptyYieldsEmptyTank`, `fluidCamoCraftingRemainderConsumesExactlyOneBucket`.

## 9. Open risks for the transaction review

1. `TrackedParticipant` relies on Fabric calling the outer-close callbacks of a participant after its own close callbacks (`onFinalCommit` is an outer-close callback registered by `SnapshotParticipant#onClose`; the reset of the `touched` flag is a second outer-close callback). The two are written to be order independent, but this is the piece to read twice.
2. Notifications run inside Fabric's `OUTER_CLOSING` phase. Any listener that opens a transaction or calls `Transaction.getCurrentUnsafe()` there would throw. Current listeners (`BlockEntity#setChanged`, saw recipe re-check, tank block update) do not.
3. `Transaction.open(null)` nesting into an active transaction (section 1) changes where the notifications of such a "root" transaction fire (at the enclosing final commit) and ties its commit to the enclosing transaction. All call sites are server-side one-shot operations.
4. `ResourceHandlerSlot` is last-write-wins for in-place modifications (like vanilla aliasing); a cached stack that was modified in place and then dropped by a handler change in between (not possible within one menu click on the server thread) would lose the modification.
5. `ItemAccessFluidHandler` on `StackItemAccess` with a stack of more than one tank item cannot move the modified item (the in-place access has no overflow); the player-hand access handles it through the inventory. Tank items stack to 1 by default (block item); verify when `maxStackSize` of the tank item is changed.
6. `FabricFluidStorageHandler#size()` iterates the storage views on every call and views are fetched by index (O(n^2) for n views); fine for buckets/bottles/tanks, wasteful for exotic many-tank storages.
7. Hopper cooldown for items inserted from outside into a framed hopper follows vanilla/Fabric (`HopperBlockEntity` + `InventoryStorage`), the 1.21.1 port's special insert-cooldown participant is not needed because the framed hopper is a real `HopperBlockEntity` again.
8. `TransferSetup` (platform) calls `EnergyCompat` (common.compat.energy); the platform -> common dependency is the only one in `platform.transfer`.
9. **Risk (not fixed): nested root transactions can be rolled back by an outer Fabric transaction.** `Transaction.openRoot()` / `open(null)` nest into an already open Fabric transaction instead of throwing (section 1). If another mod (fake player, deployer, automation) calls an interaction of this mod inside its own Fabric transaction and aborts that transaction afterwards, everything the nested transaction committed is rolled back with it: the camo item consumed by an interaction is refunded while the world change of the interaction (the camo applied to the block) stays, i.e. the item can be duplicated. This is Fabric semantics for nested transactions; nothing in this mod opens a transaction around an interaction, and no guard was added because the nesting is also what keeps simulate/commit consistent inside Fabric pipes.
