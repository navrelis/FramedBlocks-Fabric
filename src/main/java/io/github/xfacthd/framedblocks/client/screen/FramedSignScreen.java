package io.github.xfacthd.framedblocks.client.screen;

import io.github.xfacthd.framedblocks.client.screen.pip.SignBlockPictureInPictureRenderer;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedSignBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.client.gui.screens.inventory.HangingSignEditScreen;
import net.minecraft.client.gui.screens.inventory.SignEditScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.SignBlock;
import org.joml.Vector3f;
import net.minecraft.util.ARGB;
import org.joml.Matrix4f;

public final class FramedSignScreen extends AbstractSignEditScreen
{
    private static final Component TITLE_NORMAL = Component.translatable("sign.edit");
    private static final Component TITLE_HANGING = Component.translatable("hanging_sign.edit");
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
    private static final SignConfig CFG_STANDING = new SignConfig(65, 105, 95F, 89, 10);
    private static final SignConfig CFG_WALL = new SignConfig(60, 110, 95F, 120, 10);
    private static final SignConfig CFG_HANGING = new SignConfig(75, 75, 75F, 127, 9);
    private static final RandomSource RANDOM = RandomSource.create();

    private final AbstractFramedSignBlock signBlock;
    private final FramedSignBlockEntity sign;
    private final boolean front;
    private final SignConfig signConfig;
    private SignText text;
    private final String[] lines;
    private int blinkCounter = 0;
    private int currLine = 0;
    @UnknownNullability
    private TextFieldHelper inputUtil;

    public FramedSignScreen(FramedSignBlockEntity sign, boolean front)
    {
        super(getTitle(sign));
        this.signBlock = (AbstractFramedSignBlock) sign.getBlockState().getBlock();
        this.sign = sign;
        this.front = front;
        this.text = sign.getText(front);
        boolean filtered = Minecraft.getInstance().isTextFilteringEnabled();
        this.lines = IntStream.range(0, 4)
                .mapToObj(idx -> text.getMessage(idx, filtered))
                .map(Component::getString)
                .toArray(String[]::new);
        this.signConfig = switch ((BlockType) sign.getBlockType())
        {
            case FRAMED_SIGN -> CFG_STANDING;
            case FRAMED_WALL_SIGN -> CFG_WALL;
            case FRAMED_HANGING_SIGN, FRAMED_WALL_HANGING_SIGN -> CFG_HANGING;
            default -> throw new IllegalArgumentException("Invalid block type: " + sign.getBlockType());
        };
    }

    private static Component getTitle(FramedSignBlockEntity be)
    {
        boolean hanging = be.getBlockState().getBlock() instanceof AbstractFramedHangingSignBlock;
        return hanging ? TITLE_HANGING : TITLE_NORMAL;
    }

    @Override
    protected void init()
    {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> Minecraft.getInstance().setScreen(null))
                .pos(width / 2 - 100, height / 4 + 144)
                .size(200, 20)
                .build()
        );

        //noinspection ConstantConditions
        inputUtil = new TextFieldHelper(
                () -> lines[currLine],
                this::setLine,
                TextFieldHelper.createClipboardGetter(minecraft), TextFieldHelper.createClipboardSetter(minecraft),
                (line) -> minecraft.font.width(line) <= signBlock.getMaxTextLineWidth()
        );
    }

    private void setLine(String line)
    {
        lines[currLine] = line;
        text = text.setMessage(currLine, Component.literal(line));
        sign.setText(text, front);
    }

    @Override
    public void removed()
    {
        PacketDistributor.sendToServer(new ServerboundSignUpdatePayload(sign.getBlockPos(), front, Arrays.copyOf(lines, lines.length)));
    }

    @Override
    public void tick()
    {
        blinkCounter++;

        if (minecraft != null && minecraft.player != null && (sign.isRemoved() || sign.isTooFarAwayToEdit(minecraft.player)))
        {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
=======
    private static final SignConfig CFG_STANDING = new SignConfig(90F, 56F, 95F, -1F, 1F, 10);
    private static final SignConfig CFG_WALL = new SignConfig(90F, 56F, 95F, 30F, 1F, 10);
    private static final SignConfig CFG_HANGING = new SignConfig(100F, 30F, 75F, 27F, 1F, 9);

    private final AbstractFramedSignBlock signBlock;
    private final FramedSignBlockEntity sign;
    private final boolean front;
    private final SignConfig signConfig;
    private SignText text;
    private final String[] lines;
    private int blinkCounter = 0;
    private int currLine = 0;
    @UnknownNullability
    private TextFieldHelper inputUtil;

    public FramedSignScreen(FramedSignBlockEntity sign, boolean front)
    {
        super(getTitle(sign));
        this.signBlock = (AbstractFramedSignBlock) sign.getBlockState().getBlock();
        this.sign = sign;
        this.front = front;
        this.text = sign.getText(front);
        boolean filtered = Minecraft.getInstance().isTextFilteringEnabled();
        this.lines = IntStream.range(0, 4)
                .mapToObj(idx -> text.getMessage(idx, filtered))
                .map(Component::getString)
                .toArray(String[]::new);
        this.signConfig = switch ((BlockType) sign.getBlockType())
        {
            case FRAMED_SIGN -> CFG_STANDING;
            case FRAMED_WALL_SIGN -> CFG_WALL;
            case FRAMED_HANGING_SIGN, FRAMED_WALL_HANGING_SIGN -> CFG_HANGING;
            default -> throw new IllegalArgumentException("Invalid block type: " + sign.getBlockType());
        };
    }

    private static Component getTitle(FramedSignBlockEntity be)
    {
        boolean hanging = be.getBlockState().getBlock() instanceof AbstractFramedHangingSignBlock;
        return hanging ? TITLE_HANGING : TITLE_NORMAL;
    }

    @Override
    protected void init()
    {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, btn -> Minecraft.getInstance().setScreen(null))
                .pos(width / 2 - 100, height / 4 + 144)
                .size(200, 20)
                .build()
        );

        //noinspection ConstantConditions
        inputUtil = new TextFieldHelper(
                () -> lines[currLine],
                this::setLine,
                TextFieldHelper.createClipboardGetter(minecraft), TextFieldHelper.createClipboardSetter(minecraft),
                (line) -> minecraft.font.width(line) <= signBlock.getMaxTextLineWidth()
        );
    }

    private void setLine(String line)
    {
        lines[currLine] = line;
        text = text.setMessage(currLine, Component.literal(line));
        sign.setText(text, front);
    }

    @Override
    public void removed()
    {
        PacketDistributor.sendToServer(new ServerboundSignUpdatePayload(sign.getBlockPos(), front, Arrays.copyOf(lines, lines.length)));
    }

    @Override
    public void tick()
    {
        blinkCounter++;

        if (minecraft != null && minecraft.player != null && (sign.isRemoved() || sign.isTooFarAwayToEdit(minecraft.player)))
        {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t

    private final SignBlock signBlock;
    private final int signTopY;
    private final int signBottomY;
    private final float signScale;
    private final float signYOffset;
    private final Vector3f signTextScale;

    private FramedSignScreen(
            FramedSignBlockEntity sign,
            boolean isFrontText,
            Component title,
            int signTopY,
            int signBottomY,
            float signScale,
            float signYOffset,
            Vector3f signTextScale
    )
    {
        super(sign, isFrontText, Minecraft.getInstance().isTextFilteringEnabled(), title);
        this.signBlock = (SignBlock) sign.getBlockState().getBlock();
        this.signTopY = signTopY;
        this.signBottomY = signBottomY;
        this.signScale = signScale;
        this.signYOffset = signYOffset;
        this.signTextScale = signTextScale;
    }

    @Override
    protected void renderSignBackground(GuiGraphics graphics)
    {
        int centerX = width / 2;
        int x0 = centerX - 48;
        int x1 = centerX + 48;
        float yRot = signBlock.getYRotationDegrees(sign.getBlockState());
        graphics.guiRenderState.submitPicturesInPictureState(SignBlockPictureInPictureRenderer.RenderState.create(
                (FramedSignBlockEntity) sign, yRot, x0, signTopY, x1, signBottomY, signScale, graphics.scissorStack.peek()
        ));
    }

    @Override
    public float getSignYOffset()
    {
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
        return signYOffset;
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        super.render(graphics, mouseX, mouseY, partialTicks);
        graphics.drawCenteredString(font, title, width / 2, 40, 0xFFFFFFFF);
        drawSignBlock(graphics);
        drawLines(graphics, lines);
        drawCursor(graphics, lines);
=======
        super.render(graphics, mouseX, mouseY, partialTicks);

        Lighting.setupForFlatItems();
        graphics.drawCenteredString(font, title, width / 2, 40, 0xFFFFFF);
        drawSign(graphics);
        Lighting.setupFor3DItems();
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    }

    @Override
    public Vector3f getSignTextScale()
    {
        return signTextScale;
    }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
    private static FramedSignScreen normal(FramedSignBlockEntity sign, boolean isFrontText, int signTopY, int signBottomY)
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
    private void drawSignBlock(GuiGraphics graphics)
=======
    private void drawSign(GuiGraphics graphics)
    {
        graphics.pose().pushPose();
        graphics.pose().translate(width / 2F, signConfig.baseYOff, 150F);
        graphics.pose().pushPose();
        Lighting.setupLevel();
        drawSignBlock(graphics);
        Lighting.setupForFlatItems();
        graphics.pose().popPose();
        drawText(graphics);
        graphics.pose().popPose();
    }

    private void drawSignBlock(GuiGraphics graphics)
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    {
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
        return new FramedSignScreen(sign, isFrontText, TITLE_NORMAL, signTopY, signBottomY, SignEditScreen.MAGIC_SCALE_NUMBER * 1.5F, 90, SignEditScreen.TEXT_SCALE);
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        int x0 = width / 2 - 50;
        int y0 = signConfig.pipYOff;
        int x1 = x0 + 100;
        int y1 = y0 + signConfig.pipHeight;
        graphics.submitPictureInPictureRenderState(SignBlockPictureInPictureRenderState.create(
                signBlock, sign, x0, y0, x1, y1, signConfig.signScale, graphics.peekScissorStack()
        ));
=======
        BlockState state = sign.getBlockState();

        PoseStack poseStack = graphics.pose();
        poseStack.translate(0, signConfig.addYOff, 0);
        poseStack.mulPose(Axis.YN.rotationDegrees(signBlock.getYRotationDegrees(state)));
        poseStack.mulPose(Quaternions.ZP_180);
        poseStack.scale(signConfig.signScale, signConfig.signScale, signConfig.signScale);
        poseStack.translate(-.5, -.25, -.5);

        //noinspection ConstantConditions
        BlockRenderDispatcher renderer = minecraft.getBlockRenderer();
        graphics.drawSpecial(buffer ->
        {
            int color = minecraft.getBlockColors().getColor(state, minecraft.level, sign.getBlockPos(), 0);
            float red = ARGB.red(color) / 255F;
            float green = ARGB.green(color) / 255F;
            float blue = ARGB.blue(color) / 255F;

            renderer.getModelRenderer().renderModel(
                    poseStack.last(),
                    buffer,
                    renderer.getBlockModel(state),
                    red, green, blue,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY,
                    Objects.requireNonNull(sign.getLevel()),
                    sign.getBlockPos(),
                    state
            );

        });
    }

    private void drawText(GuiGraphics graphics)
    {
        graphics.pose().translate(0F, signConfig.textYOff, 0F);

        //noinspection ConstantConditions
        MultiBufferSource.BufferSource buffer = minecraft.renderBuffers().bufferSource();

        drawLines(graphics.pose().last().pose(), buffer, lines);
        drawCursor(graphics, buffer, lines);
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
    public static FramedSignScreen standing(FramedSignBlockEntity sign, boolean isFrontText)
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
    private void drawLines(GuiGraphics graphics, String[] lines)
=======
    private void drawLines(Matrix4f matrix, MultiBufferSource.BufferSource buffer, String[] lines)
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    {
<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
        return normal(sign, isFrontText, 66, 170);
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
        int color = text.hasGlowingText() ? text.getColor().getTextColor() : SignRenderer.getDarkColor(text);
        int lineHeight = signConfig.lineHeight;
        int centerY = 4 * lineHeight / 2;

        int baseX = width / 2;
        int baseY = signConfig.textYOff;
        for (int line = 0; line < lines.length; line++)
        {
            String text = lines[line];
            if (text != null)
            {
                if (font.isBidirectional())
                {
                    text = font.bidirectionalShaping(text);
                }

                int textX = baseX + -font.width(text) / 2;
                int textY = baseY + line * lineHeight - centerY;
                graphics.drawString(font, text, textX, textY, color, false);
            }
        }
    }

    private void drawCursor(GuiGraphics graphics, String[] lines)
    {
        int color = text.hasGlowingText() ? text.getColor().getTextColor() : SignRenderer.getDarkColor(text);
        boolean blink = blinkCounter / 6 % 2 == 0;
        int dir = font.isBidirectional() ? -1 : 1;
        int lineHeight = signConfig.lineHeight;
        int baseX = width / 2;
        int centerY = 4 * lineHeight / 2;
        int y = signConfig.textYOff + currLine * lineHeight - centerY;

        for (int i = 0; i < lines.length; ++i)
        {
            String line = lines[i];
            if (line != null && i == currLine && inputUtil.getCursorPos() >= 0)
            {
                int hw = font.width(line) / 2;
                int selectionEnd = font.width(line.substring(0, Math.max(Math.min(inputUtil.getCursorPos(), line.length()), 0)));
                int cursorX = baseX + (selectionEnd - hw) * dir;

                if (blink)
                {
                    if (inputUtil.getCursorPos() < line.length())
                    {
                        graphics.fill(cursorX, y - 1, cursorX + 1, y + lineHeight, 0xFF000000 | color);
                    }
                    else
                    {
                        graphics.drawString(font, "_", cursorX, y, color, false);
                    }
                }

                if (inputUtil.getSelectionPos() != inputUtil.getCursorPos())
                {
                    int x1 = (font.width(line.substring(0, inputUtil.getSelectionPos())) - hw) * dir;
                    int x2 = (font.width(line.substring(0, inputUtil.getCursorPos()   )) - hw) * dir;
                    int xStart = baseX + Math.min(x1, x2);
                    int xEnd = baseX + Math.max(x1, x2);

                    graphics.fill(RenderPipelines.GUI_TEXT_HIGHLIGHT, xStart, y, xEnd, y + lineHeight, 0xFF0000FF);
                }
            }
        }
=======
        int color = text.hasGlowingText() ? text.getColor().getTextColor() : SignRenderer.getDarkColor(text);
        int lineHeight = signConfig.lineHeight;
        int centerY = 4 * lineHeight / 2;

        for (int line = 0; line < lines.length; line++)
        {
            String text = lines[line];
            if (text != null)
            {
                if (font.isBidirectional())
                {
                    text = font.bidirectionalShaping(text);
                }

                float textX = -font.width(text) / 2F;
                font.drawInBatch(text, textX, line * lineHeight - centerY, color, false, matrix, buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
            }
        }

        buffer.endBatch();
    }

    private void drawCursor(GuiGraphics graphics, MultiBufferSource.BufferSource buffer, String[] lines)
    {
        Matrix4f matrix = graphics.pose().last().pose();
        int color = text.hasGlowingText() ? text.getColor().getTextColor() : SignRenderer.getDarkColor(text);
        boolean blink = blinkCounter / 6 % 2 == 0;
        int dir = font.isBidirectional() ? -1 : 1;
        int lineHeight = signConfig.lineHeight;
        int centerY = 4 * lineHeight / 2;
        int y = currLine * lineHeight - centerY;

        for (int i = 0; i < lines.length; ++i)
        {
            String line = lines[i];
            if (line != null && i == currLine && inputUtil.getCursorPos() >= 0)
            {
                int hw = font.width(line) / 2;
                int selectionEnd = font.width(line.substring(0, Math.max(Math.min(inputUtil.getCursorPos(), line.length()), 0)));
                int cursorX = (selectionEnd - hw) * dir;

                if (blink)
                {
                    if (inputUtil.getCursorPos() < line.length())
                    {
                        graphics.fill(cursorX, y - 1, cursorX + 1, y + lineHeight, 0xFF000000 | color);
                    }
                    else
                    {
                        font.drawInBatch("_", cursorX, y, color, false, matrix, buffer, Font.DisplayMode.NORMAL, 0, 0xF000F0);
                        buffer.endBatch();
                    }
                }

                if (inputUtil.getSelectionPos() != inputUtil.getCursorPos())
                {
                    int x1 = (font.width(line.substring(0, inputUtil.getSelectionPos())) - hw) * dir;
                    int x2 = (font.width(line.substring(0, inputUtil.getCursorPos()   )) - hw) * dir;
                    int xStart = Math.min(x1, x2);
                    int xEnd = Math.max(x1, x2);

                    graphics.fill(RenderType.guiTextHighlight(), xStart, y, xEnd, y + lineHeight, 0xFF0000FF);
                }
            }
        }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
    }

<<<<<<< src/main/java/io/github/xfacthd/framedblocks/client/screen/FramedSignScreen.java
    public static FramedSignScreen wall(FramedSignBlockEntity sign, boolean isFrontText)
    {
        return normal(sign, isFrontText, 65, 139);
    }

    public static FramedSignScreen hanging(FramedSignBlockEntity sign, boolean isFrontText)
    {
        return new FramedSignScreen(sign, isFrontText, TITLE_HANGING, 70, 147, SignEditScreen.MAGIC_SCALE_NUMBER * 1.15F, 125, HangingSignEditScreen.TEXT_SCALE);
    }
||||||| C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/b
    private record SignConfig(int pipYOff, int pipHeight, float signScale, int textYOff, int lineHeight) { }

    public record SignBlockPictureInPictureRenderState(
            AbstractFramedSignBlock signBlock,
            BlockState signState,
            BlockPos signPos,
            ModelData signBlockData,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle scissorArea,
            @Nullable ScreenRectangle bounds
    ) implements PictureInPictureRenderState
    {
        public static SignBlockPictureInPictureRenderState create(
                AbstractFramedSignBlock signBlock,
                FramedSignBlockEntity sign,
                int x0,
                int y0,
                int x1,
                int y1,
                float scale,
                @Nullable ScreenRectangle scissorArea
        )
        {
            BlockState state = sign.getBlockState();
            BlockPos pos = sign.getBlockPos();
            ModelData modelData = sign.getModelData(false);
            ScreenRectangle bounds = PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea);
            return new SignBlockPictureInPictureRenderState(signBlock, state, pos, modelData, x0, y0, x1, y1, scale, scissorArea, bounds);
        }
    }

    public static final class SignBlockPictureInPictureRenderer extends PictureInPictureRenderer<SignBlockPictureInPictureRenderState>
    {
        @Nullable
        private BlockState lastSignState;
        private BlockPos lastSignPos = BlockPos.ZERO;
        private FramedBlockData lastBlockData = FramedBlockData.EMPTY;

        public SignBlockPictureInPictureRenderer(MultiBufferSource.BufferSource bufferSource)
        {
            super(bufferSource);
        }

        @Override
        protected void renderToTexture(SignBlockPictureInPictureRenderState state, PoseStack poseStack)
        {
            poseStack.mulPose(Axis.YN.rotationDegrees(state.signBlock.getYRotationDegrees(state.signState)));
            poseStack.mulPose(Quaternions.ZP_180);
            poseStack.translate(-.5, 0, -.5);

            Minecraft minecraft = Minecraft.getInstance();
            Level level = Objects.requireNonNull(minecraft.level);
            BlockAndTintGetter fakeLevel = new SingleBlockFakeLevel(level, state.signPos, state.signPos, state.signState, null, state.signBlockData);

            minecraft.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_FLAT);
            BlockRenderDispatcher renderer = minecraft.getBlockRenderer();
            RANDOM.setSeed(42);
            RenderUtils.renderModel(
                    state.signState,
                    fakeLevel,
                    state.signPos,
                    poseStack.last(),
                    bufferSource,
                    renderer.getBlockModel(state.signState),
                    RANDOM,
                    LightTexture.FULL_BRIGHT,
                    OverlayTexture.NO_OVERLAY
            );

            lastSignState = state.signState;
            lastSignPos = state.signPos;
            lastBlockData = unpackData(state.signBlockData);
        }

        @Override
        protected boolean textureIsReadyToBlit(SignBlockPictureInPictureRenderState renderState)
        {
            if (lastSignState != renderState.signState) return false;
            if (!lastSignPos.equals(renderState.signPos)) return false;

            return lastBlockData.equals(unpackData(renderState.signBlockData));
        }

        private static FramedBlockData unpackData(ModelData modelData)
        {
            AbstractFramedBlockData data = modelData.get(AbstractFramedBlockData.PROPERTY);
            return data != null ? data.unwrap(false) : FramedBlockData.EMPTY;
        }

        @Override
        protected String getTextureLabel()
        {
            return "framedblocks sign";
        }

        @Override
        public Class<SignBlockPictureInPictureRenderState> getRenderStateClass()
        {
            return SignBlockPictureInPictureRenderState.class;
        }
    }
=======
    private record SignConfig(float baseYOff, float addYOff, float signScale, float textYOff, float textScale, int lineHeight) { }
>>>>>>> C:/Users/nikol/AppData/Local/Temp/claude/s/689429679047/scratchpad/t
}
