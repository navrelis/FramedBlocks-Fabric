# Platform API (N-0B)

State after task N-0B on branch `mc/1.21.11` (worktree `F:/wt/m12111`, uncommitted): the whole tree compiles (`./gradlew compileJava --offline` green, `validateAccessWidener` green), the only remaining `net.neoforged` references are the FCAP-shipped `ModConfigSpec`, `ModConfig` and `ConfigurationScreen`. This document freezes the platform layer `src/main/java/io/github/xfacthd/framedblocks/platform/**` (86 classes) for the lane tasks of `docs/port/map.md` §8, lists every `TODO N-` marker, the entrypoint init order and every non-mechanical edit outside `platform/`.

Conventions:
- All paths outside `platform/` are relative to `src/main/java/io/github/xfacthd/framedblocks/` (written `…/`), platform classes are relative to `…/platform/`.
- Kind: `verbatim` = carried over from the 1.21.1 port (`F:/Coding/FramedBlocksFabric`, `xfacthd/framedblocks/platform/**`), identical apart from the package prefix; `adapted` = carried over with edits, or a new class with a working body (marked "New"); `stub` = signature frozen, body missing or placeholder (no-op, default value, or throws). Several "adapted" classes are only half-finished, the notes column says so.
- Owner: lane from the `Owner:` javadoc tag / `TODO N-xx` markers / map.md §8. Carried-over classes are `N-0B (done)`.
- Signatures: one line per member, `public` omitted (interface members are implicitly public, `protected` is kept, private members are not listed), field initialisers and `throws` clauses omitted, nested types indented. **Do not change a listed signature without telling the lead** (the lanes compile against them).
- Idempotent codemod: `node tools/port/rewrite-imports.mjs [--check] [--root <dir>]` re-applies the import map and the call-site rules of upstream merges; re-running it on the current tree changes nothing (verified, see the end of this file).

Lane quick reference (map.md §8): N-C1 registration/lifecycle, N-C2 config/net/data maps/recipe sync, N-C3 transfer, N-C4a physics/world hooks, N-C4b BE sync/interaction/rails, N-C5 light, N-B1 rendering core, N-B2 item models, N-B3 overlays/outlines/ghost/debug, N-E1 client wiring, N-E2 client block effects, N-K compat, N-T tests.

## Platform classes by package

### `io.github.xfacthd.framedblocks.platform`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `Platform` | verbatim | N-0B (done) | FabricLoader based: isClient() (EnvType.CLIENT), isProduction() (!isDevelopmentEnvironment), isModLoaded(id). Replaces FMLEnvironment/ModList |

Public signatures:

```text
// Platform.java
final class Platform
  static boolean isClient()
  static boolean isProduction()
  static boolean isModLoaded(String modId)
```

### `io.github.xfacthd.framedblocks.platform.client`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `ClientBlockEffects` | adapted | N-E2 | New. Working identity registry Block -> IClientBlockEffects (register() throws on duplicates, of() falls back to a no-effects handler). Nothing queries it until N-E2 adds the particle/sound mixins |
| `ClientEffectsSetup` | stub | N-E2 | No-op (TODO N-E2). Called from FBClient#onInitializeClient |
| `FluidSpriteCache` | adapted | N-B3 | New. Working: block atlas sprite lookup by id |
| `IClientBlockEffects` | adapted | N-E2 | New. Interface, all four default methods return false (= vanilla behaviour) |
| `IClientFluidTypeExtensions` | stub | N-B3 | of(...) always returns the vanilla water or lava texture pair and tint 0xFFFFFFFF, regardless of the fluid (TODO N-B3: ask FluidRenderHandlerRegistry) |
| `RenderingSetup` | stub | N-B1 | No-op (TODO N-B1). Called from FBClient#onInitializeClient |
| `RenderStateData` | adapted | N-B3 | New. Working: maps a vanilla ContextKey to a Fabric RenderStateDataKey, get/set on LevelRenderState |

Public signatures:

```text
// client/ClientBlockEffects.java
final class ClientBlockEffects
  static void register(IClientBlockEffects effects, Block... blocks)
  static IClientBlockEffects of(BlockState state)

// client/ClientEffectsSetup.java
final class ClientEffectsSetup
  static void init()

// client/FluidSpriteCache.java
final class FluidSpriteCache
  static TextureAtlasSprite getSprite(Identifier id)

// client/IClientBlockEffects.java
interface IClientBlockEffects
  default boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine engine)
  default boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine engine)
  default boolean playHitSound(BlockState state, Level level, BlockPos pos, Direction hitFace, SoundManager soundManager)
  default boolean playBreakSound(BlockState state, Level level, BlockPos pos)

// client/IClientFluidTypeExtensions.java
interface IClientFluidTypeExtensions
  Identifier WATER_STILL
  Identifier WATER_FLOW
  Identifier LAVA_STILL
  Identifier LAVA_FLOW
  Identifier getStillTexture()
  Identifier getFlowingTexture()
  default Identifier getStillTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
  default Identifier getFlowingTexture(FluidState state, BlockAndTintGetter level, BlockPos pos)
  default int getTintColor()
  default int getTintColor(FluidState state, BlockAndTintGetter level, BlockPos pos)
  static IClientFluidTypeExtensions of(FluidState state)
  static IClientFluidTypeExtensions of(Fluid fluid)
  record Simple(Identifier getStillTexture, Identifier getFlowingTexture) implements IClientFluidTypeExtensions

// client/RenderingSetup.java
final class RenderingSetup
  static void init()

// client/RenderStateData.java
final class RenderStateData
  static <T> T get(LevelRenderState state, ContextKey<T> key)
  static <T> void set(LevelRenderState state, ContextKey<T> key, T value)
```

### `io.github.xfacthd.framedblocks.platform.client.event`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `ExtractBlockOutlineRenderStateEvent` | adapted | N-B3 | New. Plain event object (cancel flag, custom renderer list). Nobody posts it yet (the subscribers in FBClient carry TODO N-B3) |
| `ExtractLevelRenderStateEvent` | adapted | N-B3 | New. Plain event object, never posted yet |
| `RenderLevelStageEvent` | adapted | N-B3 | New. Plain event objects (AfterEntities, AfterParticles), never posted yet |

Public signatures:

```text
// client/event/ExtractBlockOutlineRenderStateEvent.java
final class ExtractBlockOutlineRenderStateEvent
  ExtractBlockOutlineRenderStateEvent(BlockHitResult hitResult, LevelRenderState levelRenderState, Camera camera, boolean inTranslucentPass, boolean highContrast)
  BlockHitResult getHitResult()
  LevelRenderState getLevelRenderState()
  Camera getCamera()
  boolean isInTranslucentPass()
  boolean isHighContrast()
  void addCustomRenderer(CustomBlockOutlineRenderer renderer)
  List<CustomBlockOutlineRenderer> getCustomRenderers()
  boolean isCanceled()
  void setCanceled(boolean canceled)
  interface CustomBlockOutlineRenderer
    boolean render(BlockOutlineRenderState renderState, MultiBufferSource buffer, PoseStack poseStack, boolean translucentPass, LevelRenderState levelRenderState)

// client/event/ExtractLevelRenderStateEvent.java
final class ExtractLevelRenderStateEvent
  ExtractLevelRenderStateEvent(LevelRenderState renderState, DeltaTracker deltaTracker)
  LevelRenderState getRenderState()
  DeltaTracker getDeltaTracker()

// client/event/RenderLevelStageEvent.java
abstract class RenderLevelStageEvent
  LevelRenderState getLevelRenderState()
  PoseStack getPoseStack()
  static final class AfterEntities extends RenderLevelStageEvent
    AfterEntities(LevelRenderState levelRenderState, PoseStack poseStack)
  static final class AfterParticles extends RenderLevelStageEvent
    AfterParticles(LevelRenderState levelRenderState, PoseStack poseStack)
```

### `io.github.xfacthd.framedblocks.platform.datamap`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `DataMapAccess` | adapted | N-C2 | Implemented: getData() and getDataMap() read the resolved maps of `DataMapManager` (N-C2 resolved) |
| `DataMapSetup` | adapted | N-C2 | Implemented: posts RegisterDataMapTypesEvent, registers the reload listener, the sync payload and the TAGS_LOADED resolve phase, fires DataMapsUpdatedEvent on both sides (see contracts/n-c2.md) |
| `DataMapsUpdatedEvent` | adapted | N-C2 | New. Plain event object, fired on both sides by DataMapSetup |
| `DataMapType` | adapted | N-C2 | New. Working immutable descriptor with builder (id, registry key, codec, optional network codec + mandatory flag) |
| `RegisterDataMapTypesEvent` | adapted | N-C2 | New. Working collector (list of types); consumed by DataMapSetup.init() |

Public signatures:

```text
// datamap/DataMapAccess.java
final class DataMapAccess
  static <R, T> T getData(Holder<R> holder, DataMapType<R, T> type)
  static <R, T> Map<ResourceKey<R>, T> getDataMap(Registry<R> registry, DataMapType<R, T> type)

// datamap/DataMapSetup.java
final class DataMapSetup
  static void init()

// datamap/DataMapsUpdatedEvent.java
final class DataMapsUpdatedEvent
  DataMapsUpdatedEvent(ResourceKey<? extends Registry<?>> registryKey)
  ResourceKey<? extends Registry<?>> getRegistryKey()

// datamap/DataMapType.java
final class DataMapType<R, T>
  Identifier id()
  ResourceKey<? extends Registry<R>> registryKey()
  Codec<T> codec()
  Codec<T> networkCodec()
  boolean isMandatorySync()
  static <R, T> Builder<R, T> builder(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec)
  static final class Builder<R, T>
    Builder<R, T> synced(Codec<T> networkCodec, boolean mandatory)
    DataMapType<R, T> build()

// datamap/RegisterDataMapTypesEvent.java
final class RegisterDataMapTypesEvent
  void register(DataMapType<?, ?> type)
  List<DataMapType<?, ?>> getTypes()
```

### `io.github.xfacthd.framedblocks.platform.event`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `FreshBlockEntityQueue` | adapted | N-0B (done) | Carried over; edited: also dispatches onLoad() for FramedHopperBlockEntity, FramedSignBlockEntity, FramedChiseledBookshelfBlockEntity (delegating BEs). Wired from FramedBlocks (server) and its client hooks; N-C4b (done) verified: the load events fire from `LevelChunk#setBlockEntity` on both sides (chunk promotion, `setBlockState`, pending NBT, client chunk packet), see `docs/port/contracts/n-c4b.md` §2 |
| `ModEvents` | verbatim | N-0B (done) | Simple type -> listener bus for own add-on events and the Register*Event stand-ins |

Public signatures:

```text
// event/FreshBlockEntityQueue.java
final class FreshBlockEntityQueue
  static void enqueue(BlockEntity be, Level level)
  static void drain(Level level)
  static void clear(boolean clientSide)

// event/ModEvents.java
final class ModEvents
  static <T> void addListener(Class<T> type, Consumer<T> listener)
  static <T> T post(T event)
```

### `io.github.xfacthd.framedblocks.platform.light`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `AuxiliaryLightManager` | stub | N-C5 | Signature-only interface, no implementation exists yet |
| `AuxLightAccess` | stub | N-C5 | get() always returns null (TODO N-C5) |
| `LightSetup` | stub | N-C5 | No-op (TODO N-C5). Called from FramedBlocks#onInitialize |

Public signatures:

```text
// light/AuxiliaryLightManager.java
interface AuxiliaryLightManager
  boolean setLightAt(BlockPos pos, int light)
  boolean removeLightAt(BlockPos pos)
  int getLightAt(BlockPos pos)

// light/AuxLightAccess.java
final class AuxLightAccess
  static AuxiliaryLightManager get(BlockGetter level, BlockPos pos)

// light/LightSetup.java
final class LightSetup
  static void init()
```

### `io.github.xfacthd.framedblocks.platform.model`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `BakedColors` | adapted | N-B1 | New. Working per-vertex colour holder, but vanilla BakedQuad cannot carry it (see BakedQuadHelper) |
| `BakedNormals` | adapted | N-B1 | New. Working packed per-vertex normal holder + pack/unpack helpers, but vanilla BakedQuad cannot carry it (see BakedQuadHelper) |
| `BakedQuadHelper` | stub | N-B1 | normals() derives the normal from the vertex positions, colors() returns BakedColors.EMPTY, hasAmbientOcclusion() returns true, create() builds a vanilla BakedQuad and DROPS normals/colors/AO (TODO N-B1 x4) |
| `CustomBlockModelDefinition` | stub | N-B1 | Signature-only interface. No codec registration and no driver (a ModelLoadingPlugin has to instantiate it). FramedBlockModelDefinition does not implement it yet |
| `DelegateBlockStateModel` | adapted | N-B1 | New, partial. Working delegate for the NeoForge-style 5-arg collectParts()/particleIcon(level,pos,state), but the FRAPI paths are not covered yet: must additionally override the FRAPI emitQuads()/createGeometryKey()/particleSprite() (see class javadoc) |
| `ModelData` | adapted | N-0B (done) | Carried over; edits: jspecify @Nullable, added static of(prop, value) |
| `ModelDataHelper` | verbatim | N-0B (done) | ModelData lookup through the FRAPI block render data of the BE |
| `ModelEvent` | adapted | N-B1 | New. Event holders RegisterStandalone (working, forwards to the registrar) and BakingCompleted (holder); the model loading plugin has to post them |
| `ModelHelper` | stub | N-B1 | Static replacements for NeoForge BlockStateModel/BlockModelPart methods. collectParts() delegates only for DelegateBlockStateModel, any other model falls back to the vanilla 4-arg collectParts (TODO N-B1: capture emitQuads() models through a mesh). getRenderType()/ambientOcclusion() work for ExtendedBlockModelPart, else vanilla values |
| `ModelProperty` | verbatim | N-0B (done) | Typed key with optional validation predicate |
| `QuadBakingVertexConsumer` | adapted | N-B1 | New. Working VertexConsumer -> BakedQuad baker (no TODO) |
| `RenderTypeHelper` | adapted | N-B1 | Same name as in the 1.21.1 port, new body: mapping ChunkSectionLayer -> Sheets render types (TODO N-B1: verify against NeoForge) |
| `StandaloneModelKey` | adapted | N-B1 | New. Working wrapper of the FRAPI ExtraModelKey |
| `UnbakedStandaloneModel` | adapted | N-B1 | New. Marker interface extending FRAPI UnbakedExtraModel<T> |
| `VertexConsumerWrapper` | adapted | N-B1 | New. Working delegating VertexConsumer base class |

Public signatures:

```text
// model/BakedColors.java
final class BakedColors
  static final BakedColors EMPTY
  int color(int vertex)
  boolean isEmpty()
  static BakedColors of(int color)
  static BakedColors of(int c0, int c1, int c2, int c3)

// model/BakedNormals.java
final class BakedNormals
  static final int UNSPECIFIED
  static final BakedNormals EMPTY
  int normal(int vertex)
  boolean hasNormal(int vertex)
  static BakedNormals of(int normal)
  static BakedNormals of(int n0, int n1, int n2, int n3)
  static boolean isUnspecified(int normal)
  static int pack(float x, float y, float z)
  static float unpackX(int normal)
  static float unpackY(int normal)
  static float unpackZ(int normal)
  static float unpackComponent(int normal, int idx)
  static Vector3f unpack(int normal, Vector3f out)
  static int computeQuadNormal(Vector3fc v0, Vector3fc v1, Vector3fc v2, Vector3fc v3)

// model/BakedQuadHelper.java
final class BakedQuadHelper
  static BakedNormals normals(BakedQuad quad)
  static BakedColors colors(BakedQuad quad)
  static boolean hasAmbientOcclusion(BakedQuad quad)
  static BakedQuad create(Vector3fc pos0, Vector3fc pos1, Vector3fc pos2, Vector3fc pos3, long uv0, long uv1, long uv2, long uv3, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade, int lightEmission, BakedNormals normals, BakedColors colors, boolean ambientOcclusion)

// model/CustomBlockModelDefinition.java
interface CustomBlockModelDefinition
  Map<BlockState, BlockStateModel.UnbakedRoot> instantiate(StateDefinition<Block, BlockState> states, Supplier<String> sourceSupplier)
  MapCodec<? extends CustomBlockModelDefinition> codec()

// model/DelegateBlockStateModel.java
abstract class DelegateBlockStateModel implements BlockStateModel
  protected final BlockStateModel delegate
  protected DelegateBlockStateModel(BlockStateModel delegate)
  void collectParts(RandomSource random, List<BlockModelPart> parts)
  TextureAtlasSprite particleIcon()
  void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts)
  TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state)
  List<BlockModelPart> collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)

// model/ModelData.java
final class ModelData
  static final ModelData EMPTY
  Set<ModelProperty<?>> getProperties()
  boolean has(ModelProperty<?> prop)
  <T> T get(ModelProperty<T> prop)
  Builder derive()
  static Builder builder()
  static <T> ModelData of(ModelProperty<T> prop, T value)
  static final class Builder
    <T> Builder with(ModelProperty<T> prop, T value)
    ModelData build()

// model/ModelDataHelper.java
final class ModelDataHelper
  static ModelData get(BlockGetter level, BlockPos pos)

// model/ModelEvent.java
final class ModelEvent
  static final class RegisterStandalone
    RegisterStandalone(BiConsumer<StandaloneModelKey<?>, UnbakedStandaloneModel<?>> registrar)
    <T> void register(StandaloneModelKey<T> key, UnbakedStandaloneModel<T> model)
  static final class BakingCompleted
    BakingCompleted(BakingResult result)
    BakingResult getBakingResult()
  record BakingResult(Map<BlockState, BlockStateModel> blockStateModels)

// model/ModelHelper.java
final class ModelHelper
  static void collectParts(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts)
  static List<BlockModelPart> collectParts(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random)
  static TextureAtlasSprite particleIcon(BlockStateModel model, BlockAndTintGetter level, BlockPos pos, BlockState state)
  static <T> T getStandaloneModel(ModelManager manager, StandaloneModelKey<T> key)
  static ChunkSectionLayer getRenderType(BlockModelPart part, BlockState state)
  static TriState ambientOcclusion(BlockModelPart part)

// model/ModelProperty.java
final class ModelProperty<T> implements Predicate<T>
  ModelProperty()
  ModelProperty(Predicate<T> predicate)
  boolean test(T value)

// model/QuadBakingVertexConsumer.java
final class QuadBakingVertexConsumer implements VertexConsumer
  void setTintIndex(int tintIndex)
  void setDirection(Direction direction)
  void setSprite(TextureAtlasSprite sprite)
  void setShade(boolean shade)
  void setHasAmbientOcclusion(boolean hasAmbientOcclusion)
  void setLightEmission(int lightEmission)
  VertexConsumer addVertex(float x, float y, float z)
  VertexConsumer setColor(int red, int green, int blue, int alpha)
  VertexConsumer setColor(int color)
  VertexConsumer setUv(float u, float v)
  VertexConsumer setUv1(int u, int v)
  VertexConsumer setUv2(int u, int v)
  VertexConsumer setNormal(float x, float y, float z)
  VertexConsumer setLineWidth(float width)
  BakedQuad bakeQuad()

// model/RenderTypeHelper.java
final class RenderTypeHelper
  static RenderType getEntityRenderType(ChunkSectionLayer layer)

// model/StandaloneModelKey.java
final class StandaloneModelKey<T>
  StandaloneModelKey(Supplier<String> name)
  ExtraModelKey<T> fabricKey()
  String toString()

// model/UnbakedStandaloneModel.java
interface UnbakedStandaloneModel<T> extends UnbakedExtraModel<T>

// model/VertexConsumerWrapper.java
abstract class VertexConsumerWrapper implements VertexConsumer
  protected final VertexConsumer parent
  protected VertexConsumerWrapper(VertexConsumer parent)
  VertexConsumer addVertex(float x, float y, float z)
  VertexConsumer setColor(int red, int green, int blue, int alpha)
  VertexConsumer setColor(int color)
  VertexConsumer setUv(float u, float v)
  VertexConsumer setUv1(int u, int v)
  VertexConsumer setUv2(int u, int v)
  VertexConsumer setNormal(float x, float y, float z)
  VertexConsumer setLineWidth(float width)
```

### `io.github.xfacthd.framedblocks.platform.net`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `ClientPacketDistributor` | adapted | N-C2 | New. Working: ClientPlayNetworking.send |
| `HandlerThread` | adapted | N-C2 | New. Enum, constants MAIN and NETWORK; the value is ignored (Fabric runs play handlers on the main thread) |
| `IContainerFactory` | adapted | N-C1 | New. Interface |
| `IPayloadContext` | adapted | N-C2 | New. Interface (player(), enqueueWork()) |
| `IPayloadHandler` | adapted | N-C2 | New. Interface |
| `MenuHelper` | adapted | N-C1 | New. Working: ExtendedScreenHandlerType<BlockPos> menu type + openMenu(player, provider, pos). Used by PoweredFramingSawBlock#openSawMenu |
| `NetworkSetup` | adapted | N-C2 | Working: init() posts RegisterPayloadHandlersEvent, initClient() posts RegisterClientPayloadHandlersEvent |
| `PacketDistributor` | adapted | N-C2 | New. Working: ServerPlayNetworking.send, sendToPlayersTrackingChunk through PlayerLookup.tracking |
| `PayloadRegistrar` | adapted | N-C2 | New. Working: registers S2C/C2S types, C2S handler through ServerPlayNetworking.registerGlobalReceiver; executesOn() is a no-op, the version string is ignored |
| `RegisterClientPayloadHandlersEvent` | adapted | N-C2 | New. Working: registers ClientPlayNetworking global receivers |
| `RegisterPayloadHandlersEvent` | adapted | N-C2 | New. Working: registrar(version) returns a PayloadRegistrar |

Public signatures:

```text
// net/ClientPacketDistributor.java
final class ClientPacketDistributor
  static void sendToServer(CustomPacketPayload payload)

// net/HandlerThread.java
enum HandlerThread
  constants: MAIN, NETWORK

// net/IContainerFactory.java
interface IContainerFactory<T extends AbstractContainerMenu>
  T create(int windowId, Inventory inv, FriendlyByteBuf data)

// net/IPayloadContext.java
interface IPayloadContext
  Player player()
  void enqueueWork(Runnable task)

// net/IPayloadHandler.java
interface IPayloadHandler<T extends CustomPacketPayload>
  void handle(T payload, IPayloadContext context)

// net/MenuHelper.java
final class MenuHelper
  static <T extends AbstractContainerMenu> MenuType<T> createPosMenuType(IContainerFactory<T> factory)
  static void openMenu(Player player, MenuProvider provider, BlockPos pos)

// net/NetworkSetup.java
final class NetworkSetup
  static void init()
  static void initClient()

// net/PacketDistributor.java
final class PacketDistributor
  static void sendToPlayer(ServerPlayer player, CustomPacketPayload payload)
  static void sendToPlayersTrackingChunk(ServerLevel level, ChunkPos chunk, CustomPacketPayload payload)

// net/PayloadRegistrar.java
final class PayloadRegistrar
  PayloadRegistrar executesOn(HandlerThread thread)
  <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec)
  <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler)

// net/RegisterClientPayloadHandlersEvent.java
final class RegisterClientPayloadHandlersEvent
  <T extends CustomPacketPayload> void register(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler)

// net/RegisterPayloadHandlersEvent.java
final class RegisterPayloadHandlersEvent
  PayloadRegistrar registrar(String version)
```

### `io.github.xfacthd.framedblocks.platform.registry`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `DeferredBlock` | adapted | N-0B (done) | Carried over; ResourceLocation -> Identifier |
| `DeferredHolder` | adapted | N-0B (done) | Carried over; ResourceLocation -> Identifier, 1.21.11 Holder API |
| `DeferredItem` | adapted | N-0B (done) | Carried over; ResourceLocation -> Identifier |
| `DeferredRegister` | adapted | N-0B (done); N-C1 owns the registration order | Carried over and reworked: entries are collected, registerAll() eagerly registers them into the registry and binds the holders; makeRegistry(sync) uses FabricRegistryBuilder. No mod bus. Javadoc owner tag says N-C1 |

Public signatures:

```text
// registry/DeferredBlock.java
class DeferredBlock<T extends Block> extends DeferredHolder<Block, T> implements ItemLike
  protected DeferredBlock(ResourceKey<Block> key)
  Item asItem()
  static <T extends Block> DeferredBlock<T> createBlock(Identifier id)
  static <T extends Block> DeferredBlock<T> createBlock(ResourceKey<Block> key)

// registry/DeferredHolder.java
class DeferredHolder<R, T extends R> implements Holder<R>, Supplier<T>
  protected DeferredHolder(ResourceKey<R> key)
  T value()
  T get()
  Identifier getId()
  ResourceKey<R> getKey()
  boolean isBound()
  boolean is(Identifier id)
  boolean is(ResourceKey<R> key)
  boolean is(Predicate<ResourceKey<R>> filter)
  boolean is(TagKey<R> tag)
  boolean is(Holder<R> other)
  Stream<TagKey<R>> tags()
  Either<ResourceKey<R>, R> unwrap()
  Optional<ResourceKey<R>> unwrapKey()
  Kind kind()
  boolean canSerializeIn(HolderOwner<R> owner)
  String getRegisteredName()
  boolean equals(Object obj)
  int hashCode()
  String toString()
  static <T, R extends T> DeferredHolder<T, R> create(ResourceKey<? extends Registry<T>> registryKey, Identifier id)
  static <T, R extends T> DeferredHolder<T, R> create(ResourceKey<T> key)

// registry/DeferredItem.java
class DeferredItem<T extends Item> extends DeferredHolder<Item, T> implements ItemLike
  protected DeferredItem(ResourceKey<Item> key)
  Item asItem()
  static <T extends Item> DeferredItem<T> createItem(Identifier id)
  static <T extends Item> DeferredItem<T> createItem(ResourceKey<Item> key)

// registry/DeferredRegister.java
class DeferredRegister<T>
  protected DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace)
  <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier)
  protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, Identifier id)
  void registerAll()
  Collection<DeferredHolder<T, ? extends T>> getEntries()
  ResourceKey<? extends Registry<T>> getRegistryKey()
  String getNamespace()
  Registry<T> makeRegistry(boolean sync)
  static <T> DeferredRegister<T> create(Registry<T> registry, String namespace)
  static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace)
  static <T> DeferredRegister<T> create(Identifier registryName, String namespace)
  static Blocks createBlocks(String namespace)
  static Items createItems(String namespace)
  static class Blocks extends DeferredRegister<Block>
    protected Blocks(String namespace)
    protected <I extends Block> DeferredHolder<Block, I> createHolder(ResourceKey<? extends Registry<Block>> registryKey, Identifier id)
    <B extends Block> DeferredBlock<B> register(String name, Supplier<? extends B> supplier)
    <B extends Block> DeferredBlock<B> registerBlock(String name, Function<BlockBehaviour.Properties, ? extends B> factory)
  static class Items extends DeferredRegister<Item>
    protected Items(String namespace)
    protected <I extends Item> DeferredHolder<Item, I> createHolder(ResourceKey<? extends Registry<Item>> registryKey, Identifier id)
    <I extends Item> DeferredItem<I> register(String name, Supplier<? extends I> supplier)
    <I extends Item> DeferredItem<I> registerItem(String name, Function<Item.Properties, ? extends I> factory)
    DeferredItem<Item> registerSimpleItem(String name)
    DeferredItem<BlockItem> registerSimpleBlockItem(Holder<Block> block)
  static class DataComponents extends DeferredRegister<DataComponentType<?>>
    protected DataComponents(ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, String namespace)
    <D> DeferredHolder<DataComponentType<?>, DataComponentType<D>> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<D>> builder)
```

### `io.github.xfacthd.framedblocks.platform.transfer`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `BlockCapability` | adapted | N-C3 | New. Id holder, the lookup is chosen by `TransferSetup` from the capability constant |
| `Capabilities` | adapted | N-C3 | New. Constants Item.BLOCK (ItemStorage.SIDED), Fluid.BLOCK (FluidStorage.SIDED), Fluid.ITEM (FluidStorage.ITEM), Energy.BLOCK (Team Reborn EnergyStorage.SIDED) |
| `DelegatingResourceHandler` | implemented | N-C3 | Forwards the indexed calls only. The index-less insert()/extract() overrides of the stub were removed (they bypassed per-slot restrictions of subclasses such as `ExternalItemResourceHandler`), the interface defaults loop over the indexed calls |
| `EnergyHandler` | adapted | N-C3 | New. Interface |
| `FluidResource` | adapted | N-C3 | New. Working immutable fluid + component patch |
| `FluidStack` | adapted | N-C3 | Carried over from the 1.21.1 port and adapted to 1.21.11 (codecs). Amounts are in mB, not Fabric droplets |
| `FluidStacksResourceHandler` | implemented | N-C3 | Leaf handler (amounts in mB): one private snapshot participant per tank, notifications from the final commit only, serialize()/deserialize() store/read `tank_<i>` |
| `FluidType` | implemented | N-C3 | BUCKET_VOLUME = 1000 (mB), getDescription(fluid) via the fluid translation key. Added: `DROPLETS_PER_MB`, `toMillibuckets(long)`, `toDroplets(int)` |
| `FluidUtil` | implemented | N-C3 | interactWithFluidHandler() runs `FluidStorageUtil.interactWithFluidStorage` on the Fabric view of the handler |
| `IndexModifier` | adapted | N-C3 | New. Interface |
| `ItemAccess` | implemented | N-C3 | Interface unchanged, `of(ContainerItemContext)` added. forStack() = in-place leaf (own participant), forPlayerInteraction() = `ContainerItemContext.forPlayerInteraction` (overflow into the inventory, creative never consumes). `HandItemAccess` removed (replaced by the package-private `ContextItemAccess`), `StackItemAccess` keeps its name but its constructor/fields changed |
| `ItemAccessFluidHandler` | implemented | N-C3 | Single tank in a data component, changes are an extract+insert exchange on the ItemAccess in a nested transaction, no state (and no participant) of its own |
| `ItemCapability` | adapted | N-C3 | New. Id + type holder, other than Fluid.ITEM it maps to an `ItemApiLookup` with the same id |
| `ItemCapabilityHelper` | implemented | N-C3 | Fluid item capability: registered providers first, then Fabric `FluidStorage.ITEM` wrapped in `FabricFluidStorageHandler`; all other capabilities via an `ItemApiLookup`; invalidateCapabilities() stays a no-op (documented) |
| `ItemResource` | implemented | N-C3 | Added `of(ItemVariant)`, `toVariant()`; toStack() now uses the registry holder (a `Holder.direct` stack failed tag checks) |
| `ItemStacksResourceHandler` | implemented | N-C3 | Leaf handler: one private snapshot participant per slot, stacks are replaced never mutated, notifications from the final commit only (once per changed slot, with the previous stack); capacity is 0 for a resource `isValid` rejects |
| `RegisterCapabilitiesEvent` | implemented | N-C3 | Collector, bound to the Fabric lookups by `TransferSetup` |
| `Resource` | adapted | N-C3 | New. Interface |
| `ResourceHandler` | implemented | N-C3 | Interface; the index-less insert()/extract() defaults loop over the indexed calls (plain slot order, empty resource / negative amount throw like NeoForge) |
| `ResourceHandlerSlot` | implemented | N-C3 | Menu slot which caches the stack it returned from getItem(); setChanged() writes an in-place modified stack back through the IndexModifier (shift-click relies on it) |
| `ResourceHandlerUtil` | adapted | N-C3 | New. Working comparator signal calculation |
| `ResourceStack` | adapted | N-C3 | New. Record |
| `SimpleEnergyHandler` | implemented | N-C3 | Leaf handler: private snapshot participant, onEnergyChanged() from the final commit only |
| `SimpleFluidContent` | adapted | N-C3 | Carried over from the 1.21.1 port and adapted (codecs, 1.21.11 FluidStack) |
| `Transaction` | implemented | N-C3 | Wrapper around the Fabric Transaction. Deviation: `open(null)`/`openRoot()` nest into the current Fabric transaction instead of throwing; `abort()` added |
| `TransactionContext` | implemented | N-C3 | Interface exposing the wrapped Fabric context; `of(fabricContext)` added |
| `TransferSetup` | implemented | N-C3 | Posts the event and binds item/fluid block, fluid item and other item registrations to the Fabric lookups; energy is bound by `EnergyCompat` only if Team Reborn Energy is loaded |
| `VanillaContainerWrapper` | implemented | N-C3 | Stateless view over Fabric `InventoryStorage.of(container, side)`; `of(container, side)` (index mapped to the container slot for a `WorldlyContainer` with a side) and `storage()` added |
| `ContextItemAccess` | implemented | N-C3 | New, package-private. Stateless `ItemAccess` over a Fabric `ContainerItemContext` |
| `FabricFluidStorageHandler` | implemented | N-C3 | New. Consumes a Fabric `Storage<FluidVariant>` as `ResourceHandler<FluidResource>` (mB over droplets, nested transactions, aborts on fractions of a millibucket) |
| `FluidResourceHandlerStorage` | implemented | N-C3 | New. Stateless Fabric `Storage<FluidVariant>` view of a fluid `ResourceHandler` |
| `ItemAccessContext` | implemented | N-C3 | New, package-private. Presents an `ItemAccess` as a Fabric `ContainerItemContext` |
| `ItemResourceHandlerStorage` | implemented | N-C3 | New. Stateless Fabric `SlottedStorage<ItemVariant>` view of an item `ResourceHandler` |
| `TrackedParticipant` | implemented | N-C3 | New, package-private. Snapshot participant base of the leaf handlers (reports the change once, on final commit) |

Public signatures:

```text
// transfer/BlockCapability.java
final class BlockCapability<T, C>
  Identifier id()
  String toString()
  static <T, C> BlockCapability<T, C> create(Identifier id)

// transfer/Capabilities.java
final class Capabilities
  static final class Item
    static final BlockCapability<ResourceHandler<ItemResource>, Direction> BLOCK
  static final class Fluid
    static final BlockCapability<ResourceHandler<FluidResource>, Direction> BLOCK
    static final ItemCapability<ResourceHandler<FluidResource>, ItemAccess> ITEM
  static final class Energy
    static final BlockCapability<EnergyHandler, Direction> BLOCK

// transfer/DelegatingResourceHandler.java
class DelegatingResourceHandler<T extends Resource> implements ResourceHandler<T>
  protected final Supplier<ResourceHandler<T>> delegate
  DelegatingResourceHandler(ResourceHandler<T> delegate)
  DelegatingResourceHandler(Supplier<ResourceHandler<T>> delegate)
  int size()
  T getResource(int index)
  long getAmountAsLong(int index)
  long getCapacityAsLong(int index, T resource)
  boolean isValid(int index, T resource)
  int insert(int index, T resource, int amount, TransactionContext transaction)
  int extract(int index, T resource, int amount, TransactionContext transaction)
  int insert(T resource, int amount, TransactionContext transaction)
  int extract(T resource, int amount, TransactionContext transaction)

// transfer/EnergyHandler.java
interface EnergyHandler
  long getAmountAsLong()
  default int getAmountAsInt()
  long getCapacityAsLong()
  default int getCapacityAsInt()
  int insert(int amount, TransactionContext transaction)
  int extract(int amount, TransactionContext transaction)

// transfer/FluidResource.java
final class FluidResource implements Resource
  static final FluidResource EMPTY
  static final Codec<FluidResource> CODEC
  static FluidResource of(Fluid fluid)
  static FluidResource of(Fluid fluid, DataComponentPatch patch)
  static FluidResource of(FluidStack stack)
  boolean isEmpty()
  Fluid getFluid()
  DataComponentPatch getComponentsPatch()
  boolean isComponentsPatchEmpty()
  boolean is(Fluid fluid)
  boolean matches(FluidStack stack)
  FluidStack toStack(int amount)
  boolean equals(Object obj)
  int hashCode()
  String toString()

// transfer/FluidStack.java
final class FluidStack
  static final FluidStack EMPTY
  static final Codec<FluidStack> CODEC
  static final Codec<FluidStack> OPTIONAL_CODEC
  static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC
  FluidStack(Fluid fluid, int amount)
  FluidStack(Fluid fluid, int amount, DataComponentPatch patch)
  boolean isEmpty()
  Fluid getFluid()
  int getAmount()
  void setAmount(int amount)
  DataComponentPatch getComponentsPatch()
  FluidStack copy()
  FluidStack copyWithAmount(int amount)
  boolean equals(Object obj)
  int hashCode()
  String toString()

// transfer/FluidStacksResourceHandler.java
class FluidStacksResourceHandler implements ResourceHandler<FluidResource>, ValueIOSerializable
  protected final NonNullList<FluidStack> stacks
  protected final int capacity
  FluidStacksResourceHandler(int size, int capacity)
  int size()
  FluidResource getResource(int index)
  long getAmountAsLong(int index)
  long getCapacityAsLong(int index, FluidResource resource)
  boolean isValid(int index, FluidResource resource)
  int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
  int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
  void set(int index, FluidResource resource, int amount)
  protected void onContentsChanged(int index, FluidStack previousContents)
  void serialize(ValueOutput output)
  void deserialize(ValueInput input)

// transfer/FluidType.java
final class FluidType
  static final int BUCKET_VOLUME
  static MutableComponent getDescription(Fluid fluid)

// transfer/FluidUtil.java
final class FluidUtil
  static boolean interactWithFluidHandler(Player player, InteractionHand hand, BlockPos pos, ResourceHandler<FluidResource> handler)

// transfer/IndexModifier.java
interface IndexModifier<T extends Resource>
  void set(int index, T resource, int amount)

// transfer/ItemAccess.java
interface ItemAccess
  ItemResource getResource()
  int getAmount()
  int insert(ItemResource resource, int amount, TransactionContext transaction)
  int extract(ItemResource resource, int amount, TransactionContext transaction)
  default <T> T getCapability(ItemCapability<T, ItemAccess> capability)
  static ItemAccess forStack(ItemStack stack)
  static ItemAccess forPlayerInteraction(Player player, InteractionHand hand)
  class StackItemAccess implements ItemAccess
    protected ItemStack stack
    protected StackItemAccess(ItemStack stack)
    ItemResource getResource()
    int getAmount()
    int insert(ItemResource resource, int amount, TransactionContext transaction)
    int extract(ItemResource resource, int amount, TransactionContext transaction)
  class HandItemAccess extends StackItemAccess
    protected HandItemAccess(Player player, InteractionHand hand)
    ItemResource getResource()
    int getAmount()

// transfer/ItemAccessFluidHandler.java
class ItemAccessFluidHandler implements ResourceHandler<FluidResource>
  ItemAccessFluidHandler(ItemAccess itemAccess, DataComponentType<SimpleFluidContent> component, int capacity)
  int size()
  FluidResource getResource(int index)
  long getAmountAsLong(int index)
  long getCapacityAsLong(int index, FluidResource resource)
  boolean isValid(int index, FluidResource resource)
  int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
  int extract(int index, FluidResource resource, int amount, TransactionContext transaction)

// transfer/ItemCapability.java
final class ItemCapability<T, C>
  Identifier id()
  Class<T> type()
  Class<C> contextType()
  String toString()
  static <T> ItemCapability<T, Void> createVoid(Identifier id, Class<T> type)
  static <T, C> ItemCapability<T, C> create(Identifier id, Class<T> type, Class<C> contextType)

// transfer/ItemCapabilityHelper.java
final class ItemCapabilityHelper
  static <T, C> T getCapability(ItemStack stack, ItemCapability<T, C> capability, C context)
  static <T> T getCapability(ItemStack stack, ItemCapability<T, Void> capability)
  static void invalidateCapabilities(BlockEntity blockEntity)

// transfer/ItemResource.java
final class ItemResource implements Resource
  static final ItemResource EMPTY
  static final Codec<ItemResource> CODEC
  static final Codec<ItemResource> OPTIONAL_CODEC
  static final StreamCodec<RegistryFriendlyByteBuf, ItemResource> STREAM_CODEC
  static ItemResource of(ItemLike item)
  static ItemResource of(ItemLike item, DataComponentPatch patch)
  static ItemResource of(Holder<Item> item)
  static ItemResource of(Holder<Item> item, DataComponentPatch patch)
  static ItemResource of(ItemStack stack)
  boolean isEmpty()
  Item getItem()
  DataComponentPatch getComponentsPatch()
  boolean isComponentsPatchEmpty()
  <T> T get(DataComponentType<? extends T> type)
  <T> T getOrDefault(DataComponentType<? extends T> type, T fallback)
  boolean has(DataComponentType<?> type)
  boolean is(ItemLike item)
  boolean is(TagKey<Item> tag)
  boolean is(Holder<Item> holder)
  boolean matches(ItemStack stack)
  int getMaxStackSize()
  ItemStack toStack()
  ItemStack toStack(int count)
  boolean equals(Object obj)
  int hashCode()
  String toString()

// transfer/ItemStacksResourceHandler.java
class ItemStacksResourceHandler implements ResourceHandler<ItemResource>, ValueIOSerializable
  protected final NonNullList<ItemStack> stacks
  ItemStacksResourceHandler(int size)
  int size()
  ItemResource getResource(int index)
  long getAmountAsLong(int index)
  long getCapacityAsLong(int index, ItemResource resource)
  protected int getSlotLimit(int index)
  boolean isValid(int index, ItemResource resource)
  int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
  int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
  void set(int index, ItemResource resource, int amount)
  protected void onContentsChanged(int index, ItemStack previousContents)
  void serialize(ValueOutput output)
  void deserialize(ValueInput input)

// transfer/RegisterCapabilitiesEvent.java
final class RegisterCapabilitiesEvent
  <T, C, BE extends BlockEntity> void registerBlockEntity(BlockCapability<T, C> capability, BlockEntityType<BE> type, BlockEntityCapabilityProvider<? super BE, C, T> provider)
  <T, C> void registerItem(ItemCapability<T, C> capability, ItemCapabilityProvider<T, C> provider, ItemLike... items)
  List<BlockEntityRegistration<?, ?, ?>> getBlockEntityRegistrations()
  List<ItemRegistration<?, ?>> getItemRegistrations()
  interface BlockEntityCapabilityProvider<BE extends BlockEntity, C, T>
    T getCapability(BE blockEntity, C context)
  interface ItemCapabilityProvider<T, C>
    T getCapability(ItemStack stack, C context)
  record BlockEntityRegistration<T, C, BE extends BlockEntity>(BlockCapability<T, C> capability, BlockEntityType<BE> type, BlockEntityCapabilityProvider<? super BE, C, T> provider)
  record ItemRegistration<T, C>(ItemCapability<T, C> capability, ItemCapabilityProvider<T, C> provider, ItemLike[] items)

// transfer/Resource.java
interface Resource
  boolean isEmpty()

// transfer/ResourceHandler.java
interface ResourceHandler<T extends Resource>
  int size()
  T getResource(int index)
  long getAmountAsLong(int index)
  default int getAmountAsInt(int index)
  long getCapacityAsLong(int index, T resource)
  default int getCapacityAsInt(int index, T resource)
  boolean isValid(int index, T resource)
  int insert(int index, T resource, int amount, TransactionContext transaction)
  int extract(int index, T resource, int amount, TransactionContext transaction)
  default int insert(T resource, int amount, TransactionContext transaction)
  default int extract(T resource, int amount, TransactionContext transaction)

// transfer/ResourceHandlerSlot.java
class ResourceHandlerSlot extends Slot
  ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> indexModifier, int index, int x, int y)
  ItemStack getItem()
  boolean hasItem()
  void set(ItemStack stack)
  void initialize(ItemStack stack)
  boolean mayPlace(ItemStack stack)
  boolean mayPickup(Player player)
  ItemStack remove(int amount)
  int getMaxStackSize()
  int getMaxStackSize(ItemStack stack)
  boolean isSameInventory(Slot other)

// transfer/ResourceHandlerUtil.java
final class ResourceHandlerUtil
  static int getRedstoneSignalFromResourceHandler(ResourceHandler<?> handler)

// transfer/ResourceStack.java
record ResourceStack<T extends Resource>(T resource, int amount)
  boolean isEmpty()

// transfer/SimpleEnergyHandler.java
class SimpleEnergyHandler implements EnergyHandler, ValueIOSerializable
  protected int energy
  protected int capacity
  protected int maxInsert
  protected int maxExtract
  SimpleEnergyHandler(int capacity, int maxInsert, int maxExtract)
  long getAmountAsLong()
  long getCapacityAsLong()
  int insert(int amount, TransactionContext transaction)
  int extract(int amount, TransactionContext transaction)
  protected void onEnergyChanged(int previousEnergy)
  void serialize(ValueOutput output)
  void deserialize(ValueInput input)

// transfer/SimpleFluidContent.java
final class SimpleFluidContent
  static final SimpleFluidContent EMPTY
  static final Codec<SimpleFluidContent> CODEC
  static final StreamCodec<RegistryFriendlyByteBuf, SimpleFluidContent> STREAM_CODEC
  static SimpleFluidContent copyOf(FluidStack stack)
  FluidStack copy()
  boolean isEmpty()
  Fluid getFluid()
  int getAmount()
  boolean equals(Object obj)
  int hashCode()

// transfer/Transaction.java
final class Transaction implements TransactionContext, AutoCloseable
  static Transaction open(TransactionContext parent)
  static Transaction openRoot()
  void commit()
  void close()
  net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric()

// transfer/TransactionContext.java
interface TransactionContext
  net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric()

// transfer/TransferSetup.java
final class TransferSetup
  static void init()

// transfer/VanillaContainerWrapper.java
final class VanillaContainerWrapper implements ResourceHandler<ItemResource>
  static VanillaContainerWrapper of(Container container)
  int size()
  ItemResource getResource(int index)
  long getAmountAsLong(int index)
  long getCapacityAsLong(int index, ItemResource resource)
  boolean isValid(int index, ItemResource resource)
  int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
  int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
```

### `io.github.xfacthd.framedblocks.platform.util`

| Class | Kind | Owner | Notes / stub behaviour |
|---|---|---|---|
| `BlockHooks` | adapted | N-0B (done), N-C4a (done) | Position-dependent block queries (NeoForge `IBlockStateExtension`). Framed blocks -> `IFramedBlock` hook methods, all other blocks -> NeoForge defaults (fire odds through `InvokerFireBlock`, not `FlammableBlockRegistry`). Called by the N-C4a mixins, see `docs/port/contracts/n-c4a.md` |
| `ConcatenatedListView` | verbatim | N-0B (done) | Concatenating list view |
| `ItemAbilities` | adapted | N-0B (done) | Carried over; AXE_SCRAPE added, pickaxe check via ItemTags.PICKAXES only |
| `ItemAbility` | verbatim | N-0B (done) | Named ability key |
| `ItemAbilityProvider` | verbatim | N-0B (done) | Implemented by FramedToolItem |
| `Lazy` | verbatim | N-0B (done) | Lazy supplier with invalidate() |
| `ValueIOSerializable` | adapted | N-0B (done) | New. serialize(ValueOutput)/deserialize(ValueInput), replaces the NeoForge interface |

Public signatures:

```text
// util/BlockHooks.java
final class BlockHooks
  static SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity)
  static float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity)
  static float getFrictionBelow(Entity entity, Block block, float vanillaFriction)
  static float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion)
  static boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction face)
  static int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction face)
  static int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction face)
  static boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction side)
  static boolean ignitedByLava(BlockState state, BlockGetter level, BlockPos pos, Direction face)
  static boolean defaultIgnitedByLava(BlockState state)
  static TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction side, BlockState plant)
  static int getLightEmission(BlockState state, BlockGetter level, BlockPos pos)
  static boolean shouldDisplayFluidOverlay(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluid)
  static boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity)
  static boolean defaultCanEntityDestroy(BlockState state, Entity entity)
  static Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos)
  static boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity)
  static boolean addLandingEffects(BlockState state, ServerLevel level, BlockPos pos, BlockState sameState, LivingEntity entity, int count)
  static void playStepSound(BlockState state, Level level, BlockPos pos, Entity entity, float volumeMult, float pitchMult)
  static void playFallSound(BlockState state, Level level, BlockPos pos, LivingEntity entity)
  static boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity)
  static boolean makesOpenTrapdoorAboveClimbable(BlockState state, LevelReader level, BlockPos pos, BlockState trapdoorState)
  static SoundEvent getPlaceSound(BlockItem item, BlockState state, Level level, BlockPos pos, Player player, IFramedBlockItem.PlaceSoundGetter vanillaSound)

// util/ConcatenatedListView.java
final class ConcatenatedListView<T> extends AbstractList<T> implements RandomAccess
  int size()
  boolean isEmpty()
  T get(int index)
  Iterator<T> iterator()
  static <T> List<T> of(List<? extends List<? extends T>> lists)
  static <T> List<T> of(List<? extends T>... lists)

// util/ItemAbilities.java
final class ItemAbilities
  static final ItemAbility AXE_SCRAPE
  static final ItemAbility AXE_WAX_OFF
  static final ItemAbility PICKAXE_DIG
  static boolean canPerform(ItemStack stack, ItemAbility ability)

// util/ItemAbility.java
final class ItemAbility
  static ItemAbility get(String name)
  String name()
  String toString()

// util/ItemAbilityProvider.java
interface ItemAbilityProvider
  boolean canPerformAction(ItemStack stack, ItemAbility ability)

// util/Lazy.java
final class Lazy<T> implements Supplier<T>
  T get()
  void invalidate()
  static <T> Lazy<T> of(Supplier<T> factory)

// util/ValueIOSerializable.java
interface ValueIOSerializable
  void serialize(ValueOutput output)
  void deserialize(ValueInput input)
```

## Stubbed call sites (every `TODO N-` marker in `src/`)

55 markers (`grep -rn "TODO N-" src`; note that `git grep` does not see the untracked `platform/` directory). Paths relative to `src/main/java/io/github/xfacthd/framedblocks/`.

- `client/apiimpl/InternalClientApiImpl.java:128` — N-B1 — vanilla block model definitions cannot wrap custom definitions, NeoForge patched a constructor for this
- `client/apiimpl/InternalClientApiImpl.java:129` — N-B1 — createFramedBlockDefinition() throws UnsupportedOperationException("TODO N-B1") (message of the marker above)
- `client/FBClient.java:152` — N-B3 — post this event from the Fabric world render events. The indicator has to run after the outline renderer, also if the event was cancelled
- `client/FBClient.java:565` — N-E1 — replaces NeoForge's InitializeClientRegistriesEvent which fires before the first resource reload, N-B1: ModelWrappingManager.fireRegistration() has to run before the models are loaded
- `client/model/FluidModel.java:60` — N-B3 — bake the bare fluid model with the fluid's textures, relies on NeoForge patches to ModelManager (getModelBakery()), ResolvedModel (getTopAdditionalProperties()) and SimpleModelWrapper (chunk layer). Fabric: ModelModifier.AfterBakeBlock/ExtraModelKey
- `client/model/unbaked/FramedBlockModelDefinition.java:34` — N-B1 — NeoForge exposes the vanilla definition codec (BlockModelDefinition.VANILLA_CODEC) and the single variant map codec (SingleVariant.Unbaked.MAP_CODEC)
- `client/model/unbaked/FramedBlockModelDefinition.java:68` — N-B1 — relies on NeoForge's BlockModelDefinition#instantiateVanilla()
- `client/model/unbaked/FramedBlockModelDefinition.java:69` — N-B1 — instantiateVanilla() throws UnsupportedOperationException("TODO N-B1") (message of the marker above)
- `client/render/block/FramedChestRenderer.java:150` — N-E1 — NeoForge hook, has to be supplied through a mixin on Fabric
- `client/render/block/FramedSignRenderer.java:90` — N-E1 — NeoForge hook, has to be supplied through a mixin on Fabric
- `client/render/debug/FramedBlockDebugRenderer.java:107` — N-B3 — post these events from the Fabric world render events
- `client/render/special/GhostBlockRenderer.java:363` — N-B3 — post these events from the Fabric world render events (AfterParticles has no Fabric counterpart)
- `client/screen/overlay/BlockInteractOverlayLayer.java:61` — N-E1 — verify the position in the HUD, NeoForge's registerAboveAll() puts the layer above all vanilla elements
- `client/screen/overlay/BlockInteractOverlayWrapper.java:114` — N-E1 — NeoForge tracks the height of the left and right HUD stacks in Gui#leftHeight/rightHeight, use the vanilla default (39)
- `common/compat/additionalplacements/AdditionalPlacementsCompat.java:14` — N-K — verify the blacklister is applied
- `common/compat/diagonalblocks/DiagonalBlocksCompat.java:31` — N-K — verify against Diagonal Blocks 21.11.1
- `common/compat/jei/camo/JeiCamoApplicationDummyIngredient.java:18` — N-K — replaces the NeoForge ICustomIngredient + IngredientType, the serializer has to be registered on init
- `common/crafting/saw/FramingSawRecipeAdditive.java:58` — N-C1 — relies on an access widener for Ingredient#values, NeoForge exposes Ingredient#getValues()
- `platform/client/ClientEffectsSetup.java:12` — N-E2 — stub body of init(): no-op
- `platform/client/IClientFluidTypeExtensions.java:66` — N-B3 — of(Fluid): query the FluidRenderHandlerRegistry for sprites and tint; currently always water/lava textures with white tint
- `platform/client/RenderingSetup.java:13` — N-B1 — stub body of init(): no-op
- `platform/light/AuxLightAccess.java:21` — N-C5 — stub body of get(): resolve the per-chunk light store; currently returns null
- `platform/light/LightSetup.java:12` — N-C5 — stub body of init(): no-op
- `platform/model/BakedColors.java:5` — N-B1 — javadoc reference: vanilla BakedQuad cannot carry per-vertex colors, BakedQuadHelper.colors() returns EMPTY
- `platform/model/BakedNormals.java:11` — N-B1 — javadoc reference: vanilla BakedQuad cannot carry per-vertex normals, BakedQuadHelper derives them from the positions
- `platform/model/BakedQuadHelper.java:19` — N-B1 — normals(): carry explicit normals of the source quads; currently derived from the vertex positions
- `platform/model/BakedQuadHelper.java:27` — N-B1 — stub body of colors(): returns BakedColors.EMPTY
- `platform/model/BakedQuadHelper.java:33` — N-B1 — hasAmbientOcclusion(): per-quad AO is folded into the part level AO; currently always true
- `platform/model/BakedQuadHelper.java:59` — N-B1 — stub body of create(): builds a vanilla BakedQuad, normals/colors/AO arguments are dropped
- `platform/model/ModelHelper.java:42` — N-B1 — collectParts(): models which only implement emitQuads() must be captured through a mesh; currently falls back to the vanilla 4-arg collectParts
- `platform/model/RenderTypeHelper.java:19` — N-B1 — getEntityRenderType(): verify the layer mapping against NeoForge

Per lane (N-0B state; resolved since: N-B1, N-C1, N-C2, N-C3, N-C4b (its single TODO, EventHandler brush handling, is gone), N-C5, N-E2, see docs/port/contracts/): N-B1 14, N-B3 5, N-C1 1, N-C2 3, N-C3 20, N-C5 2, N-E1 5, N-E2 1, N-K 3.

Other `TODO` comments in the tree (no lane tag) are upstream's own and untouched: `IFramedBlock.java:91`, `SlopeToggleBlock.java:9`, `FramedDoubleBlockModel.java:69`, `BlockOverlayCacheKey.java:166`, `BlockOverlayGenerator.java:95,118`, `FramedPaneBlock.java:98`, `FramedDiagonalGlassPaneBlock.java:99`, `FramingSawTransferHandler.java:83,94`, `FramedSolidPrismSlopePanelCorner{,Wall}Block.java:9`.

## Entrypoints

`fabric.mod.json` entrypoints: `main` → `io.github.xfacthd.framedblocks.FramedBlocks` (ModInitializer), `client` → `io.github.xfacthd.framedblocks.client.FBClient` (ClientModInitializer), plus `jei_mod_plugin` (FramedJeiPlugin), `jade` (FramedJadePlugin) and `additional-placements-generators` (AdditionalPlacementsCompat); all five classes exist. Ownership: `FramedBlocks` N-C1 (init order), `FBClient` N-E1; other lanes only touch their `XxxSetup.init()` bodies.

### FramedBlocks#onInitialize() (`…/FramedBlocks.java`)

| Step | Call | Lane that owns the body |
|---|---|---|
| 1 | `ClientConfig.init()`, `ServerConfig.init()`, `DevToolsConfig.init()` (FCAP v5 `ConfigRegistry` + `ModConfigEvents`, configs load on registration) | N-C2 |
| 2 | `CompatHandler.initEarly()` (Diagonal Blocks block-factory overrides, must precede block registration and must not load `FBContent`) | N-K |
| 3 | `FramedRegistries.init()` (camo container factory registry, `FabricRegistryBuilder`), `DynamicRegistrySetup.init()` (`framedblocks:block_overlay` synced datapack registry) | N-C1 |
| 4 | `FBContent.init()` (explicit `registerAll()` order: data components, camo factories, blocks, items, BE types, menus, recipe types/serializers/book categories/displays, creative tabs, particles, loot types, then `CustomIngredientSerializer.register` for the JEI dummy ingredient) | N-C1 |
| 5 | `ModEvents.addListener(...)` for `RegisterCapabilitiesEvent` (CapabilitySetup), `RegisterPayloadHandlersEvent` (NetworkHandler), `RegisterBlueprintCopyBehavioursEvent`, `RegisterDataMapTypesEvent`, `DataMapsUpdatedEvent` | N-C3 / N-C2 / N-C1 |
| 6 | **Lane hooks, in this order:** `TransferSetup.init()` (N-C3, binds the Fabric lookups), `NetworkSetup.init()` (N-C2, posts the payload registration event, works), `DataMapSetup.init()` (N-C2, stub), `LightSetup.init()` (N-C5, stub) | see left |
| 7 | `extendPoiTypes()` (lightning rod POI via access widener) | N-C1 |
| 8 | BE load queue: `ServerBlockEntityEvents.BLOCK_ENTITY_LOAD` → `FreshBlockEntityQueue.enqueue`, `START_WORLD_TICK` → `drain`, `SERVER_STOPPED` → `clear`; client counterparts in nested `ClientHooks` (only if `Platform.isClient()`) | N-C4b (verified, done) |
| 9 | `AttackBlockCallback` → `EventHandler.onBlockLeftClick`; the brush handling is NOT a `UseBlockCallback` any more: `EventHandler.isBrushUsedOnFramedBlock` is queried by the `useItemOn` mixins (N-C4b, done), `SERVER_STOPPED` → `EventHandler`/`CullingUpdateTracker.onServerShutdown`, `START_WORLD_TICK` → `CullingUpdateTracker.onServerLevelTick`, `FramingSawRecipeCache.init()` | N-C4b / N-C2 |
| 10 | Non-production only: `ShapeReloader` and `StateCacheBuilder.CacheReloader` registered through `ResourceLoader` (`SERVER_DATA`) | N-C1 |
| 11 | `FullFacePredicates`, `SideSkipPredicates`, `ConnectionPredicates`, `BlockOverlayPredicates` `.PREDICATES.initialize()` | N-C1 |
| 12 | `CompatHandler.init()` (AtlasViewer, Diagonal Blocks client part, JEI, Searchables) | N-K |
| 13 | `CommonLifecycleEvents.TAGS_LOADED` → `onCommonSetup()` (once, synchronized): `StateCacheBuilder.ensureStateCachesInitialized()`, `FramedBlueprintItem.init()`, `CompatHandler.commonSetup()`, `CamoContainerFactories.registerCamoFactories()` | N-C1 |
| 14 | `initialized = true` (read by the unused `isInitialized()`) | N-C1 |

### FBClient#onInitializeClient() (`…/client/FBClient.java`)

| Step | Call | Lane |
|---|---|---|
| 1 | `ModEvents.addListener(...)` for the own add-on events (`AttachDebugRenderersEvent`, `RegisterBlockItemModelProvidersEvent`, `RegisterItemTintProvidersEvent`, `RegisterBlockInteractOverlaysEvent`, `RegisterModelWrappersEvent`, `RegisterOutlineRenderersEvent`, `RegisterGhostRenderBehavioursEvent`, `ModelEvent.RegisterStandalone` (x2), `ModelEvent.BakingCompleted`, `RegisterClientPayloadHandlersEvent`) | N-B1 / N-B2 / N-B3 / N-C2 |
| 2 | `ExtractBlockOutlineRenderStateEvent` listeners (BlockOutlineRenderer, then CollapsibleBlockIndicatorRenderer). **Nothing posts this event yet** (TODO N-B3, `FBClient.java:152`) | N-B3 |
| 3 | `registerItemModelTypes()` (writes the `ID_MAPPER`s of `ItemModels`, `ConditionalItemModelProperties`, `SpecialModelRenderers` through the access widener), `registerMenuScreens()`, `registerBlockEntityRenderers()`, `registerBlockColors()`, `registerParticleProviders()`, `registerSpriteSources()` (`AtlasSourceRegistry`), `registerTooltipComponents()`, `registerPictureInPictureRenderers()` (`SpecialGuiElementRegistry`), `registerClientEffects()` (fills `ClientBlockEffects`) | N-E1 (B2 for the item model types) |
| 4 | `KeyMappings.register()`, `BlockInteractOverlayLayer.register()` (HUD element + client reload listener, TODO N-E1 position), `FramedRenderPipelines.register()` | N-E1 |
| 5 | `ClientTickEvents` END → `ClientTaskQueue.onClientTick`, START → `KeyMappings.onClientTick`; `ClientPlayConnectionEvents.DISCONNECT` → `ClientEventHandler.onClientDisconnect` | N-E1 |
| 6 | `ConfigScreenFactoryRegistry` (FCAP) → `ConfigurationScreen` | N-C2 |
| 7 | **Lane hooks, in this order:** `NetworkSetup.initClient()` (N-C2, works), `RenderingSetup.init()` (N-B1, stub), `ClientEffectsSetup.init()` (N-E2, stub) | see left |
| 8 | `onInitClientRegistries()` (`ModelWrappingManager.fireRegistration()`, `FramedBlockDebugRenderer.init()`, `DynamicItemTintProviders.init()` etc.). Runs directly at the end of the initializer, NeoForge fired it before the first resource reload (TODO N-E1 / N-B1: `fireRegistration()` must run before model loading) | N-E1 / N-B1 |

Note: N-B3 (bridge from the Fabric world render events to `ExtractBlockOutlineRenderStateEvent`, `ExtractLevelRenderStateEvent`, `RenderLevelStageEvent.*`) has no dedicated `XxxSetup.init()` hook. `RenderingSetup.init()` is documented as the shared entry point of the rendering lanes (B1, B2, B3), so B3 hangs its registration there (coordinate with B1, which owns the file) or the lead adds a hook to `FBClient`.

## Manual edits (non-mechanical changes outside platform/)

Source: `git diff` of the worktree against `1b21581c1` (251 tracked files, +1390/-2114). Everything not listed here is mechanical: import re-pointing, `DeferredHolder` data components read through `.value()`, `level.getModelData(pos)` → `ModelDataHelper.get(level, pos)`, `model.collectParts(...)`/`part.getRenderType(...)` → `ModelHelper.*`, `quad.bakedNormals()` & co → `BakedQuadHelper.*`, `ModLoader.postEvent`/`NeoForge.EVENT_BUS.post` → `ModEvents.post`, `stack.getCapability` → `ItemCapabilityHelper.getCapability`, `state.isFlammable(...)` & co → `BlockHooks.*`, `FMLEnvironment`/`ModList` → `Platform`, `ResourceLocation` tags/ids → `Identifier`/`TagKey.create`, mod id based string keys renamed to `framedblocks_fabric` (lang keys in `BlueprintData`, the map saved-data key `framedblocks_fabric:frames` in `MixinMapItemSavedData`, config file name).

### A. Intentionally dropped (map.md §0 item 6)

| File | Removed | Lane |
|---|---|---|
| `client/screen/FramingSawWithEncoderScreen.java`, `common/menu/FramingSawWithEncoderMenu.java`, `common/compat/jei/FramingSawGhostIngredientHandler.java`, `common/compat/jei/FramingSawWithEncoderGuiContainerHandler.java`, `common/net/payload/serverbound/ServerboundEncodeFramingSawPatternPayload.java` | deleted (AE2 pattern encoder) | intentionally dropped: AE2 encoder, map.md §0 item 6 |
| `common/menu/FramingSawMenu.java`, `client/screen/FramingSawScreen.java` | `AppliedEnergisticsCompat.isLoaded()` branch in the menu/screen factories, `@Override`s of the encoder subclass hooks | intentionally dropped: AE2 encoder |
| `common/net/NetworkHandler.java` | `playToServer(ServerboundEncodeFramingSawPatternPayload ...)` registration | intentionally dropped: AE2 encoder |
| `common/compat/jei/FramedJeiPlugin.java`, `common/compat/jei/FramingSawTransferHandler.java` | ghost ingredient handler and gui container handler registration for the encoder screen, `getGuiExtraAreas(FramingSawWithEncoderScreen)` | intentionally dropped: AE2 encoder |
| `common/compat/CompatHandler.java` | `AppliedEnergisticsCompat.init`, `AmendmentsCompat.init`, `BuildingGadgetsCompat.init`, `CreateCompat.commonSetup` (compat packages removed in N-0A) | intentionally dropped: Create/AE2/BuildingGadgets/Amendments, map.md §0 item 6 |
| `common/block/interactive/FramedFlowerPotBlock.java`, `client/model/geometry/interactive/FramedFlowerPotGeometry.java` | Amendments hanging pot: `HANGING` blockstate property registration/default, `getStateForPlacement`, `updateShape`, `canSurvive`, rope aux model. `PropertyHolder.HANGING` and `FramedFlowerPotGeometry` ids stay unused | intentionally dropped: Amendments |
| `client/FBClient.java` | `FallbackLoader` (`framedblocks:fallback` model loader) registration | intentionally dropped: fallback loader, map.md §0 item 6 |

### B. Behaviour disabled or stubbed WITH a `TODO N-` marker (details in "Stubbed call sites")

| File | What is disabled | Lane |
|---|---|---|
| `common/util/EventHandler.java` | RESTORED by N-C4b: brush right-click forces block use / suppresses item use again (`MixinServerPlayerGameMode`, `MixinMultiPlayerGameMode`); the `UseBlockCallback` registration was removed | N-C4b (done) |
| `client/model/FluidModel.java` | the bare-fluid model bake (uses `ModelManager#getModelBakery`, `ResolvedModel#getTopAdditionalProperties`, `SimpleModelWrapper` chunk layer) is replaced by returning the missing block model, i.e. fluid camos render as the missing model | N-B3 |
| `client/model/unbaked/FramedBlockModelDefinition.java`, `client/apiimpl/InternalClientApiImpl.java` | codec uses `BlockModelDefinition.CODEC`/`SingleVariant.Unbaked.CODEC` (names differ from NeoForge's exposed ones), `instantiateVanilla` and `createFramedBlockDefinition` throw `UnsupportedOperationException("TODO N-B1")` | N-B1 |
| `client/FBClient.java`, `client/render/special/GhostBlockRenderer.java`, `client/render/debug/FramedBlockDebugRenderer.java` | listeners for `ExtractBlockOutlineRenderStateEvent`/`ExtractLevelRenderStateEvent`/`RenderLevelStageEvent.*` are registered but nothing posts the events: no custom outlines, collapsible indicator, ghost preview, debug renderers | N-B3 |
| `client/render/block/FramedChestRenderer.java`, `client/render/block/FramedSignRenderer.java` | `getRenderBoundingBox` lost `@Override` (NeoForge hook, no Fabric counterpart), so the enlarged culling box is not used | N-E1 |
| `client/screen/overlay/BlockInteractOverlayLayer.java`, `BlockInteractOverlayWrapper.java` | HUD position (`HudElementRegistry.addLast` instead of `registerAboveAll`), `Gui#leftHeight/rightHeight` replaced by the constant 39 | N-E1 |
| `common/compat/additionalplacements/AdditionalPlacementsCompat.java`, `common/compat/diagonalblocks/DiagonalBlocksCompat.java`, `common/compat/jei/camo/JeiCamoApplicationDummyIngredient.java` | rewritten against the Fabric APIs, unverified against the real mods | N-K |
| `common/crafting/saw/FramingSawRecipeAdditive.java` | reads `Ingredient#values` through an access widener (present in the AW, validated), NeoForge's `isCustom()`/`getValues()` replaced | N-C1 |

### C. Behaviour removed or disabled WITHOUT any `TODO N-` marker (found in the diff)

These compile because the `@Override` was dropped or a call was swapped, but vanilla no longer calls them or the semantic changed. Each needs an owner to restore it.

| File | What is silently lost | Lane that must restore it |
|---|---|---|
| `FramedBlocks.java` | `CrashReportCallables.registerCrashCallable("FramedBlocks BlockEntity Warning", ...)` dropped. `getBlockEntityWarning()` was made public and `isInitialized()` added for it but nothing calls either (needs a `SystemReport`/`CrashReport` mixin) | N-C1 (init) with the mixin in N-C4b's config | (N-C4b check: `MixinSystemReport` exists and is registered, row is stale)
| `FramedBlocks.java` | `onCommonSetup` (state caches, blueprint item init, compat common setup, camo factories) now runs on `CommonLifecycleEvents.TAGS_LOADED`, not at game start: later, repeatable per world, runs on the first side that loads tags | N-C1 (verify timing, dedicated server run) |
| `api/block/IFramedBlock.java` | `IFramedBlock` now extends Fabric's `FabricBlock` instead of `IBlockExtension`; the hook methods lost `@Override` and are only reached through `BlockHooks`: `getSoundType` (new), `getFriction`, `isFlammable`, `getFlammability`, `getFireSpreadSpeed`, `isFireSource`, `ignitedByLava`, `canSustainPlant`, `canEntityDestroy`, `addRunningEffects`, `addLandingEffects`, `playStepSound`, `playFallSound` (reached through `BlockHooks` from the N-C4a mixins; `isLadder` and `makesOpenTrapdoorAboveClimbable` were added as defaults) | N-C4a (done) |
| `api/block/IFramedBlock.java` | `getLightEmission`, `hasDynamicLightEmission`, `onBlockStateChange` lost `@Override` (NeoForge light hooks); `AuxLightAccess.get()` returns null | N-C5 |
| `api/block/IFramedBlock.java` | `shouldDisplayFluidOverlay`, `hidesNeighborFace` lost `@Override` (rendering / face culling hooks) | N-B1 |
| `api/block/IFramedBlock.java` | `getMapColor` is a plain default method, reached from `MixinBlockStateBase#getMapColor` (RESTORED by N-C4b) | N-C4b (done) |
| `api/block/blockentity/FramedBlockEntity.java`, `common/blockentity/special/FramedSignBlockEntity.java`, `FramedHopperBlockEntity.java`, `FramedChiseledBookshelfBlockEntity.java` | RESTORED by N-C4b: `handleUpdateTag`/`onDataPacket` implement `platform/util/BlockEntitySyncExtension` and are dispatched by `MixinLevelChunkSync` (chunk data) and `MixinClientPacketListenerSync` (block entity data packets); `onLoad` is driven by `FreshBlockEntityQueue` (verified). The delegating BEs still call `super::loadWithComponents`, which equals NeoForge's default `super.handleUpdateTag`/`onDataPacket`. `onLoad` and `getModelData` stay plain methods; `requestModelDataUpdate()` no-op / `getRenderData()` belong to N-B1 | N-C4b (done), N-B1 (render data) |
| `common/item/FramedToolItem.java`, `common/item/FramedBlueprintItem.java` | RESTORED by N-C4b: `doesSneakBypassUse` is queried through `FramedToolItem.doItemsBypassSneak` from the two `useItemOn` mixins (`@Override` of the blueprint item is now a real override of the tool item) | N-C4b (done) |
| `api/block/item/FramedBlockItem.java`, `common/item/block/FramedSignItem.java`, `FramedHangingSignItem.java`, `FramedStandingAndWallBlockItem.java` | camo-dependent `getPlaceSound(state, level, pos, player)` lost `@Override`; the four per-item overrides were removed, `MixinBlockItem` diverts the vanilla `getPlaceSound(BlockState)` call to `IFramedBlockItem#getCamoPlaceSound` through `BlockHooks#getPlaceSound` | N-C4a (done) |
| `common/block/stairs/standard/FramedLadderBlock.java`, `common/block/cube/FramedTubeBlock.java`, `FramedCornerTubeBlock.java` | `isLadder` and `makesOpenTrapdoorAboveClimbable` lost `@Override`: restored with `@Override` of the new `IFramedBlock` defaults, reached from `LivingEntity#onClimbable`/`trapdoorUsableAsLadder` through `MixinLivingEntity` | N-C4a (done) |
| `common/block/rail/vanillaslope/*RailSlopeBlock.java`, `common/block/rail/fancy/FramedFancyPoweredRailBlock.java` | RESTORED by N-C4b: `isValidRailShape` is declared by `ISlopeBlock.IRailSlopeBlock` and called from `MixinRailState`; the dead `registerDefaultState()` overrides were deleted; the `isPoweredRail` constructor argument is stored and exposed through `IPoweredRailBlock` (rail kind), used by `MixinPoweredRailBlock` and the minecart mixins | N-C4b (done) |
| `common/data/camo/fluid/FluidCamoContent.java` | explosion resistance and light emission now taken from the fluid's legacy block, fluid overlay compares `Fluid#isSame`, name via `FluidType.getDescription` (NeoForge `FluidType` values such as per-type light level and explosion resistance are gone) | N-C3 |
| `api/camo/CamoResolvingLevelReader.java`, `api/util/SingleBlockFakeLevel.java` | `getShade(normalX, normalY, normalZ, shade)` overrides removed (NeoForge patched `BlockAndTintGetter`), camo shade brightness falls back to vanilla; `getModelData` → `getBlockEntityRenderData` | N-B1 |
| `api/util/serdes/DelegateValueInput.java` | `keySet()`, `readChild()`, `rawChildOrEmpty()` overrides removed (NeoForge `ValueInput` extensions, nothing in the tree needs them) | none needed |
| `client/render/special/GhostBlockRenderer.java`, `client/render/debug/impl/DoubleBlockPartDebugRenderer.java` | `renderBatched`/`tesselateBlock` are called with a single buffer instead of the per-chunk-layer buffer function (translucent and cutout parts mix) | N-B3 |
| `client/render/special/BlockOutlineRenderer.java` | extra `List.of()` constructor argument of `BlockOutlineRenderState` dropped (NeoForge patch) | N-B3 (check) |
| `common/block/interactive/FramedItemFrameBlock.java` | `getCloneItemStack(level, pos, state, includeData, player)` → vanilla 4-argument signature. Nothing is lost: the `player` argument was never read by any framed override (item frame, double slab/panel, pressure plates only forward it), vanilla 1.21.11 picks via `ServerGamePacketListenerImpl#handlePickItemFromBlock` → `BlockState#getCloneItemStack(LevelReader, BlockPos, boolean)` which reaches the overrides | N-C4b (verified, accepted) |
| `common/util/FramedCreativeTab.java` | `withTabsBefore(CreativeModeTabs.SPAWN_EGGS)` dropped (tab order in the creative screen) | N-C1 |
| `common/blockentity/special/FramedChestBlockEntity.java` | `invalidateCapabilities()` → no-op `ItemCapabilityHelper.invalidateCapabilities` | N-C3 |

### D. Replaced by a Fabric equivalent, unverified at runtime

| File | Replacement | Lane to verify |
|---|---|---|
| `FramedBlocks.java`, `common/data/FramedRegistries.java`, `common/data/dynreg/DynamicRegistrySetup.java`, `common/util/registration/*` | registration order is explicit (`registerAll()`), registries via `FabricRegistryBuilder`/`DynamicRegistries.registerSynced`, `BlockEntityType.OP_ONLY_CUSTOM_DATA` replaced through the access widener, `RecipeType` is an anonymous class, POI states through access widener | N-C1 |
| `common/config/{Client,Server,DevTools}Config.java`, `client/util/KeyMappings.java`, `FBClient.java` | FCAP v5 `ConfigRegistry`/`ModConfigEvents`/`ConfigScreenFactoryRegistry`, `KeyMapping.Category.register`, `KeyBindingHelper` | N-C2 / N-E1 |
| `common/crafting/saw/FramingSawRecipeCache.java`, `common/data/cullupdate/CullingUpdateTracker.java` | `RecipeSynchronization`, `SERVER_STARTING` + `END_DATA_PACK_RELOAD`, `ClientRecipeSynchronizedEvent`, `START_WORLD_TICK` instead of the NeoForge events | N-C2 |
| `common/block/special/FramingSawBlock.java`, `PoweredFramingSawBlock.java` | new `openSawMenu` hook, the powered saw uses `MenuHelper.openMenu` (extended screen handler with `BlockPos`) | N-C1 / N-C3 |
| `client/screen/pip/BlockPictureInPictureRenderer.java`, `client/screen/FramedSignScreen.java`, `common/compat/jade/FramedBlockElement.java`, `FBClient.java` | 1.21.11 `GuiGraphics` state access (`guiRenderState`, `scissorStack`), `SpecialGuiElementRegistry`, render parts one by one with their own layer | N-E1 |
| `common/compat/jei/JeiCompat.java`, `FramedJeiPlugin.java`, `common/compat/atlasviewer/AtlasViewerCompat.java` | `ClientRecipeSynchronizedEvent`, AtlasViewer's Fabric event | N-K |
| `api/util/Utils.java` | `Platform` flags, tag translation key and conventional dye tags (`c:dyes/*`) reimplemented without NeoForge `Tags`/`DyeColor#getColor` | N-C1 |
| `api/model/ExtendedBlockModelPart.java` | gained `getRenderType(BlockState)` (abstract) and `ambientOcclusion()`, read through `ModelHelper` | N-B1 |

## Verification record (N-0B)

| Check | Result |
|---|---|
| `node tools/port/rewrite-imports.mjs --check` | `checked 1576 files, 0 would change`, exit 0 |
| `node tools/port/rewrite-imports.mjs` (second run) | `processed 1576 files, 0 changed`; `git status --short \| wc -l` = 253 before and after, `git diff --stat \| tail -1` = ` 251 files changed, 1390 insertions(+), 2114 deletions(-)` before and after (md5 of full status and full diff also identical) |
| `./gradlew validateAccessWidener --rerun --offline` | `BUILD SUCCESSFUL` |
| `./gradlew compileJava --offline` | `BUILD SUCCESSFUL` |
| `git grep -n "net\.neoforged" -- src` | 7 hits: `net.neoforged.fml.config.ModConfig` (3x: `ClientConfig`, `ServerConfig`, `DevToolsConfig`), `net.neoforged.neoforge.common.ModConfigSpec` (3x, same classes), `net.neoforged.neoforge.client.gui.ConfigurationScreen` (`FBClient`). Nothing else |
| `FramedMixinConfigPlugin` | `common/util/FramedMixinConfigPlugin.java` (referenced by `framedblocks_fabric.mixins.json`) only uses `platform.Platform.isProduction()` → `FabricLoader.isDevelopmentEnvironment()`; no `FMLLoader`/NeoForge import; the dev-only mixin name uses the new package (`io.github.xfacthd.framedblocks.mixin.client.DevMixinLevelRenderer`, which is not listed in any mixin config, so the filter is currently moot) |
| `fabric.mod.json` entrypoints | `main` FramedBlocks, `client` FBClient, `jei_mod_plugin` FramedJeiPlugin, `jade` FramedJadePlugin, `additional-placements-generators` AdditionalPlacementsCompat: all five classes exist; the four mixin configs and the access widener named in the file exist; the five `loom:injected_interfaces` duck classes exist |


Measured before this file was created; with `docs/port/platform-api.md` untracked the status count is 254, the diff stat is unchanged. No Java or script file was modified by N-0B's verification pass (the codemod needed no fix).
