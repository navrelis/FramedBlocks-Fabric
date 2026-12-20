package io.github.xfacthd.framedblocks.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.camo.CamoContainer;
import io.github.xfacthd.framedblocks.api.camo.CamoList;
import io.github.xfacthd.framedblocks.api.model.data.AbstractFramedBlockData;
import io.github.xfacthd.framedblocks.api.model.data.FramedBlockData;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.render.block.FramedBannerRenderer;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import java.util.function.Consumer;

/**
 * Renders the Framed Banner item like the vanilla banner item: the standing banner without rotation and without swing,
 * with the camo stored on the item applied to the flag
 */
public final class BannerItemRenderer implements SpecialModelRenderer<CamoContainer<?, ?>>
{
    private final FramedBannerRenderer.Models models;

    private BannerItemRenderer(FramedBannerRenderer.Models models)
    {
        this.models = models;
    }

    @Override
    public void submit(
            @Nullable CamoContainer<?, ?> camo,
            ItemDisplayContext ctx,
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int light,
            int overlay,
            boolean hasGlint,
            int outlineColor
    )
    {
        if (camo == null) return;

        BlockState state = FBContent.BLOCK_FRAMED_BANNER.value().defaultBlockState();
        ModelData data = ModelData.builder()
                .with(AbstractFramedBlockData.PROPERTY, new FramedBlockData(state, camo, false, null))
                .build();
        SingleBlockFakeLevel level = SingleBlockFakeLevel.withoutRealLevel(state, data);
        FramedBannerRenderer.submitBanner(
                models, level, state, BlockPos.ZERO, 0F, poseStack, submitNodeCollector, light, overlay, outlineColor
        );
    }

    @Override
    public CamoContainer<?, ?> extractArgument(ItemStack stack)
    {
        return stack.getOrDefault(FBContent.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY).getCamo(0);
    }

    @Override
    public void getExtents(Consumer<Vector3fc> extents)
    {
        // Bounds of the standing banner
        extents.accept(new Vector3f(0.08F, 0F, 0.4F));
        extents.accept(new Vector3f(0.92F, 1.84F, 0.6F));
    }

    public static final class Unbaked implements SpecialModelRenderer.Unbaked
    {
        public static final Identifier ID = Utils.id("banner");
        public static final BannerItemRenderer.Unbaked INSTANCE = new BannerItemRenderer.Unbaked();
        public static final MapCodec<BannerItemRenderer.Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() { }

        @Override
        public SpecialModelRenderer<?> bake(BakingContext ctx)
        {
            EntityModelSet modelSet = ctx.entityModelSet();
            return new BannerItemRenderer(FramedBannerRenderer.Models.bake(modelSet, ctx.materials()));
        }

        @Override
        public MapCodec<BannerItemRenderer.Unbaked> type()
        {
            return CODEC;
        }
    }
}
