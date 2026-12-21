package xfacthd.framedblocks.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import xfacthd.framedblocks.platform.model.RenderTypeHelper;
import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.common.blockentity.special.FramedTankBlockEntity;
import xfacthd.framedblocks.common.capability.TankFluidHandler;
import xfacthd.framedblocks.platform.transfer.FluidStack;
import xfacthd.framedblocks.platform.transfer.FluidUnits;

public class FramedTankRenderer implements BlockEntityRenderer<FramedTankBlockEntity>
{
    private static final float OFFSET = .01F;
    private static final float MIN_XZ = OFFSET;
    private static final float MAX_XZ = 1F - OFFSET;

    public FramedTankRenderer(@SuppressWarnings("unused") BlockEntityRendererProvider.Context ctx) { }

    @Override
    public void render(FramedTankBlockEntity be, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay)
    {
        FluidStack fluid = be.getContents();
        if (fluid.isEmpty() || be.getLevel() == null) return;

        FluidVariant variant = FluidUnits.toVariant(fluid);
        TextureAtlasSprite[] sprites = FluidVariantRendering.getSprites(variant);
        if (sprites == null || sprites.length < 2) return;

        FluidState fluidState = fluid.getFluid().defaultFluidState();
        int tint = FluidVariantRendering.getColor(variant, be.getLevel(), be.getBlockPos());
        RenderType renderType = ItemBlockRenderTypes.getRenderLayer(fluidState);

        renderContents(poseStack, buffer, renderType, light, fluid.getAmount(), sprites[0], sprites[1], tint);
    }

    public static void renderContents(
            PoseStack poseStack,
            MultiBufferSource buffer,
            RenderType renderType,
            int light,
            int fluidAmount,
            TextureAtlasSprite stillSprite,
            TextureAtlasSprite flowSprite,
            int tint
    )
    {
        float height = Mth.clamp(fluidAmount / (float) TankFluidHandler.CAPACITY, OFFSET, 1F - OFFSET);
        boolean sameTex = stillSprite == flowSprite;

        RenderType bufferType = RenderTypeHelper.getEntityRenderType(renderType, true);
        VertexConsumer consumer = buffer.getBuffer(bufferType);
        PoseStack.Pose pose = poseStack.last();
        int r = (tint >> 16) & 0xFF;
        int g = (tint >> 8) & 0xFF;
        int b = tint & 0xFF;

        TextureAtlasSprite sprite = flowSprite;
        float minU = sprite.getU(MIN_XZ);
        float maxU = sameTex ? sprite.getU(MAX_XZ) : sprite.getU(8F / 16F - OFFSET);
        float minV = sameTex ? sprite.getV(1F - height) : sprite.getV(8F / 16F * (1F - height));
        float maxV = sameTex ? sprite.getV(MAX_XZ) : sprite.getV(8F / 16F - OFFSET);

        // West
        consumer.vertex(pose.pose(), MIN_XZ, height, MIN_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), -1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), -1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), -1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, height, MAX_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), -1F, 0F, 0F).endVertex();

        // East
        consumer.vertex(pose.pose(), MAX_XZ, height, MAX_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 1F, 0F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, height, MIN_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 1F, 0F, 0F).endVertex();

        // North
        consumer.vertex(pose.pose(), MAX_XZ, height, MIN_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, -1F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, -1F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, -1F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, height, MIN_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, -1F).endVertex();

        // South
        consumer.vertex(pose.pose(), MIN_XZ, height, MAX_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, 1F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, 1F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, 1F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, height, MAX_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 0F, 1F).endVertex();

        if (!sameTex)
        {
            sprite = stillSprite;
        }
        minU = sprite.getU(MIN_XZ);
        maxU = sprite.getU(MAX_XZ);
        minV = sprite.getV(MIN_XZ);
        maxV = sprite.getV(MAX_XZ);

        // Up
        consumer.vertex(pose.pose(), MAX_XZ, height, MAX_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, height, MIN_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, height, MIN_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, height, MAX_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, 1F, 0F).endVertex();

        // Down
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(minU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, -1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MIN_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(minU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, -1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MIN_XZ).color(r, g, b, 255).uv(maxU, minV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, -1F, 0F).endVertex();
        consumer.vertex(pose.pose(), MAX_XZ, OFFSET, MAX_XZ).color(r, g, b, 255).uv(maxU, maxV).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(pose.normal(), 0F, -1F, 0F).endVertex();
    }

    @Override
    public boolean shouldRender(FramedTankBlockEntity be, Vec3 camera)
    {
        return !be.getBlockState().getValue(FramedProperties.SOLID) && BlockEntityRenderer.super.shouldRender(be, camera);
    }
}
