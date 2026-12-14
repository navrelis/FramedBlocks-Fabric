package io.github.xfacthd.framedblocks.client.model.item;

import com.google.common.base.Preconditions;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.overlay.BlockOverlay;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.model.AbstractFramedBlockModel;
import io.github.xfacthd.framedblocks.api.model.item.AbstractFramedBlockItemModel;
import io.github.xfacthd.framedblocks.api.model.item.ItemModelInfo;
import io.github.xfacthd.framedblocks.api.model.item.block.BlockItemModelProvider;
import io.github.xfacthd.framedblocks.api.model.item.tint.DynamicItemTintProvider;
import io.github.xfacthd.framedblocks.api.model.item.tint.FramedBlockItemTintProvider;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.api.model.util.QuadUtils;
import io.github.xfacthd.framedblocks.api.render.RenderUtils;
import io.github.xfacthd.framedblocks.api.util.ConfigView;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.model.BakedColors;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadHelper;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import io.github.xfacthd.framedblocks.platform.util.Lazy;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.renderer.item.BlockModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

public final class FramedBlockItemModel extends AbstractFramedBlockItemModel
{
    private static final RandomSource RANDOM = RandomSource.create();
    private static final Direction[] DIRECTIONS = Arrays.copyOf(Direction.values(), 7);
    private static final ResourceLocation ERROR_MODEL_LOCATION = Utils.id("item/error");

    private final Map<Object, ModelSet> itemModelCache = new Object2ObjectOpenHashMap<>();
    private final BlockState state;
    private final Supplier<BlockStateModel> modelSupplier;
    private final boolean nonStandardModelProvider;
    private final DynamicItemTintProvider tintProvider;
    private final ItemTransforms itemTransforms;
    private final ItemModel errorModel;

    private FramedBlockItemModel(
            BlockState state,
            Supplier<BlockStateModel> modelSupplier,
            boolean nonStandardModelProvider,
            DynamicItemTintProvider tintProvider,
            ItemTransforms itemTransforms,
            ItemModel errorModel
    )
    {
        this.state = state;
        this.modelSupplier = Lazy.of(modelSupplier);
        this.nonStandardModelProvider = nonStandardModelProvider;
        this.tintProvider = tintProvider;
        this.itemTransforms = itemTransforms;
        this.errorModel = errorModel;
    }

    @Override
    public void update(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemModelResolver resolver,
            ItemDisplayContext ctx,
            @Nullable ClientLevel level,
            @Nullable LivingEntity owner,
            int seed
    )
    {
        BlockStateModel model = ModelHelper.unwrap(modelSupplier.get());
        ItemModelInfo itemModelInfo;
        if (!(model instanceof AbstractFramedBlockModel blockModel) || (itemModelInfo = blockModel.getItemModelInfo()) == null)
        {
            errorModel.update(renderState, stack, resolver, ctx, level, owner, seed);
            return;
        }

        boolean showCamo = ConfigView.Client.INSTANCE.shouldRenderItemModelsWithCamo();
        CamoList camos = showCamo ? stack.getOrDefault(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY) : CamoList.EMPTY;
        Holder<BlockOverlay> overlay = showCamo ? stack.get(Utils.DC_TYPE_BLOCK_OVERLAY.value()) : null;

        ModelSet modelSet;
        try
        {
            modelSet = getOrCreateModelSet(stack, camos, overlay, itemModelInfo);
        }
        catch (Throwable ignored)
        {
            errorModel.update(renderState, stack, resolver, ctx, level, owner, seed);
            return;
        }
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java

        renderState.appendModelIdentityElement(this);
        if (!modelSet.camos.isEmpty())
        {
            renderState.appendModelIdentityElement(modelSet.camos);
        }
        if (modelSet.overlay != null)
        {
            renderState.appendModelIdentityElement(modelSet.overlay);
        }
        if (modelSet.userData != null)
        {
            renderState.appendModelIdentityElement(modelSet.userData);
        }
        if (modelSet.animated)
        {
            renderState.setAnimated();
        }

        // All parts go through a single layer: the quads are emitted into the FRAPI emitter of the layer (which keeps
        // the explicit colors and normals of the quads, the vanilla quad list would drop them), the render type of
        // each part is selected per quad through the render layer set on the quad. The extents are derived from the
        // emitted quads by FRAPI
        ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
        modelSet.mesh.outputTo(layer.emitter());
        layer.setRenderType(Sheets.cutoutBlockSheet());
        if (stack.hasFoil())
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b

        renderState.appendModelIdentityElement(this);
        if (!modelSet.camos.isEmpty())
        {
            renderState.appendModelIdentityElement(modelSet.camos);
        }
        if (modelSet.animated)
        {
            renderState.setAnimated();
        }
        for (ModelEntry layerModel : modelSet.models)
=======
        for (ModelEntry layerModel : modelSet.models)
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
        {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        }
        modelSet.properties.applyToLayer(layer, ctx);
    }

    private ModelSet getOrCreateModelSet(ItemStack stack, CamoList camos, @Nullable Holder<BlockOverlay> overlay, ItemModelInfo itemModelInfo)
    {
        Object userData = itemModelInfo.computeCacheKey(stack);
        Object cacheKey = userData != null || overlay != null ? new CompoundCacheKey(camos, overlay, userData) : camos;
        ModelSet modelSet = itemModelCache.get(cacheKey);
        if (modelSet == null)
        {
            BlockStateModel model = modelSupplier.get();
            ModelData data = itemModelInfo.isDataRequired() || !camos.isEmpty() ? itemModelInfo.buildItemModelData(state, camos, overlay) : ModelData.EMPTY;
            BlockAndTintGetter level = SingleBlockFakeLevel.withoutRealLevel(state, data);

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java
            MutableMesh mesh = Renderer.get().mutableMesh();
            QuadEmitter emitter = mesh.emitter();
            Int2IntMap tintValues = new Int2IntOpenHashMap();
            tintValues.defaultReturnValue(-1);
            boolean animated = false;
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
            List<ModelEntry> models = new ArrayList<>();
            IntSet tintIndices = new IntOpenHashSet();
            boolean animated = false;
=======
            List<ModelEntry> models = new ArrayList<>();
            IntSet tintIndices = new IntOpenHashSet();
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t

            RANDOM.setSeed(42);
            for (BlockModelPart modelPart : ModelHelper.collectParts(model, level, BlockPos.ZERO, state, RANDOM))
            {
                ChunkSectionLayer chunkLayer = ModelHelper.getRenderType(modelPart, state);
                TriState ao = ModelHelper.toFabricTriState(ModelHelper.ambientOcclusion(modelPart));
                for (Direction face : DIRECTIONS)
                {
                    RANDOM.setSeed(42);
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java
                    List<BakedQuad> quads = modelPart.getQuads(face);
                    for (int i = 0; i < quads.size(); i++)
                    {
                        BakedQuad quad = quads.get(i);
                        if (quad.tintIndex() != -1)
                        {
                            // Tints are baked into the vertex colors (clearing the tint index), this also covers the
                            // secondary (negative) tint indices of double blocks which FRAPI would not tint on items
                            quad = bakeTint(quad, tintProvider, stack, camos, tintValues);
                        }
                        if (quad.sprite().contents().getUniqueFrames().count() > 1)
                        {
                            animated = true;
                        }
                        // Culling does not apply to items
                        ModelHelper.emitQuad(emitter, quad, null, chunkLayer, ao);
                    }
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
                    Utils.copyAll(modelPart.getQuads(face), allQuads);
                }
                for (BakedQuad quad : allQuads)
                {
                    int tintIndex = quad.tintIndex();
                    if (tintIndex != -1)
                    {
                        tintIndices.add(tintIndex);
                    }
                    if (quad.sprite().isAnimated())
                    {
                        animated = true;
                    }
=======
                    Utils.copyAll(modelPart.getQuads(face), allQuads);
                }
                for (BakedQuad quad : allQuads)
                {
                    int tintIndex = quad.tintIndex();
                    if (tintIndex != -1)
                    {
                        tintIndices.add(tintIndex);
                    }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
                }
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
                ChunkSectionLayer chunkLayer = modelPart.getRenderType(state);
                models.add(new ModelEntry(allQuads, RenderTypeHelper.getEntityRenderType(chunkLayer)));
=======
                RenderType renderType = modelPart.getRenderType(state);
                models.add(new ModelEntry(allQuads, RenderTypeHelper.getEntityRenderType(renderType)));
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
            }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java
            ModelRenderProperties renderProps = new ModelRenderProperties(true, ModelHelper.particleIcon(model, EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, state), itemTransforms);
            modelSet = new ModelSet(mesh.immutableCopy(), renderProps, camos, overlay, userData, animated);
            itemModelCache.put(cacheKey, modelSet);
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
            ModelRenderProperties renderProps = new ModelRenderProperties(true, model.particleIcon(EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, state), itemTransforms);
            modelSet = new ModelSet(models, collectTintValues(tintIndices, tintProvider, stack, camos), renderProps, camos, animated);
            itemModelCache.put(camos, modelSet);
=======
            ModelRenderProperties renderProps = new ModelRenderProperties(true, model.particleIcon(EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, state), itemTransforms);
            modelSet = new ModelSet(models, collectTintValues(tintIndices, tintProvider, stack, camos), renderProps);
            itemModelCache.put(camos, modelSet);
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
        }
        return modelSet;
    }

    private static BakedQuad bakeTint(BakedQuad quad, DynamicItemTintProvider tintProvider, ItemStack stack, CamoList camos, Int2IntMap tintValues)
    {
        int index = quad.tintIndex();
        if (!tintValues.containsKey(index))
        {
            tintValues.put(index, tintProvider.getColor(stack, camos, index));
        }
        int tint = tintValues.get(index);
        // The tint index is always cleared: the layers of this model carry no tint array, so a left-over index must never reach the renderer
        return QuadUtils.setBakedColors(quad, tint == -1 ? BakedQuadHelper.colors(quad) : BakedColors.of(tint), true);
    }

    public ItemTransforms getItemTransforms()
    {
        return itemTransforms;
    }

    @Override
    public void clearCache()
    {
        itemModelCache.clear();
        // Assume that models provided by non-standard providers are "freestanding" and therefore don't get caught by
        // the clearCache() call on all AbstractFramedBlockModels in the block model "registry"
        if (nonStandardModelProvider && ModelHelper.unwrap(modelSupplier.get()) instanceof AbstractFramedBlockModel framedModel)
        {
            framedModel.clearCache();
        }
    }

    private record CompoundCacheKey(CamoList camos, @Nullable Holder<BlockOverlay> overlay, @Nullable Object userData) { }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/model/item/FramedBlockItemModel.java
    private record ModelSet(
            Mesh mesh,
            ModelRenderProperties properties,
            CamoList camos,
            @Nullable Holder<BlockOverlay> overlay,
            @Nullable Object userData,
            boolean animated
    ) { }
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b

    private record ModelSet(List<ModelEntry> models, @Nullable Int2IntMap tintValues, ModelRenderProperties properties, CamoList camos, boolean animated) { }

    private record ModelEntry(List<BakedQuad> quads, RenderType renderType) { }


=======

    private record ModelSet(List<ModelEntry> models, @Nullable Int2IntMap tintValues, ModelRenderProperties properties) { }

    private record ModelEntry(List<BakedQuad> quads, RenderType renderType) { }


>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t

    public record Unbaked(Block block, BlockItemModelProvider modelProvider, DynamicItemTintProvider tintProvider, ResourceLocation baseModel) implements ItemModel.Unbaked
    {
        public static final ResourceLocation ID = Utils.id("block");
        public static final MapCodec<FramedBlockItemModel.Unbaked> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").validate(FramedBlockItemModel.Unbaked::validateBlock).forGetter(FramedBlockItemModel.Unbaked::block),
                BlockItemModelProviders.CODEC.optionalFieldOf("model_provider", BlockItemModelProvider.DEFAULT).forGetter(FramedBlockItemModel.Unbaked::modelProvider),
                DynamicItemTintProviders.CODEC.optionalFieldOf("tint_provider", FramedBlockItemTintProvider.INSTANCE_SINGLE).forGetter(FramedBlockItemModel.Unbaked::tintProvider),
                ResourceLocation.CODEC.fieldOf("base_model").forGetter(FramedBlockItemModel.Unbaked::baseModel)
        ).apply(inst, FramedBlockItemModel.Unbaked::new));
        private static final ModelBaker.SharedOperationKey<ItemModel> ERROR_MODEL_KEY = ModelUtils.makeSharedOpsKey(baker ->
        {
            ResolvedModel model = baker.getModel(ERROR_MODEL_LOCATION);
            TextureSlots textureslots = model.getTopTextureSlots();
            List<BakedQuad> quads = model.bakeTopGeometry(textureslots, baker, BlockModelRotation.X0_Y0).getAll();
            ModelRenderProperties renderProps = ModelRenderProperties.fromResolvedModel(baker, model, model.getTopTextureSlots());
            return new BlockModelWrapper(List.of(), quads, renderProps);
        });

        public Unbaked
        {
            Preconditions.checkArgument(block instanceof IFramedBlock, "Expected IFramedBlock, got %s", block);
        }

        @Override
        public FramedBlockItemModel bake(BakingContext context)
        {
            BlockState state = Objects.requireNonNull(((IFramedBlock) block).getItemModelSource());
            Supplier<BlockStateModel> modelSupplier = modelProvider.create(state, context.blockModelBaker());
            boolean nonStandardModelProvider = modelProvider != BlockItemModelProvider.DEFAULT;
            ItemTransforms transforms = context.blockModelBaker().getModel(baseModel).getTopTransforms();
            ItemModel errorModel = context.blockModelBaker().compute(ERROR_MODEL_KEY);
            return new FramedBlockItemModel(state, modelSupplier, nonStandardModelProvider, tintProvider, transforms, errorModel);
        }

        @Override
        public void resolveDependencies(Resolver resolver)
        {
            resolver.markDependency(baseModel);
            resolver.markDependency(ERROR_MODEL_LOCATION);
        }

        @Override
        public MapCodec<? extends ItemModel.Unbaked> type()
        {
            return CODEC;
        }

        private static DataResult<Block> validateBlock(Block block)
        {
            if (block instanceof IFramedBlock)
            {
                return DataResult.success(block);
            }
            return DataResult.error(() -> "Expected IFramedBlock, got " + block);
        }
    }
}
