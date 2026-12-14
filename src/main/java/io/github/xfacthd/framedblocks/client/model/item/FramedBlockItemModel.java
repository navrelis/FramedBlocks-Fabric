package io.github.xfacthd.framedblocks.client.model.item;

import java.util.ArrayList;
import com.google.common.base.Suppliers;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import com.google.common.base.Preconditions;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.overlay.BlockOverlay;
import io.github.xfacthd.framedblocks.api.block.overlay.TintSource;
import io.github.xfacthd.framedblocks.api.camo.CamoContainer;
import io.github.xfacthd.framedblocks.api.camo.CamoContainerHelper;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.model.AbstractFramedBlockStateModel;
import io.github.xfacthd.framedblocks.api.model.item.AbstractFramedBlockItemModel;
import io.github.xfacthd.framedblocks.api.model.item.ItemModelInfo;
import io.github.xfacthd.framedblocks.api.model.item.block.BlockItemModelProvider;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.api.model.util.TintUtils;
import io.github.xfacthd.framedblocks.api.render.fakelevel.FreestandingBlockRenderFakeLevel;
import io.github.xfacthd.framedblocks.api.util.ConfigView;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.platform.model.BakedColors;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadHelper;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import io.github.xfacthd.framedblocks.platform.util.Lazy;
import it.unimi.dsi.fastutil.ints.Int2IntMap;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.fabricmc.fabric.api.client.renderer.v1.Renderer;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.Mesh;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.MutableMesh;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import it.unimi.dsi.fastutil.ints.IntLists;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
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
    private static final Identifier ERROR_MODEL_LOCATION = Utils.id("item/error");

    private final Map<Object, ModelEntry> itemModelCache = new Object2ObjectOpenHashMap<>();
    private final BlockState state;
    private final Supplier<BlockStateModel> modelSupplier;
    private final boolean nonStandardModelProvider;
    private final ItemTransforms itemTransforms;
    private final ItemModel errorModel;
    private final Supplier<Vector3fc[]> extents;
    private final List<BlockStateModelPart> partScratchList = new ObjectArrayList<>();

    private FramedBlockItemModel(
            BlockState state,
            Supplier<BlockStateModel> modelSupplier,
            boolean nonStandardModelProvider,
            ItemTransforms itemTransforms,
            ItemModel errorModel
    )
    {
        this.state = state;
        this.modelSupplier = Lazy.of(modelSupplier);
        this.nonStandardModelProvider = nonStandardModelProvider;
        this.itemTransforms = itemTransforms;
        this.errorModel = errorModel;
        this.extents = Suppliers.memoize(() ->
        {
            BlockStateModel model = this.modelSupplier.get();
            ItemModelInfo modelInfo = ItemModelInfo.DEFAULT;
            if (model instanceof AbstractFramedBlockStateModel blockModel)
            {
                modelInfo = Objects.requireNonNullElse(blockModel.getItemModelInfo(), ItemModelInfo.DEFAULT);
            }
            ModelEntry modelEntry = getOrCreateModelEntry(ItemStack.EMPTY, CamoList.EMPTY, null, modelInfo);
            return CuboidItemModelWrapper.computeExtents(modelEntry.quads);
        });
    }

    @Override
    public void update(
            ItemStackRenderState renderState,
            ItemStack stack,
            ItemModelResolver resolver,
            ItemDisplayContext ctx,
            @Nullable ClientLevel level,
            @Nullable ItemOwner owner,
            int seed
    )
    {
        BlockStateModel model = ModelHelper.unwrap(modelSupplier.get());
        ItemModelInfo itemModelInfo;
        if (!(model instanceof AbstractFramedBlockStateModel blockModel) || (itemModelInfo = blockModel.getItemModelInfo()) == null)
        {
            errorModel.update(renderState, stack, resolver, ctx, level, owner, seed);
            return;
        }

        boolean showCamo = ConfigView.Client.INSTANCE.shouldRenderItemModelsWithCamo();
        CamoList camos = showCamo ? stack.getOrDefault(Utils.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY) : CamoList.EMPTY;
        Holder<BlockOverlay> overlay = showCamo ? stack.get(Utils.DC_TYPE_BLOCK_OVERLAY.value()) : null;

        ModelEntry modelEntry;
        try
        {
            modelEntry = getOrCreateModelEntry(stack, camos, overlay, itemModelInfo);
        }
        catch (Throwable ignored)
        {
            errorModel.update(renderState, stack, resolver, ctx, level, owner, seed);
            return;
        }

        renderState.appendModelIdentityElement(this);
        if (!modelEntry.camos.isEmpty())
        {
            renderState.appendModelIdentityElement(modelEntry.camos);
        }
        if (modelEntry.overlay != null)
        {
            renderState.appendModelIdentityElement(modelEntry.overlay);
        }
        if (modelEntry.userData != null)
        {
            renderState.appendModelIdentityElement(modelEntry.userData);
        }
        if (modelEntry.animated)
        {
            renderState.setAnimated();
        }

        ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
        layer.setExtents(extents);
        // The quads are emitted into the FRAPI emitter of the layer which keeps their explicit colors and normals, the
        // vanilla quad list would drop them
        QuadEmitter emitter = layer.emitter();
        for (BakedQuad quad : modelEntry.quads)
        {
            // Culling does not apply to items
            ModelHelper.emitQuad(emitter, quad, null, TriState.DEFAULT);
        }
        if (stack.hasFoil())
        {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
        }
        modelEntry.properties.applyToLayer(layer, ctx);
        if (!modelEntry.tints.isEmpty())
        {
            layer.tintLayers().addAll(modelEntry.tints);
        }
    }

    private ModelEntry getOrCreateModelEntry(ItemStack stack, CamoList camos, @Nullable Holder<BlockOverlay> overlay, ItemModelInfo itemModelInfo)
    {
        Object userData = itemModelInfo.computeCacheKey(stack);
        Object cacheKey = userData != null || overlay != null ? new CompoundCacheKey(camos, overlay, userData) : camos;
        ModelEntry modelEntry = itemModelCache.get(cacheKey);
        if (modelEntry == null)
        {
            BlockStateModel model = modelSupplier.get();
            ModelData data = itemModelInfo.isDataRequired() || !camos.isEmpty() ? itemModelInfo.buildItemModelData(state, camos, overlay) : ModelData.EMPTY;
            BlockAndTintGetter level = new FreestandingBlockRenderFakeLevel.Simple(state, data);

            ArrayList<BakedQuad> allQuads = new ArrayList<>();
            boolean animated = false;

            RANDOM.setSeed(42);
            ModelHelper.collectParts(model, level, BlockPos.ZERO, state, RANDOM, partScratchList);
            for (BlockStateModelPart modelPart : partScratchList)
            {
                animated |= (modelPart.materialFlags() & BakedQuad.FLAG_ANIMATED) != 0;
                for (Direction face : DIRECTIONS)
                {
                    RANDOM.setSeed(42);
                    Utils.copyAll(modelPart.getQuads(face), allQuads);
                }
            }
            partScratchList.clear();

            int tintCount = camos.stream().mapToInt(CamoContainerHelper.Client::getTintCount).sum();
            IntArrayList tints = new IntArrayList(tintCount);
            if (tintCount > 0)
            {
                for (CamoContainer<?, ?> camo : camos)
                {
                    CamoContainerHelper.Client.collectTintValues(camo, stack, tints);
                }
            }
            TintSource overlayTintSource;
            if (overlay != null && (overlayTintSource = overlay.value().tintSource()) != null)
            {
                tints.add(TintUtils.getOverlayTintSource(overlayTintSource).color(overlayTintSource.defaultBlockState()));
            }
            itemModelInfo.appendTintValues(stack, tints);

            ModelRenderProperties renderProps = new ModelRenderProperties(true, model.particleMaterial(BlockAndTintGetter.EMPTY, BlockPos.ZERO, state), itemTransforms);
            modelEntry = new ModelEntry(allQuads, renderProps, camos, tints.isEmpty() ? IntLists.emptyList() : tints, overlay, userData, animated);
            itemModelCache.put(cacheKey, modelEntry);
        }
        return modelEntry;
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
        if (nonStandardModelProvider && ModelHelper.unwrap(modelSupplier.get()) instanceof AbstractFramedBlockStateModel framedModel)
        {
            framedModel.clearCache();
        }
    }

    private record CompoundCacheKey(CamoList camos, @Nullable Holder<BlockOverlay> overlay, @Nullable Object userData) { }

    private record ModelEntry(
            List<BakedQuad> quads,
            ModelRenderProperties properties,
            CamoList camos,
            IntList tints,
            @Nullable Holder<BlockOverlay> overlay,
            @Nullable Object userData,
            boolean animated
    ) { }

    public record Unbaked(Block block, BlockItemModelProvider modelProvider, Identifier baseModel) implements ItemModel.Unbaked
    {
        public static final Identifier ID = Utils.id("block");
        public static final MapCodec<FramedBlockItemModel.Unbaked> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                BuiltInRegistries.BLOCK.byNameCodec().fieldOf("block").validate(FramedBlockItemModel.Unbaked::validateBlock).forGetter(FramedBlockItemModel.Unbaked::block),
                BlockItemModelProviders.CODEC.optionalFieldOf("model_provider", BlockItemModelProvider.DEFAULT).forGetter(FramedBlockItemModel.Unbaked::modelProvider),
                Identifier.CODEC.fieldOf("base_model").forGetter(FramedBlockItemModel.Unbaked::baseModel)
        ).apply(inst, FramedBlockItemModel.Unbaked::new));
        private static final ModelBaker.SharedOperationKey<ItemModel> ERROR_MODEL_KEY = ModelUtils.makeSharedOpsKey(baker ->
        {
            ResolvedModel model = baker.getModel(ERROR_MODEL_LOCATION);
            TextureSlots textureslots = model.getTopTextureSlots();
            QuadCollection quads = model.bakeTopGeometry(textureslots, baker, BlockModelRotation.IDENTITY);
            ModelRenderProperties renderProps = ModelRenderProperties.fromResolvedModel(baker, model, model.getTopTextureSlots());
            return new CuboidItemModelWrapper(List.of(), quads, renderProps, new Matrix4f());
        });

        public Unbaked
        {
            Preconditions.checkArgument(block instanceof IFramedBlock, "Expected IFramedBlock, got %s", block);
        }

        @Override
        public FramedBlockItemModel bake(BakingContext context, Matrix4fc transformation)
        {
            BlockState state = Objects.requireNonNull(((IFramedBlock) block).getItemModelSource());
            Supplier<BlockStateModel> modelSupplier = modelProvider.create(state, context.blockModelBaker());
            boolean nonStandardModelProvider = modelProvider != BlockItemModelProvider.DEFAULT;
            ItemTransforms transforms = context.blockModelBaker().getModel(baseModel).getTopTransforms();
            ItemModel errorModel = context.blockModelBaker().compute(ERROR_MODEL_KEY);
            return new FramedBlockItemModel(state, modelSupplier, nonStandardModelProvider, transforms, errorModel);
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
