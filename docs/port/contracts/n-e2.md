# N-E2 contract: client block effects (hit/destroy particles, break and hit sounds)

Owner: N-E2. Fabric 1.21.11 replacement for the particle and sound parts of NeoForge's `IClientBlockExtensions` (`addHitEffects`, `addDestroyEffects`, `playHitSound`, `playBreakSound`). Same design as the 1.21.1 port (own registry + mixins, decision 26), re-targeted: in 1.21.11 `ParticleEngine#crack`/`#destroy` no longer exist, the particles are spawned by `ClientLevel`, and the level event 2001 sound is handled by `LevelEventHandler` (not `LevelRenderer`).

## 1. Registry

- `platform/client/IClientBlockEffects` (signature unchanged, no additions): `addHitEffects(state, level, @Nullable HitResult, ParticleEngine)`, `addDestroyEffects(state, level, pos, ParticleEngine)`, `playHitSound(state, level, pos, Direction, SoundManager)`, `playBreakSound(state, level, pos)`. Each returns true when it took over (vanilla is suppressed), the defaults return false.
- `platform/client/ClientBlockEffects`: identity registry `Block -> IClientBlockEffects`; `register()` throws on duplicates, `of(state)` falls back to a vanilla (all-false) handler. Added a package-private `isRegistered(Block)` for the setup check (not API).
- Registration stays in `FBClient#registerClientEffects()` (client init step 3, unchanged, already ported): `FramedItemFrameBlock` -> `NoEffectsClientBlockExtensions.INSTANCE`, `FramedOneWayWindowBlock` -> `new OneWayWindowClientBlockExtensions()`, any other `IFramedDoubleBlock` -> `FramedClientDoubleBlockExtensions.INSTANCE`, every other `IFramedBlock` -> `FramedClientBlockExtensions.INSTANCE`. Diagonal Blocks compat registers its two blocks with `FramedClientBlockExtensions.INSTANCE` at `CLIENT_STARTED` (`DiagonalBlocksCompat`, unchanged).
- `ClientEffectsSetup.init()` (client init step 7) only verifies: it logs an error for every registered `IFramedBlock` that has no handler (such a block would silently show the particles/sounds of its own material instead of the camo).
- Handlers (unchanged, already ported): `FramedClientBlockExtensions` (camo particles/sounds of the block entity; `suppressParticles` for intangible blocks), `FramedClientDoubleBlockExtensions` (both camos; second break/hit sound only if it differs, `SoundUtils.isSameSound`), `OneWayWindowClientBlockExtensions` (extra glass dummy camo particles when a face is set), `NoEffectsClientBlockExtensions` (item frame: no particles, no hit sound, vanilla break sound).
- Hit handlers get a synthesized `BlockHitResult(Vec3.atCenterOf(pos), side, pos, false)` (only pos and side are real); the engine passed is `Minecraft#particleEngine`.

## 2. Mixins (`framedblocks_fabric.client.mixins.json`, package `io.github.xfacthd.framedblocks.mixin.client.effects`, `required: true`, `defaultRequire: 1`)

Targets verified with `javap -p -c` against the 1.21.11 merged named jar (`F:/wt/m12111/.gradle/loom-cache/minecraftMaven/net/minecraft/minecraft-merged-34084f03ab/1.21.11-loom.mappings.1_21_11.layered+hash.1829584439-v2/*.jar`). Loom 1.18 generates no refmap and the compiler does not check the targets; runtime application has not been run.

| Class | Target (verified descriptor) | Injection | Effect |
|---|---|---|---|
| `MixinClientLevelBlockEffects` | `ClientLevel#addBreakingBlockEffect(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V` (public; only caller: `Minecraft#continueAttack`) | `@Inject HEAD`, cancellable | non-air state: `ClientBlockEffects.of(state).addHitEffects(..)`, true cancels the vanilla crack particle |
| `MixinClientLevelBlockEffects` | `ClientLevel#addDestroyBlockEffect(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V` (public; callers: `LevelEventHandler#levelEvent` for event 2001 and for the brush-completed event) | `@Inject HEAD`, cancellable | non-air state: `.addDestroyEffects(..)`, true cancels the vanilla destroy particles. `@Shadow @Final Minecraft minecraft` (`ClientLevel.minecraft`, `private final Lnet/minecraft/client/Minecraft;`) supplies the `ParticleEngine` |
| `MixinLevelEventHandlerBreakSound` | `LevelEventHandler#levelEvent(ILnet/minecraft/core/BlockPos;I)V`; call `Lnet/minecraft/client/multiplayer/ClientLevel;playLocalSound(Lnet/minecraft/core/BlockPos;Lnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V` ordinal 0 inside `@Slice(from = BlockState#getSoundType()Lnet/minecraft/world/level/block/SoundType;)` | `@WrapOperation`, `@Local(ordinal = 1, argsOnly = true) int data` (the `data` argument; ordinal 0 is `type`) | the only `getSoundType()` call in the method is in case 2001 (bytecode offset 1575), the first `playLocalSound(BlockPos, ..)` after it is the break sound (offset 1611). `Block.stateById(data)` -> `.playBreakSound(state, level, pos)`, true skips the vanilla call. The `addDestroyBlockEffect` call right after it (particles) is covered by the `ClientLevel` mixin |
| `MixinMultiPlayerGameModeHitSound` | `MultiPlayerGameMode#continueDestroyBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z`; call `Lnet/minecraft/client/sounds/SoundManager;play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;` (single occurrence in the class, offset 263, result popped) | `@WrapOperation`, `@Local(argsOnly = true) BlockPos`, `@Local(argsOnly = true) Direction` (one argument of each type) | every 4th destroy tick: `.playHitSound(state, level, pos, face, soundManager)`, true skips the vanilla sound (returns `SoundEngine.PlayResult.NOT_STARTED`, unused by the caller). Not in the task's must-do list, but `IClientBlockEffects#playHitSound` exists and would otherwise be dead code (item frame: suppressed hit sound; framed blocks: camo hit sound) |

Classes: `MixinClientLevelBlockEffects`, `MixinLevelEventHandlerBreakSound`, `MixinMultiPlayerGameModeHitSound`, `package-info` (all under `mixin/client/effects/`). No `@Local` by name.

Not handled here (N-C4a): running/landing particles, step/fall sounds.

## 3. Manual in-game checklist (client)

Use a framed cube with a stone-like camo and one with e.g. wood/glass/grass for contrast (sound types differ).

1. Survival, hold left click on a framed cube with a camo: crack particles show the camo texture (not the framed block's no-camo texture), the hit sound repeats every 4 ticks with the camo's hit sound.
2. Finish breaking: destroy particles use the camo texture over the whole shape; the break sound is the camo's break sound (try glass vs. wood vs. grass camo). A framed block without camo falls back gracefully (no crash).
3. Block overlay on a framed block: overlay particles spawn together with the camo particles on hit and destroy.
4. Double blocks (double slab / double panel / double stairs): hit and destroy particles of both camos; the second break/hit sound plays only when it differs from the first.
5. Framed One-Way Window with a face set: glass dummy particles in addition to the camo ones on hit and destroy; without a face only the camo ones.
6. Framed Item Frame: no crack/destroy particles, no hit sound, normal break sound, no crash.
7. Blocks that can be made intangible (intangibility upgrade): no particles while intangible.
8. Vanilla blocks next to them: unchanged particles and sounds. Second client watching another player break a framed block: break sound and destroy particles follow the camo (event 2001 packet).
9. Diagonal Blocks installed: framed diagonal fence / pane follow the camo as well.
10. Log: no "has no client block effects registered" error at startup.
