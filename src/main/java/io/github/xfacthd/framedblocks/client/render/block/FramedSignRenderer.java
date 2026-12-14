package io.github.xfacthd.framedblocks.client.render.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.xfacthd.framedblocks.api.render.Quaternions;
import net.minecraft.world.level.block.SignBlock;
import io.github.xfacthd.framedblocks.common.block.sign.FramedStandingSignBlock;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedSignBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.AbstractSignRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.block.entity.SignText;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class FramedSignRenderer implements BlockEntityRenderer<FramedSignBlockEntity>
{
    private static final float RENDER_SCALE = 0.6666667F;
    private static final Vector3f TEXT_OFFSET = new Vector3f(0F, 5.6F/16F, 1.024F/16F);
    private static final Vector3f WALL_TEXT_OFFSET = new Vector3f(0F, 5.35F/16F, 1.024F/16F);

    private final Font font;

    public FramedSignRenderer(BlockEntityRendererProvider.Context ctx)
    {
        font = ctx.getFont();
    }

    @Override
    public void render(
            FramedSignBlockEntity sign,
            float partialTicks,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            int overlay,
            Vec3 cameraPos
    )
    {
        BlockState state = sign.getBlockState();
        if (!(state.getBlock() instanceof SignBlock signBlock))
        {
            return;
        }

        BlockPos pos = sign.getBlockPos();
        int lineHeight = sign.getTextLineHeight();
        int lineWidth = sign.getMaxTextLineWidth();

        poseStack.pushPose();
        applyTransforms(poseStack, -signBlock.getYRotationDegrees(state), state);
        renderText(pos, signBlock, sign.getText(true), poseStack, buffer, light, lineHeight, lineWidth, true);
        renderText(pos, signBlock, sign.getText(false), poseStack, buffer, light, lineHeight, lineWidth, false);
        poseStack.popPose();
    }

    public AABB getRenderBoundingBox(FramedSignBlockEntity blockEntity)
    {
        if (blockEntity.getBlockState().getBlock() instanceof FramedStandingSignBlock)
        {
            BlockPos pos = blockEntity.getBlockPos();
            return new AABB(pos.getX(), pos.getY() + .625, pos.getZ(), pos.getX() + 1.0, pos.getY() + 1.125, pos.getZ() + 1.0);
        }
        return new AABB(blockEntity.getBlockPos());
    }

    protected void applyTransforms(PoseStack poseStack, float yRot, BlockState state)
    {
        poseStack.translate(.5F, .75F * RENDER_SCALE, .5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        if (!(state.getBlock() instanceof FramedStandingSignBlock))
        {
            poseStack.translate(0F, -5F/16F, -7F/16F);
        }
    }

    private void applyTextTransforms(PoseStack poseStack, SignBlock signBlock, boolean front)
    {
        if (!front)
        {
            poseStack.mulPose(Quaternions.YP_180);
        }

        Vector3f offset = getTextOffset(signBlock);
        poseStack.translate(offset.x, offset.y, offset.z);
        float scale = 0.015625F * getSignTextRenderScale();
        poseStack.scale(scale, -scale, scale);
    }

    protected float getSignTextRenderScale()
    {
        return RENDER_SCALE;
    }

    protected Vector3f getTextOffset(SignBlock signBlock)
    {
        boolean standing = signBlock instanceof FramedStandingSignBlock;
        return standing ? TEXT_OFFSET : WALL_TEXT_OFFSET;
    }

    private void renderText(
            BlockPos pos,
            SignBlock signBlock,
            SignText text,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int light,
            int lineHeight,
            int lineWidth,
            boolean front
    )
    {
        poseStack.pushPose();
        applyTextTransforms(poseStack, signBlock, front);

        int darkColor = AbstractSignRenderer.getDarkColor(text);
        int textColor;
        boolean outline;
        int textLight;
        if (text.hasGlowingText())
        {
            textColor = text.getColor().getTextColor();
            outline = AbstractSignRenderer.isOutlineVisible(pos, textColor);
            textLight = LightTexture.FULL_BRIGHT;
        }
        else
        {
            textColor = darkColor;
            outline = false;
            textLight = light;
        }

        boolean filter = Minecraft.getInstance().isTextFilteringEnabled();
        FormattedCharSequence[] lines = text.getRenderMessages(filter, line ->
        {
            List<FormattedCharSequence> parts = font.split(line, lineWidth);
            return parts.isEmpty() ? FormattedCharSequence.EMPTY : parts.getFirst();
        });

        int centerY = 4 * lineHeight / 2;
        Matrix4f pose = poseStack.last().pose();
        for (int idx = 0; idx < 4; ++idx)
        {
            FormattedCharSequence line = lines[idx];
            float textX = (float) -font.width(line) / 2;
            float textY = idx * lineHeight - centerY;
            if (outline)
            {
                font.drawInBatch8xOutline(line, textX, textY, textColor, darkColor, pose, buffer, textLight);
            }
            else
            {
                font.drawInBatch(line, textX, textY, textColor, false, pose, buffer, Font.DisplayMode.POLYGON_OFFSET, 0, textLight);
            }
        }

        poseStack.popPose();
    }
}
