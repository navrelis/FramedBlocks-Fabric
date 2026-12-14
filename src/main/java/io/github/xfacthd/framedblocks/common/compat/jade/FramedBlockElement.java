package io.github.xfacthd.framedblocks.common.compat.jade;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import io.github.xfacthd.framedblocks.api.block.blockentity.IFramedBlockEntity;
import io.github.xfacthd.framedblocks.api.util.SingleBlockFakeLevel;
import io.github.xfacthd.framedblocks.client.screen.pip.BlockPictureInPictureRenderer;
import io.github.xfacthd.framedblocks.common.config.ClientConfig;
import io.github.xfacthd.framedblocks.platform.model.ModelData;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import snownee.jade.api.ui.Element;

import java.util.Objects;

final class FramedBlockElement extends Element
{
    private static final int SIZE = 18;
    private final BlockState state;
    private final SingleBlockFakeLevel fakeLevel;
    private final float scale;

    FramedBlockElement(BlockState state, IFramedBlockEntity blockEntity)
    {
        this.width = SIZE;
        this.height = SIZE;
        IFramedBlock block = (IFramedBlock) state.getBlock();
        this.state = block.getJadeRenderState(state);
        boolean renderCamo = ClientConfig.VIEW.shouldRenderCamoInJade();
        ModelData modelData = renderCamo ? blockEntity.getModelData(false, this.state) : ModelData.EMPTY;
        this.fakeLevel = SingleBlockFakeLevel.atPos(Objects.requireNonNull(blockEntity.getLevel()), blockEntity.getBlockPos(), state, modelData);
        this.scale = block.getJadeRenderScale(this.state);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        return SIZE_VEC;
    }

    @Override
    public void render(GuiGraphics graphics, float x, float y, float maxX, float maxY)
    {
        if (!state.isAir())
        {
            PoseStack poseStack = graphics.pose();
            poseStack.pushPose();

            poseStack.translate(x + (SIZE / 2F), y + (SIZE / 2F), Z_OFFSET);
            poseStack.scale(RENDER_SIZE * scale, -RENDER_SIZE * scale, RENDER_SIZE * scale);
            DEFAULT_TRANSFORM.apply(false, poseStack.last());
            poseStack.translate(-.5F, -.5F, -.5F);

            long seed = state.getSeed(BlockPos.ZERO);
            RANDOM.setSeed(seed);
            MultiBufferSource.BufferSource buffer = Minecraft.getInstance().renderBuffers().bufferSource();
            List<BlockModelPart> modelParts = model.collectParts(fakeLevel, BlockPos.ZERO, state, RANDOM);
            Minecraft.getInstance().getBlockRenderer().getModelRenderer().tesselateBlock(
                    fakeLevel,
                    modelParts,
                    state,
                    BlockPos.ZERO,
                    poseStack,
                    renderType -> buffer.getBuffer(RenderTypeHelper.getEntityRenderType(renderType)),
                    false,
                    OverlayTexture.NO_OVERLAY
            );

            RenderSystem.setupGuiFlatDiffuseLighting(DIFFUSE_LIGHT_0, DIFFUSE_LIGHT_1);
            buffer.endBatch();
            Lighting.setupFor3DItems();

            poseStack.popPose();
        }
    }

    @Override
    @Nullable
    public Component getNarration()
    {
        return state.isAir() ? null : state.getBlock().getName();
    }
}
