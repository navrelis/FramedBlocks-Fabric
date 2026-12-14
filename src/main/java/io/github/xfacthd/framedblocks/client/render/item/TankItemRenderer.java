package io.github.xfacthd.framedblocks.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.util.Utils;
import io.github.xfacthd.framedblocks.client.render.block.FramedTankRenderer;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.platform.client.IClientFluidTypeExtensions;
import io.github.xfacthd.framedblocks.platform.transfer.SimpleFluidContent;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class TankItemRenderer implements SpecialModelRenderer<SimpleFluidContent>
{
    private static final TankItemRenderer INSTANCE = new TankItemRenderer();

    private TankItemRenderer() { }

    @Override
    public void render(@Nullable SimpleFluidContent content, ItemDisplayContext ctx, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, boolean hasGlint)
    {
        if (content == null || content.isEmpty()) return;

        IClientFluidTypeExtensions fluidExt = IClientFluidTypeExtensions.of(content.getFluid());
        ResourceLocation stillTex = fluidExt.getStillTexture();
        ResourceLocation flowTex = fluidExt.getFlowingTexture();
        int tint = fluidExt.getTintColor();
        RenderType renderType = ItemBlockRenderTypes.getRenderLayer(content.getFluid().defaultFluidState());

        FramedTankRenderer.renderContents(poseStack, buffer, renderType, light, content.getAmount(), stillTex, flowTex, tint);
    }

    @Override
    public SimpleFluidContent extractArgument(ItemStack stack)
    {
        return stack.getOrDefault(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.EMPTY);
    }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/render/item/TankItemRenderer.java
    @Override
    public void getExtents(Set<Vector3f> extents)
    {
        // NO-OP: this is always combined with another model which already provides correct extents
    }

||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
    @Override
    public void getExtents(Set<Vector3f> extents)
    {
        // NO-OP: this is always combined with another model which already provides correct extents
    }



=======


>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    public static final class Unbaked implements SpecialModelRenderer.Unbaked
    {
        public static final ResourceLocation ID = Utils.id("tank");
        public static final TankItemRenderer.Unbaked INSTANCE = new TankItemRenderer.Unbaked();
        public static final MapCodec<TankItemRenderer.Unbaked> CODEC = MapCodec.unit(INSTANCE);

        private Unbaked() { }

        @Override
        public SpecialModelRenderer<?> bake(EntityModelSet entityModels)
        {
            return TankItemRenderer.INSTANCE;
        }

        @Override
        public MapCodec<TankItemRenderer.Unbaked> type()
        {
            return CODEC;
        }
    }
}
