package xfacthd.framedblocks.client.render.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.world.item.ItemStack;
import xfacthd.framedblocks.client.model.FramedTankItemModel;
import xfacthd.framedblocks.client.render.block.FramedTankRenderer;
import xfacthd.framedblocks.common.capability.TankFluidHandler;
import xfacthd.framedblocks.mixin.client.render.InvokerItemRenderer;
import xfacthd.framedblocks.platform.model.ModelBridge;
import xfacthd.framedblocks.platform.transfer.FluidStack;
import xfacthd.framedblocks.platform.transfer.FluidUnits;

public final class TankItemRenderer implements BuiltinItemRendererRegistry.DynamicItemRenderer
{
    @Override
    public void render(ItemStack stack, ItemTransforms.TransformType ctx, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay)
    {
        Minecraft mc = Minecraft.getInstance();
        ItemRenderer renderer = mc.getItemRenderer();

        // Pop off the transformations applied by ItemRenderer before calling this
        poseStack.popPose();
        poseStack.pushPose();

        boolean validModel = true;
        BakedModel model = renderer.getModel(stack, null, null, 0);
        if (model instanceof FramedTankItemModel tankModel)
        {
            model = tankModel.getBaseModel();
        }
        else
        {
            model = mc.getModelManager().getMissingModel();
            validModel = false;
        }

        boolean leftHand = ctx == ItemTransforms.TransformType.FIRST_PERSON_LEFT_HAND || ctx == ItemTransforms.TransformType.THIRD_PERSON_LEFT_HAND;
        model = ModelBridge.applyTransform(model, ctx, poseStack, leftHand);
        poseStack.translate(-.5, -.5, -.5); // Replicate ItemRenderer's translation

        boolean glint = stack.hasFoil();
        for (BakedModel pass : ModelBridge.getRenderPasses(model, stack, true))
        {
            for (RenderType type : ModelBridge.getRenderTypes(pass, stack, true))
            {
                VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(buffer, type, true, glint);
                ((InvokerItemRenderer) renderer).framedblocks$renderModelLists(pass, stack, light, overlay, poseStack, consumer);
            }
        }

        if (!validModel) return;

        FluidStack content = TankFluidHandler.readFromItem(stack);
        if (content.isEmpty()) return;

        FluidVariant variant = FluidUnits.toVariant(content);
        TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(variant);
        if (sprites == null || sprites.length < 2) return;

        int tint = FluidVariantRendering.getColor(variant);
        RenderType renderType = ItemBlockRenderTypes.getRenderLayer(content.getFluid().defaultFluidState());
        FramedTankRenderer.renderContents(poseStack, buffer, renderType, light, content.getAmount(), sprites[0], sprites[1], tint);
    }
}
