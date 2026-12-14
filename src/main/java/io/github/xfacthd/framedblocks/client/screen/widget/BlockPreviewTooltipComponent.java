package io.github.xfacthd.framedblocks.client.screen.widget;

import io.github.xfacthd.framedblocks.client.screen.pip.SpinningItemPictureInPictureRenderer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

public final class BlockPreviewTooltipComponent implements TooltipComponent, ClientTooltipComponent
{
    private static final int SIZE = 36;
    private static final float CENTER_OFF = SIZE / 2F;
    private static final float Z_OFF = 100;
    private static final float STACK_SCALE = 48;

    private final ItemStackRenderState renderState;

    public BlockPreviewTooltipComponent(TrackingItemStackRenderState renderState)
    {
        this.renderState = renderState;
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics)
    {
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/widget/BlockPreviewTooltipComponent.java
        graphics.guiRenderState.submitPicturesInPictureState(new SpinningItemPictureInPictureRenderer.RenderState(
                renderState,
                (int) (System.currentTimeMillis() / 20 % 360),
                x, y, x + SIZE, y + SIZE, STACK_SCALE, graphics.scissorStack.peek()
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        graphics.fill(x, y, x + SIZE, y + SIZE, -1);
        graphics.submitPictureInPictureRenderState(new BlockPreviewPictureInPictureRenderState(
                renderState,
                (int) (System.currentTimeMillis() / 20 % 360),
                x, y, x + SIZE, y + SIZE, STACK_SCALE, graphics.peekScissorStack()
=======
        graphics.pose().pushPose();

        graphics.pose().translate(x + CENTER_OFF, y + CENTER_OFF, Z_OFF);
        graphics.pose().scale(STACK_SCALE, STACK_SCALE, -STACK_SCALE);
        long rotY = (System.currentTimeMillis() / 20) % 360;
        graphics.pose().mulPose(new Matrix4f()
                .rotate(ROT_180_ZP)
                .rotate(ROT_22_5_XN)
                .rotate(Axis.YP.rotationDegrees(rotY))
        );

        graphics.flush();
        Lighting.setupForEntityInInventory();
        graphics.drawSpecial(buffer -> renderState.render(
                graphics.pose(),
                buffer,
                LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
        ));
        Lighting.setupFor3DItems();

        graphics.pose().popPose();
    }

    @Override
    public int getWidth(Font font)
    {
        return SIZE;
    }

    @Override
    public int getHeight(Font font)
    {
        return SIZE;
    }
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/widget/BlockPreviewTooltipComponent.java
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b



    public record Component(TrackingItemStackRenderState renderState) implements TooltipComponent { }

    public record BlockPreviewPictureInPictureRenderState(
            TrackingItemStackRenderState renderState,
            int rotY,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle bounds,
            @Nullable ScreenRectangle scissorArea
    ) implements PictureInPictureRenderState
    {
        public BlockPreviewPictureInPictureRenderState(
                TrackingItemStackRenderState renderState,
                int rotY,
                int x0,
                int y0,
                int x1,
                int y1,
                float scale,
                @Nullable ScreenRectangle scissorArea
        )
        {
            this(renderState, rotY, x0, y0, x1, y1, scale, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea), scissorArea);
        }
    }

    public static final class BlockPreviewPictureInPictureRenderer extends PictureInPictureRenderer<BlockPreviewPictureInPictureRenderState>
    {
        @Nullable
        private Object lastModelIdentity = null;
        private int lastRotY = 0;

        public BlockPreviewPictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource)
        {
            super(bufferSource);
        }

        @Override
        protected void renderToTexture(BlockPreviewPictureInPictureRenderState state, PoseStack poseStack)
        {
            TrackingItemStackRenderState renderState = state.renderState;

            poseStack.scale(1, -1, -1);
            poseStack.mulPose(new Matrix4f()
                    .rotate(ROT_22_5_XP)
                    .rotate(Axis.YP.rotationDegrees(state.rotY))
            );

            // FIXME: renders way too dark (using a block renderer doesn't fix it)
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
            renderState.render(poseStack, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            lastModelIdentity = renderState.getModelIdentity();
            lastRotY = state.rotY;
        }

        @Override
        protected float getTranslateY(int height, int guiScale)
        {
            return height / 2F;
        }

        @Override
        protected boolean textureIsReadyToBlit(BlockPreviewPictureInPictureRenderState state)
        {
            if (state.rotY != lastRotY) return false;

            TrackingItemStackRenderState renderState = state.renderState;
            return !renderState.isAnimated() && renderState.getModelIdentity().equals(lastModelIdentity);
        }

        @Override
        protected String getTextureLabel()
        {
            return "framedblocks saw preview";
        }

        @Override
        public Class<BlockPreviewPictureInPictureRenderState> getRenderStateClass()
        {
            return BlockPreviewPictureInPictureRenderState.class;
        }
    }
=======



    public record Component(ItemStackRenderState renderState) implements TooltipComponent { }
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/widget/BlockPreviewTooltipComponent.java

    public record BlockPreviewPictureInPictureRenderState(
            ItemStackRenderState renderState,
            int rotY,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle bounds,
            @Nullable ScreenRectangle scissorArea
    ) implements PictureInPictureRenderState
    {
        public BlockPreviewPictureInPictureRenderState(
                ItemStackRenderState renderState,
                int rotY,
                int x0,
                int y0,
                int x1,
                int y1,
                float scale,
                @Nullable ScreenRectangle scissorArea
        )
        {
            this(renderState, rotY, x0, y0, x1, y1, scale, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea), scissorArea);
        }
    }

    public static final class BlockPreviewPictureInPictureRenderer extends PictureInPictureRenderer<BlockPreviewPictureInPictureRenderState>
    {
        @Nullable
        private Object lastModelIdentity = null;
        private int lastRotY = 0;

        public BlockPreviewPictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource)
        {
            super(bufferSource);
        }

        @Override
        protected void renderToTexture(BlockPreviewPictureInPictureRenderState state, PoseStack poseStack)
        {
            ItemStackRenderState renderState = state.renderState;

            poseStack.scale(1, -1, -1);
            poseStack.mulPose(new Matrix4f()
                    .rotate(ROT_22_5_XP)
                    .rotate(Axis.YP.rotationDegrees(state.rotY))
            );

            // FIXME: renders way too dark (using a block renderer doesn't fix it)
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
            renderState.render(poseStack, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            lastModelIdentity = renderState.getModelIdentity();
            lastRotY = state.rotY;
        }

        @Override
        protected float getTranslateY(int height, int guiScale)
        {
            return height / 2F;
        }

        @Override
        protected boolean textureIsReadyToBlit(BlockPreviewPictureInPictureRenderState state)
        {
            if (state.rotY != lastRotY) return false;

            ItemStackRenderState renderState = state.renderState;
            return !renderState.isAnimated() && renderState.getModelIdentity().equals(lastModelIdentity);
        }

        @Override
        protected String getTextureLabel()
        {
            return "framedblocks saw preview";
        }

        @Override
        public Class<BlockPreviewPictureInPictureRenderState> getRenderStateClass()
        {
            return BlockPreviewPictureInPictureRenderState.class;
        }
    }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b

    public record BlockPreviewPictureInPictureRenderState(
            ItemStackRenderState renderState,
            int rotY,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle bounds,
            @Nullable ScreenRectangle scissorArea
    ) implements PictureInPictureRenderState
    {
        public BlockPreviewPictureInPictureRenderState(
                ItemStackRenderState renderState,
                int rotY,
                int x0,
                int y0,
                int x1,
                int y1,
                float scale,
                @Nullable ScreenRectangle scissorArea
        )
        {
            this(renderState, rotY, x0, y0, x1, y1, scale, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea), scissorArea);
        }
    }

    public static final class BlockPreviewPictureInPictureRenderer extends PictureInPictureRenderer<BlockPreviewPictureInPictureRenderState>
    {
        @Nullable
        private Object lastModelIdentity = null;
        private int lastRotY = 0;

        public BlockPreviewPictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource)
        {
            super(bufferSource);
        }

        @Override
        protected void renderToTexture(BlockPreviewPictureInPictureRenderState state, PoseStack poseStack)
        {
            ItemStackRenderState renderState = state.renderState;

            poseStack.mulPose(new Matrix4f()
                    .rotate(ROT_180_ZP)
                    .rotate(ROT_22_5_XN)
                    .rotate(Axis.YP.rotationDegrees(state.rotY))
            );

            // FIXME: renders way too dark (using a block renderer doesn't fix it)
            Minecraft.getInstance().gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
            renderState.render(poseStack, bufferSource, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);

            lastModelIdentity = renderState.getModelIdentity();
            lastRotY = state.rotY;
        }

        @Override
        protected float getTranslateY(int height, int guiScale)
        {
            return height / 2F;
        }

        @Override
        protected boolean textureIsReadyToBlit(BlockPreviewPictureInPictureRenderState state)
        {
            if (state.rotY != lastRotY) return false;

            ItemStackRenderState renderState = state.renderState;
            return !renderState.isAnimated() && renderState.getModelIdentity().equals(lastModelIdentity);
        }

        @Override
        protected String getTextureLabel()
        {
            return "framedblocks saw preview";
        }

        @Override
        public Class<BlockPreviewPictureInPictureRenderState> getRenderStateClass()
        {
            return BlockPreviewPictureInPictureRenderState.class;
        }
    }
=======
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
}
