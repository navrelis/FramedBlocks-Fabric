package xfacthd.framedblocks.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.world.level.EmptyBlockGetter;
import xfacthd.framedblocks.api.camo.CamoContent;
import xfacthd.framedblocks.api.util.CamoList;
import xfacthd.framedblocks.client.render.block.FramedTankRenderer;
import xfacthd.framedblocks.common.FBContent;
import xfacthd.framedblocks.platform.transfer.FluidUnits;
import xfacthd.framedblocks.platform.transfer.SimpleFluidContent;

public final class TankItemRenderer implements SpecialModelRenderer<ItemStack>
{
    @Override
    public void render(ItemStack stack, ItemDisplayContext ctx, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay, boolean glint)
    {
        CamoContent<?> camo = stack.getOrDefault(FBContent.DC_TYPE_CAMO_LIST.value(), CamoList.EMPTY).getCamo(0).getContent();
        if (camo.isSolid(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) return;

        SimpleFluidContent content = stack.getOrDefault(FBContent.DC_TYPE_TANK_CONTENTS.value(), SimpleFluidContent.EMPTY);
        if (content.isEmpty()) return;

        FluidVariant variant = FluidUnits.toVariant(content.copy());
        TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(variant);
        if (sprites == null || sprites.length < 2) return;

        int tint = FluidVariantRendering.getColor(variant);
        RenderType renderType = ItemBlockRenderTypes.getRenderLayer(content.getFluid().defaultFluidState());

        FramedTankRenderer.renderContents(poseStack, buffer, renderType, light, content.getAmount(), sprites[0], sprites[1], tint);
    }
    @Override
    public ItemStack extractArgument(ItemStack stack)
    {
        return stack;
    }
}
