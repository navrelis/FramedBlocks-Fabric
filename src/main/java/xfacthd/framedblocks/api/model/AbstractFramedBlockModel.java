package xfacthd.framedblocks.api.model;

import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import java.util.function.Predicate;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.api.block.IFramedBlock;
import xfacthd.framedblocks.api.model.wrapping.itemmodel.ItemModelInfo;
import xfacthd.framedblocks.api.util.*;
import xfacthd.framedblocks.platform.model.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public abstract class AbstractFramedBlockModel extends BakedModelWrapper<BakedModel>
{
    protected final BlockState state;
    private final ItemModelInfo itemModelInfo;
    private final Map<CamoList, List<BakedModel>> itemModelCache;

    protected AbstractFramedBlockModel(BakedModel baseModel, BlockState state, ItemModelInfo itemModelInfo)
    {
        super(baseModel);
        this.state = state;
        boolean isItemModel = state.getBlock() instanceof IFramedBlock block && block.getItemModelSource() == state;
        this.itemModelInfo = isItemModel ? itemModelInfo : null;
        this.itemModelCache = isItemModel ? new ConcurrentHashMap<>() : null;
    }

    @Override
    public final boolean isVanillaAdapter()
    {
        return false;
    }

    @Override
    public void emitBlockQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockState state, BlockPos pos, Supplier<RandomSource> randSupplier, Predicate<Direction> cullTest)
    {
        ModelData data = getModelData(level, pos, state, ModelDataHelper.get(level, pos));
        ModelBridge.emitBlockQuads(this, state, data, randSupplier, emitter, cullTest);
    }

    @Override
    public void emitItemQuads(QuadEmitter emitter, Supplier<RandomSource> randSupplier)
    {
        ModelBridge.emitVanillaQuads(this, null, BlendMode.CUTOUT, randSupplier, emitter);
    }

    @Override
    public void applyAdditionalTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand)
    {
        if (itemModelInfo != null)
        {
            itemModelInfo.applyItemTransform(poseStack, ctx, leftHand);
        }
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext ctx, PoseStack poseStack, boolean leftHand)
    {
        super.applyTransform(ctx, poseStack, leftHand);
        applyAdditionalTransform(ctx, poseStack, leftHand);
        return this;
    }

    /**
     * {@return the item transform and camo data handler of this model, or null if it is not the item model source}
     */
    @Nullable
    public ItemModelInfo getItemModelInfo()
    {
        return itemModelInfo;
    }

    /**
     * {@return one model per render type showing the given camos, only usable if this model is the item model source}
     */
    public List<BakedModel> getItemRenderPasses(CamoList camos)
    {
        List<BakedModel> models = itemModelCache.get(camos);
        if (models == null)
        {
            ModelData data = itemModelInfo.buildItemModelData(state, camos);
            models = new ArrayList<>();
            for (RenderType renderType : getRenderTypes(state, RandomSource.create(), data))
            {
                models.add(new DataAwareItemModel(this, data, renderType));
            }
            itemModelCache.put(camos, models);
        }
        return models;
    }

    public void clearCache()
    {
        if (itemModelCache != null)
        {
            itemModelCache.clear();
        }
    }
}
