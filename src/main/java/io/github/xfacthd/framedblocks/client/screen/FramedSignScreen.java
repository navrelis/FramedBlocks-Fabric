package io.github.xfacthd.framedblocks.client.screen;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.font.TextFieldHelper;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.SignRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SignBlock;
import net.minecraft.world.level.block.entity.SignText;
import io.github.xfacthd.framedblocks.common.block.sign.FramedCeilingHangingSignBlock;
import io.github.xfacthd.framedblocks.common.block.sign.FramedStandingSignBlock;
import io.github.xfacthd.framedblocks.common.block.sign.FramedWallHangingSignBlock;
import io.github.xfacthd.framedblocks.common.block.sign.FramedWallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.UnknownNullability;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import io.github.xfacthd.framedblocks.api.render.Quaternions;
import io.github.xfacthd.framedblocks.common.blockentity.special.FramedSignBlockEntity;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.IntStream;

public class FramedSignScreen extends Screen
{
    private static final Component TITLE_NORMAL = Component.translatable("sign.edit");
    private static final Component TITLE_HANGING = Component.translatable("hanging_sign.edit");
    private static final SignConfig CFG_STANDING = new SignConfig(90F, 56F, 95F, -1F, 1F, 10);
    private static final SignConfig CFG_WALL = new SignConfig(90F, 56F, 95F, 30F, 1F, 10);
    private static final SignConfig CFG_HANGING = new SignConfig(100F, 30F, 75F, 27F, 1F, 9);

    private final SignBlock signBlock;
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
        this.signBlock = (SignBlock) sign.getBlockState().getBlock();
        this.sign = sign;
        this.front = front;
        this.text = sign.getText(front);
        boolean filtered = Minecraft.getInstance().isTextFilteringEnabled();
        this.lines = IntStream.range(0, 4)
                .mapToObj(idx -> text.getMessage(idx, filtered))
                .map(Component::getString)
                .toArray(String[]::new);
        this.signConfig = switch (signBlock)
        {
            case FramedStandingSignBlock ignored -> CFG_STANDING;
            case FramedWallSignBlock ignored -> CFG_WALL;
            default -> CFG_HANGING;
        };
    }

    private static Component getTitle(FramedSignBlockEntity be)
    {
        Block block = be.getBlockState().getBlock();
        boolean hanging = block instanceof FramedCeilingHangingSignBlock || block instanceof FramedWallHangingSignBlock;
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
                (line) -> minecraft.font.width(line) <= sign.getMaxTextLineWidth()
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
        if (minecraft != null && minecraft.getConnection() != null)
        {
            minecraft.getConnection().send(new ServerboundSignUpdatePacket(sign.getBlockPos(), front, lines[0], lines[1], lines[2], lines[3]));
        }
    }

    @Override
    public void tick()
    {
        blinkCounter++;

        if (minecraft != null && minecraft.player != null && (sign.isRemoved() || sign.playerIsTooFarAwayToEdit(minecraft.player.getUUID())))
        {
            Minecraft.getInstance().setScreen(null);
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public boolean charTyped(char character, int modifiers)
    {
        inputUtil.charTyped(character);
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers)
    {
        if (key == GLFW.GLFW_KEY_UP)
        {
            currLine = currLine - 1 & 3;
            inputUtil.setCursorToEnd();
            return true;
        }
        else if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)
        {
            currLine = currLine + 1 & 3;
            inputUtil.setCursorToEnd();
            return true;
        }
        else
        {
            return inputUtil.keyPressed(key) || super.keyPressed(key, scanCode, modifiers);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks)
    {
        super.render(graphics, mouseX, mouseY, partialTicks);

        Lighting.setupForFlatItems();
        graphics.drawCenteredString(font, title, width / 2, 40, 0xFFFFFF);
        drawSign(graphics);
        Lighting.setupFor3DItems();
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick)
    {
        renderTransparentBackground(graphics);
    }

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
    {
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
    }

    private void drawLines(Matrix4f matrix, MultiBufferSource.BufferSource buffer, String[] lines)
    {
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
    }

    private record SignConfig(float baseYOff, float addYOff, float signScale, float textYOff, float textScale, int lineHeight) { }
}
