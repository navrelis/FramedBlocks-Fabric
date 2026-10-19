# N-C4a contract: physics / world block hooks

Owner: N-C4a. Fabric 1.21.11 replacement for the NeoForge block hooks which upstream's `IFramedBlock` (and a few blocks and items) override: `IBlockExtension` / `IBlockStateExtension` (friction, sound type, step/fall sounds, running/landing effects, fire, lava, plant survival, entity destruction, explosion resistance, beacon colour, ladders) and the NeoForge `BlockItem#getPlaceSound(BlockState, Level, BlockPos, Player)` patch. Port of the 1.21.1 port's `MixinEntity` / `MixinLivingEntity` / ... set, re-targeted to the 1.21.11 bytecode and cross-checked against the NeoForge 21.11.13 patched sources (`F:/wt/nf12111/build/moddev/artifacts/neoforge-21.11.13-beta-sources.jar`, patched vanilla classes are in the jar).

## 1. Design

- Dispatch chain: vanilla call site -> mixin (`mixin/Mixin*.java`, config `framedblocks_fabric.mixins.json`, `defaultRequire: 1`) -> `platform/util/BlockHooks` -> `IFramedBlock` hook method (the `IBlockExtension` default values for non-framed blocks live in `BlockHooks`).
- The mixins only divert for blocks implementing `IFramedBlock` (or items implementing `IFramedBlockItem`), all other blocks run the unmodified vanilla code. `BlockHooks` still returns the NeoForge defaults for non-framed blocks because camo contents ask it about their own block (`BlockCamoContent`).
- `IFramedBlock` hook methods are plain default methods (not overrides); the two new ones are `isLadder` and `makesOpenTrapdoorAboveClimbable`. The hook set is the upstream `IFramedBlock` override set (`getFriction`, `getExplosionResistance`, `isFlammable`, `getFlammability`, `getFireSpreadSpeed`, `isFireSource`, `ignitedByLava`, `addRunningEffects`, `addLandingEffects`, `playStepSound`, `playFallSound`, `getBeaconColorMultiplier`, `canSustainPlant`, `canEntityDestroy`) plus the port's `getSoundType`, `isLadder`, `makesOpenTrapdoorAboveClimbable`, plus the camo `getPlaceSound` of the block items. Upstream's other `IBlockExtension` overrides belong to other lanes: `hasDynamicLightEmission`, `getLightEmission`, `onBlockStateChange` (N-C5, done), `shouldDisplayFluidOverlay`, `hidesNeighborFace` (N-B1, done), `getMapColor`, `getCloneItemStack`, `doesSneakBypassUse` (N-C4b), `getAppearance` (Fabric's `FabricBlock`, kept).
- `getSoundType(state, level, pos, entity)` is NOT what produces camo step/fall sounds (upstream's `IFramedBlock` does not override it either, the default is the framed block's own `SoundType`). Camo sounds come from `playStepSound` / `playFallSound` / the place sound, so those are the hooks wired into the sound paths. `getSoundType` is wired where vanilla uses the position-less call for entity sounds that NeoForge patched (horse step sound, sniffer digging sound) so that overrides take effect; `FramedItemFrameBlock` overrides it.
- Friction: the vanilla `Block#getFriction()` call on the block below the entity is replaced by `BlockHooks#getFrictionBelow` (re-reads the state below the entity, only for framed blocks). `BlockHooks#getFriction` (state-based) is used for the boat which loops over several blocks.
- Fire: `FireBlock` is patched like NeoForge does it (every `canBurn(state)` check -> position/face sensitive `isFlammable`, `getBurnOdds` -> `getFlammability`, `getIgniteOdds` -> `getFireSpreadSpeed`, infiniburn tag check on the block below -> `isFireSource`). Vanilla's `checkBurnOut` has no face (NeoForge added a `Direction` parameter), the face is passed from `tick()` to `checkBurnOut()` in a thread local owned by `MixinFireBlock`. Defaults for non-framed camo blocks use `InvokerFireBlock` (private `getBurnOdds` / `getIgniteOdds`), which is what the vanilla fire code reads, instead of `FlammableBlockRegistry` (N-0B's first version).
- Plants: the NeoForge pattern is `soilDecision = soil.canSustainPlant(...); if (!soilDecision.isDefault()) return soilDecision.isTrue(); /* vanilla */`. A framed block only ever answers `TRUE` or `DEFAULT` (`CamoContainerHelper#canPlantSurviveOnCamo` evaluates `plant.canSurvive(CamoResolvingLevelReader, plantPos)` with the camo block), so the vanilla result is extended with "or the framed soil says TRUE". Where the soil check is not the last word of the method (cactus: solid neighbours first, chorus plant: neighbour loop first), the extension is applied to the soil expression itself instead of the return value.
- Beacon: vanilla only accepts `BeaconBeamBlock` (stained glass). A framed block whose `getBeaconColorMultiplier` is non-null is presented to the scan as white stained glass and the dye colour read right after is replaced by the framed block's colour (`@Share` local between the two wrappers). Everything else is untouched.
- Place sound: `IFramedBlockItem#getCamoPlaceSound` (existing, dummies the vanilla place sound with `SoundEvents.EMPTY` for framed block entities, the camo sound is played by `handlePlace`) is now reached: `MixinBlockItem` diverts `BlockItem#place`'s call of `getPlaceSound(BlockState)` through `BlockHooks#getPlaceSound`. The four per-item `protected SoundEvent getPlaceSound(state, level, pos, player)` copies (`FramedBlockItem`, `FramedSignItem`, `FramedHangingSignItem`, `FramedStandingAndWallBlockItem`) were identical dead code and are removed.

## 2. Mixins

All in `src/main/java/io/github/xfacthd/framedblocks/mixin/`, all in the `"mixins"` array of `framedblocks_fabric.mixins.json` (common, they run on both sides; none is client-only). Descriptors were read from the 1.21.11 merged jar (`F:/wt/nc4a/.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-98f85d3dde/.../minecraft-merged-98f85d3dde-1.21.11-loom.mappings.1_21_11.layered+hash.1829584439-v2.jar`, Mojang+Parchment names) with `javap -p -c`; "count" is the number of matching instructions found in the target method, "ord" the `@At` ordinal used. Every row was additionally proven to apply by the runtime audit in section 5.

| Mixin | Vanilla target (class#method descriptor) | Injection | At / count / ord | -> BlockHooks | -> IFramedBlock |
|---|---|---|---|---|---|
| `InvokerFireBlock` | `FireBlock#getBurnOdds(BlockState)I`, `#getIgniteOdds(BlockState)I` (private) | `@Invoker` | - | defaults of `getFlammability`, `getFireSpreadSpeed`, `isFlammable` | - |
| `MixinFireBlock` | `tick(BlockState,ServerLevel,BlockPos,RandomSource)V` | `@WrapOperation` | INVOKE `FireBlock#checkBurnOut(Level,BlockPos,I,RandomSource,I)V`, count 6 (all wrapped, no ord): sets the thread-local face | - | - |
| | `checkBurnOut(Level,BlockPos,I,RandomSource,I)V` | `@WrapOperation` | INVOKE `FireBlock#getBurnOdds(BlockState)I`, count 1 | `getFlammability` | `getFlammability` |
| | `getIgniteOdds(LevelReader,BlockPos)I` (private) | `@WrapOperation` | INVOKE `FireBlock#getIgniteOdds(BlockState)I`, count 1; `@Local Direction` by type | `getFireSpreadSpeed` | `getFireSpreadSpeed` |
| | `getStateForPlacement(BlockGetter,BlockPos)BlockState` | `@WrapOperation` x2 | INVOKE `FireBlock#canBurn(BlockState)Z`, count 2, ord 0 (below), ord 1 (neighbours, `@Local Direction`) | `isFlammable` | `isFlammable` |
| | `isValidFireLocation(BlockGetter,BlockPos)Z` (private) | `@WrapOperation` | INVOKE `FireBlock#canBurn(BlockState)Z`, count 1; `@Local Direction` | `isFlammable` | `isFlammable` |
| | `tick(...)` | `@WrapOperation` | INVOKE `FireBlock#canBurn(BlockState)Z`, count 1 (age 15 check, block below) | `isFlammable` | `isFlammable` |
| | `tick(...)` | `@WrapOperation` | INVOKE `BlockState#is(TagKey)Z`, count 1 (infiniburn of the block below) | `isFireSource` | `isFireSource` |
| `MixinLavaFluid` | `hasFlammableNeighbours(LevelReader,BlockPos)Z` (private) and `randomTick(ServerLevel,BlockPos,FluidState,RandomSource)V` | `@WrapOperation` | INVOKE `LavaFluid#isFlammable(LevelReader,BlockPos)Z`, count 1 each; face derived from the lava position (neighbours) / `UP` (randomTick) | `ignitedByLava` | `ignitedByLava` |
| `MixinEntity` | `playStepSound(BlockPos,BlockState)V` (protected) | `@Inject` HEAD, cancellable | - | `playStepSound(.15F, 1F)` | `playStepSound` |
| | `spawnSprintParticle()V` (protected) | `@WrapOperation` | INVOKE `BlockState#getRenderShape()RenderShape`, count 1; returns `INVISIBLE` after the block spawned its particles | `addRunningEffects` | `addRunningEffects` |
| `MixinPlayer` | `playStepSound(BlockPos,BlockState)V` (protected) | `@WrapOperation` x2 | INVOKE `Player#playMuffledStepSound(BlockState)V` count 1; INVOKE `Player#playCombinationStepSounds(BlockState,BlockState)V` count 1. Vanilla has no positions here (NeoForge added them): `pos` for the muffled / secondary state, `pos.above()` for the primary state | `playStepSound(.05F, .8F)` / `(.15F, 1F)` | `playStepSound` |
| `MixinLivingEntity` | `travelInAir(Vec3)V` (private) | `@WrapOperation` | INVOKE `Block#getFriction()F`, count 1 | `getFrictionBelow` | `getFriction` |
| | `playBlockFallSound()V` (protected) | `@Inject` HEAD, cancellable | position recomputed exactly like vanilla (`floor(x), floor(y - 0.2F), floor(z)`) | `playFallSound` | `playFallSound` |
| | `checkFallDamage(DZBlockState;BlockPos;)V` (protected) | `@WrapOperation` | INVOKE `ServerLevel#sendParticles(ParticleOptions,DDDI,DDDD)I`, count 1; `@Local(argsOnly)` state / pos | `addLandingEffects` | `addLandingEffects` |
| | `onClimbable()Z` | `@WrapOperation` | INVOKE `BlockState#is(TagKey)Z`, count 2 (`CAN_GLIDE_THROUGH`, `CLIMBABLE`), discriminated by the `tag` argument, no ordinal | `isLadder` | `isLadder` |
| | `trapdoorUsableAsLadder(BlockPos,BlockState)Z` (private) | `@ModifyReturnValue` | RETURN | `makesOpenTrapdoorAboveClimbable` | `makesOpenTrapdoorAboveClimbable` |
| `MixinEntityFriction` | `ItemEntity#tick()V`, `ExperienceOrb#tick()V` | `@WrapOperation` | INVOKE `Block#getFriction()F`, count 1 each | `getFrictionBelow` | `getFriction` |
| `MixinAbstractBoat` | `AbstractBoat#getGroundFriction()F` | `@WrapOperation` | INVOKE `Block#getFriction()F`, count 1; `@Local MutableBlockPos` and `@Local BlockState` by type (one each in the method) | `getFriction` | `getFriction` |
| `MixinLeashable` | `Leashable#angularFriction(Entity)F` (static in the interface) | `@WrapOperation` (interface mixin, `private static` handler) | INVOKE `Block#getFriction()F`, count 1 | `getFrictionBelow` | `getFriction` |
| `MixinAbstractHorse` | `playStepSound(BlockPos,BlockState)V` (protected) | `@WrapOperation` x2 | INVOKE `BlockState#getSoundType()SoundType`, count 2: ord 0 = block above (`pos.above()`), ord 1 = the block itself | `getSoundType` | `getSoundType` |
| `MixinSniffer` | `emitDiggingParticles(AnimationState)Sniffer` (private) | `@WrapOperation` | INVOKE `BlockState#getSoundType()SoundType`, count 1; `@Shadow getHeadBlock()` | `getSoundType` | `getSoundType` |
| `MixinBlockItem` | `place(BlockPlaceContext)InteractionResult` | `@WrapOperation` | INVOKE `BlockItem#getPlaceSound(BlockState)SoundEvent`, count 1 | `getPlaceSound` | `IFramedBlockItem#getCamoPlaceSound` |
| `MixinPlantSurvival` | `canSurvive(BlockState,LevelReader,BlockPos)Z` of `VegetationBlock`, `SugarCaneBlock`, `MushroomBlock`, `BambooStalkBlock`, `BambooSaplingBlock`, `BigDripleafBlock`, `SmallDripleafBlock`, `ChorusFlowerBlock` | `@ModifyReturnValue` | RETURN (every return) | `canSustainPlant` | `canSustainPlant` |
| `MixinCactusBlock` | `CactusBlock#canSurvive(...)Z` | `@ModifyExpressionValue` | INVOKE `BlockState#is(TagKey)Z`, count 1 (sand tag of the block below) | `canSustainPlant` | `canSustainPlant` |
| `MixinChorusPlantBlock` | `ChorusPlantBlock#canSurvive(...)Z` | `@ModifyExpressionValue` | INVOKE `BlockState#is(Block)Z`, count 5, ord 4 (`below.is(END_STONE)`, last check; ords 0-3: neighbour `is(this)`, neighbour-below `is(this)`, neighbour-below `is(END_STONE)`, below `is(this)`) | `canSustainPlant` | `canSustainPlant` |
| `MixinChorusFlowerBlock` | `ChorusFlowerBlock#randomTick(BlockState,ServerLevel,BlockPos,RandomSource)V` | `@ModifyExpressionValue` | INVOKE `BlockState#is(Block)Z`, ord 0 (`below.is(END_STONE)` -> grow) | `canSustainPlant` | `canSustainPlant` |
| `MixinCocoaBlock` | `CocoaBlock#canSurvive(...)Z` | `@ModifyReturnValue` | RETURN; soil = `pos.relative(FACING)`, side = `FACING.getOpposite()` | `canSustainPlant` | `canSustainPlant` |
| `MixinMangrovePropaguleBlock` | `MangrovePropaguleBlock#canSurvive(...)Z` | `@ModifyReturnValue` | RETURN; hanging only: soil = `pos.above()`, side = `DOWN` (non-hanging reaches `VegetationBlock#canSurvive` through `SaplingBlock`) | `canSustainPlant` | `canSustainPlant` |
| `MixinBambooStalkBlock` | `getStateForPlacement(BlockPlaceContext)BlockState` | `@ModifyExpressionValue` | INVOKE `BlockState#is(TagKey)Z`, count 1, ord 0 (`bamboo_plantable_on`) | `canSustainPlant` | `canSustainPlant` |
| `MixinBeaconBlockEntity` | `tick(Level,BlockPos,BlockState,BeaconBlockEntity)V` (static) | `@WrapOperation` x2 | INVOKE `Level#getBlockState(BlockPos)BlockState` count 1; INVOKE `DyeColor#getTextureDiffuseColor()I` count 1 | `getBeaconColorMultiplier` | `getBeaconColorMultiplier` |
| `MixinExplosionDamageCalculator` | `getBlockExplosionResistance(Explosion,BlockGetter,BlockPos,BlockState,FluidState)Optional` | `@WrapOperation` | INVOKE `Block#getExplosionResistance()F`, count 1 | `getExplosionResistance` | `getExplosionResistance` |
| `MixinEnderDragon` | `checkWalls(ServerLevel,AABB)Z` (private) | `@WrapOperation` x2 | INVOKE `ServerLevel#getBlockState(BlockPos)` count 1 (captures the pos in a `@Share`); INVOKE `BlockState#is(TagKey)Z` count 2 (`DRAGON_TRANSPARENT`, `DRAGON_IMMUNE`), discriminated by the tag | `canEntityDestroy` | `canEntityDestroy` |
| `MixinWitherBoss` | `customServerAiStep(ServerLevel)V` (protected) | `@WrapOperation` x2 | INVOKE `ServerLevel#getBlockState(BlockPos)` count 1 (pos in a `@Share`); INVOKE `WitherBoss#canDestroy(BlockState)Z` (static) count 1 | `canEntityDestroy` | `canEntityDestroy` |
| `MixinWitherSkull` | `getBlockExplosionResistance(Explosion,BlockGetter,BlockPos,BlockState,FluidState,F)F` | `@WrapOperation` | INVOKE `WitherBoss#canDestroy(BlockState)Z` (static) count 1 | `canEntityDestroy` | `canEntityDestroy` |

Hook -> reachable-from check (everything of the lane's list):

| `IFramedBlock` hook | Reached from |
|---|---|
| `getSoundType` | `MixinAbstractHorse` (2 sites), `MixinSniffer`. Not reached (client, other lanes): `MultiPlayerGameMode#continueDestroyBlock` (hit sound), `LevelEventHandler` (break sound) |
| `getFriction` | `LivingEntity#travelInAir` (all living entities incl. players, horses, flying mobs), `ItemEntity#tick`, `ExperienceOrb#tick`, `AbstractBoat#getGroundFriction`, `Leashable#angularFriction` |
| `getExplosionResistance` | `ExplosionDamageCalculator#getBlockExplosionResistance` (all explosions, incl. the entity based and simple subclasses) |
| `isFlammable`, `getFlammability`, `getFireSpreadSpeed`, `isFireSource` | `FireBlock` (placement, valid location, tick, spread, burn out) |
| `ignitedByLava` | `LavaFluid` (random ticks: fire above lava) |
| `canSustainPlant` | vegetation, crops, saplings, flowers, sugar cane, cactus, mushroom, bamboo (placement + survival), dripleaf, chorus (plant + flower survival, flower growth), cocoa, hanging mangrove propagule |
| `canEntityDestroy` | ender dragon wall breaking, wither body block breaking, wither skull explosion resistance |
| `addRunningEffects`, `addLandingEffects` | `Entity#spawnSprintParticle`, `LivingEntity#checkFallDamage` |
| `playStepSound`, `playFallSound` | `Entity#playStepSound`, `Player#playStepSound` (muffled + combination), `LivingEntity#playBlockFallSound` |
| `getBeaconColorMultiplier` | `BeaconBlockEntity#tick` |
| `isLadder`, `makesOpenTrapdoorAboveClimbable` | `LivingEntity#onClimbable`, `LivingEntity#trapdoorUsableAsLadder` |
| camo `getPlaceSound` | `BlockItem#place` (all four framed item classes) |

## 3. Not wired (dropped), with reason

| NeoForge hook / site | Reason |
|---|---|
| `DispenseItemBehavior` flint and steel: `isFlammable` + `onCaughtFire` | NeoForge's default `onCaughtFire` returns true and only removes TNT, so a framed block hit by a dispenser does nothing but cost durability. Vanilla's behaviour (fail, no durability) is kept |
| `BreakDoorGoal` / `RemoveBlockGoal` `canEntityDestroy` | Only differs from vanilla for blocks whose `canEntityDestroy` can return false for zombies / turtles. `IFramedBlock#canEntityDestroy` is `true` for them (the reinforced check asks obsidian, which only the dragon rejects) |
| `CropBlock#getGrowthSpeed` farmland detection (`canSustainPlant` TRUE = farmland) | Growth speed bonus of crops on framed farmland camo. Crops survive (via `VegetationBlock`) but grow at the base rate. Cosmetic-ish; needs an `instanceof` wrapper |
| `PitcherCropBlock#canSurvive` dark branch | NeoForge returns the soil decision when the pitcher crop is too dark; vanilla's dark rule stays |
| `ChorusPlantBlock#getStateWithConnections` / `#updateShape` DOWN connection, `ChorusFlowerBlock#randomTick` stack-height soil check | Visual stub / rare growth limit only |
| `NeoForgeServerConfig.fullBoundingBoxLadders` branch of `CommonHooks#isLivingOnLadder` | NeoForge config option, vanilla checks the block at the entity's block position |
| Beacon base | There is no NeoForge hook for the pyramid base (`BEACON_BASE_BLOCKS` tag) |

## 4. Notes for other lanes

- N-C4b: `MixinEntity`, `MixinLivingEntity`, `MixinPlayer`, `MixinBlockItem` exist now; use new class names (several mixins per target are fine) and append to the `"mixins"` array. Rails/minecarts, BE sync, `ServerPlayerGameMode`, map colour, `doesSneakBypassUse`, item-frame pick and `EventHandler` are untouched. `BlockHooks#getBeaconColorMultiplier`, `canEntityDestroy` etc. may be used freely; do not re-add a `LevelChunk#setBlockState` dispatcher (see N-C5).
- N-E2 (client block effects): the sound type of hit / break sounds in `MultiPlayerGameMode` and `LevelEventHandler` is still vanilla's position-less `getSoundType()`. Camo hit/break sounds are produced by `FramedClientBlockExtensions`, which nothing calls yet. Landing particles are sent by the server (`ServerLevel#sendParticles`), running particles are spawned client-side in `Entity#spawnSprintParticle` (the mixin is common, so the hook also runs on the logical server where `addParticle` is a no-op).
- N-T (tests): server-side behaviours worth a gametest, none of them needs a player: (1) `FireBlock` ticks a framed block with a wood camo (burns / not burns with stone camo / `areBlocksFireproof`), (2) lava next to a wood-camo cube lights fire above it, (3) sapling / sugar cane / cactus / bamboo / cocoa / chorus flower survive on a framed cube with the matching camo and drop without it, (4) `ExplosionDamageCalculator#getBlockExplosionResistance` of an obsidian-camo cube vs a dirt-camo cube, (5) `ItemEntity` sliding friction on an ice-camo slab (`getFrictionBelow`), (6) `BlockItem#place` with a camo item: exactly one place sound (the camo's), (7) `LivingEntity#onClimbable` for a mock entity in a framed ladder / vertical tube / vertical corner tube, and `trapdoorUsableAsLadder` above a framed ladder with matching facing. `IFramedBlock#isLadder` and friends can also be unit-called directly through `BlockHooks`.
- Mixin rules kept: no `@Local` by name (type-based `@Local` only where the vanilla method has exactly one local of that type: `Direction` in the fire loops, `MutableBlockPos` / `BlockState` in the boat loop; everything else is `@Local(argsOnly)`), `defaultRequire: 1` from the config, targets verified against the bytecode.

## 5. Verification record

| Check | Result |
|---|---|
| `./gradlew compileJava validateAccessWidener --offline` | `BUILD SUCCESSFUL` (final tree) |
| javap of every target | descriptors and instruction counts in section 2 read from the 1.21.11 merged jar |
| Runtime apply audit | `./gradlew runServer` with a TEMPORARY main entrypoint (deleted, `fabric.mod.json` reverted, not part of the diff) which `Class.forName`d all 29 mixin target classes through the Knot loader and listed the merged handler members: `AUDIT DONE fails=0 of 29`, every class had its handler / bridge methods merged (e.g. `FireBlock` 19, `LivingEntity` 6, `Player` 4, `Leashable` 2, `BlockItem` 4), no mixin warning or error besides the two expected `Error loading class: ca/spottedleaf/starlight/...` lines of the optional ScalableLux compat mixins |
| `./gradlew runServer` (clean, without the audit entrypoint) | server stopped at the EULA prompt (`You need to agree to the EULA in order to run the server`), `eula.txt` is untouched (`eula=false`), no error / exception from `framedblocks_fabric`, no mixin apply error |
| Production remap | `./gradlew remapJar --offline` green; `javap -v` of the remapped mixin classes shows every `target` / `method` string in intermediary names (e.g. `Lnet/minecraft/class_1657;method_51296(Lnet/minecraft/class_2680;)V` for `Player#playMuffledStepSound`, `Lnet/minecraft/class_2358;method_10196(...)V` for the private `FireBlock#checkBurnOut`), including the inherited-method owners. Not run in a production environment |
| Behaviour at runtime | NOT run: nothing was executed with a world / player (EULA not accepted by the user). The checklist below is the proof still outstanding |

## 6. Manual in-game checklist

Dev server + client (`runServer` after the EULA is accepted by the user, `runClient`). Use cubes unless stated.

1. Step sounds: walk on a cube with stone camo -> stone steps, glass camo -> glass steps, no camo -> wood; double slab / double block (top interaction mode decides which camo plays); snow layer on top of a camo cube (combination sound) and walking under water on a camo cube (muffled sound), both with the camo's sound.
2. Fall sound: jump from 3 blocks onto a gravel / sand / glass camo cube: the camo's fall sound.
3. Running particles: sprint on a cube with a camo block -> that block's particles (and the overlay particle if the cube has a block overlay); item frame: none.
4. Landing particles: fall from 10 blocks onto the cube: camo particles at the feet. Item frame: none.
5. Friction: ice camo slab / blue ice cube: player, thrown item, xp orb, boat (on land) slide like on ice; stone camo does not. Horse and leashed animal on the same blocks.
6. Fire: flint and steel next to a wood-camo cube spreads / burns it; stone camo does not; with `areBlocksFireproof` it never burns; netherrack camo below fire keeps the fire alive (`isFireSource`); lava next to a wood-camo cube starts fires above the lava, stone camo does not.
7. Plants on a full-face cube with dirt camo: sapling, flower, wheat (with enough light), sugar cane next to water, bamboo (place + survive), chorus flower on end stone camo (survives and grows), small / big dripleaf on clay camo, mushroom in the dark, cocoa on a jungle-log-camo cube, cactus on a sand-camo cube (not when a solid block is next to it), hanging mangrove propagule below mangrove-leaves camo. Same plants on the plain cube without camo (must drop) and after changing the camo to stone (must drop).
8. Beacon: beacon with a camo cube (full block, stained glass camo) in the beam: beam is tinted with the glass colour; opaque camo blocks the beam like vanilla.
9. Explosions: TNT next to cubes with obsidian camo (survives), dirt camo (destroyed), no camo (wood resistance).
10. Dragon / wither: wither spawn next to cubes with bedrock-like (wither immune) camo and with dirt camo; dragon flying through a cube with obsidian camo and with dirt camo; reinforced cube.
11. Climbing: framed ladder (all four facings), vertical tube, vertical corner tube: climb up, sneak to hold. Open trapdoor above a framed ladder with matching facing is climbable.
12. Place sound: place a framed cube with a stone-camo item (camo list in the item), sign, hanging sign, torch and wall torch with a camo item: exactly one place sound, the camo's. No sound doubling with the vanilla wood sound.
13. Log check: no mixin apply warnings or errors for `framedblocks_fabric.mixins.json` at startup (client and server).

## 7. Risks

- Mixin application was proven in the dev (named) environment; the production remap of the strings was verified only by inspecting the `remapJar` output (section 5), nothing ran with the remapped jar. The riskiest strings are those which name a subclass as owner of an inherited method: `Player#playMuffledStepSound`, `Player#playCombinationStepSounds` (they remapped to `class_1657;method_51296` / `method_49787`).
- `MixinLeashable` is an interface mixin with a `private static` handler. It applies on the dev server (audit above); if a Mixin update rejects it, dropping the class costs only the leash swing friction on framed blocks.
- `MixinFireBlock` keeps a static `ThreadLocal` merged into `FireBlock`; the face is only valid inside the `checkBurnOut` call, it is restored in a `finally`.
- Plant survival semantics: result of the vanilla soil check OR framed soil says `TRUE`. NeoForge's `FALSE` answer is not representable (framed blocks never answer it), a datapack tagging framed blocks as vanilla soil keeps vanilla's answer.
- Not covered by any automated test (N-T).
