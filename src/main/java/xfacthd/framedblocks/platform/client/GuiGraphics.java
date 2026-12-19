package xfacthd.framedblocks.platform.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import com.mojang.math.Matrix4f;

import java.util.List;
import java.util.Optional;

/**
 * Stand-in for the parts of 1.20's {@code GuiGraphics} used by this mod, drawing through the pose stack based GUI
 * methods of 1.19.4
 */
public final class GuiGraphics extends GuiComponent
{
    private final PoseStack pose;

    public GuiGraphics(PoseStack pose)
    {
        this.pose = pose;
    }

    public PoseStack pose()
    {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource()
    {
        return Minecraft.getInstance().renderBuffers().bufferSource();
    }

    public int guiWidth()
    {
        return Minecraft.getInstance().getWindow().getGuiScaledWidth();
    }

    public int guiHeight()
    {
        return Minecraft.getInstance().getWindow().getGuiScaledHeight();
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height)
    {
        bind(texture);
        blit(pose, x, y, u, v, width, height);
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height, int texWidth, int texHeight)
    {
        bind(texture);
        blit(pose, x, y, (float) u, (float) v, width, height, texWidth, texHeight);
    }

    public void blit(ResourceLocation texture, int x, int y, int blitOffset, int u, int v, int width, int height, int texWidth, int texHeight)
    {
        bind(texture);
        blit(pose, x, y, blitOffset, (float) u, (float) v, width, height, texWidth, texHeight);
    }

    private static void bind(ResourceLocation texture)
    {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, texture);
    }

    public void fill(int minX, int minY, int maxX, int maxY, int color)
    {
        fill(pose, minX, minY, maxX, maxY, color);
    }

    public void drawString(Font font, String text, int x, int y, int color)
    {
        drawString(font, text, x, y, color, true);
    }

    public void drawString(Font font, String text, int x, int y, int color, boolean shadow)
    {
        if (shadow)
        {
            font.drawShadow(pose, text, x, y, color);
        }
        else
        {
            font.draw(pose, text, x, y, color);
        }
    }

    public void drawString(Font font, Component text, int x, int y, int color)
    {
        drawString(font, text, x, y, color, true);
    }

    public void drawString(Font font, Component text, int x, int y, int color, boolean shadow)
    {
        if (shadow)
        {
            font.drawShadow(pose, text, x, y, color);
        }
        else
        {
            font.draw(pose, text, x, y, color);
        }
    }

    public void drawCenteredString(Font font, String text, int x, int y, int color)
    {
        drawCenteredString(pose, font, text, x, y, color);
    }

    public void drawCenteredString(Font font, Component text, int x, int y, int color)
    {
        drawCenteredString(pose, font, text, x, y, color);
    }

    private static ItemRenderer items()
    {
        return Minecraft.getInstance().getItemRenderer();
    }

    // Minecraft 1.19.3 renders items through the model view stack instead of a given pose stack
    private void withPose(Runnable render)
    {
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.mulPoseMatrix(pose.last().pose());
        RenderSystem.applyModelViewMatrix();
        render.run();
        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
    }

    public void renderItem(ItemStack stack, int x, int y)
    {
        withPose(() -> items().renderAndDecorateItem(stack, x, y));
    }

    public void renderItem(ItemStack stack, int x, int y, int seed)
    {
        withPose(() -> items().renderAndDecorateItem(stack, x, y, seed));
    }

    public void renderFakeItem(ItemStack stack, int x, int y)
    {
        withPose(() -> items().renderAndDecorateFakeItem(stack, x, y));
    }

    public void renderItemDecorations(Font font, ItemStack stack, int x, int y)
    {
        withPose(() -> items().renderGuiItemDecorations(font, stack, x, y));
    }

    public void renderTooltip(Font font, Component tooltip, int x, int y)
    {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null)
        {
            screen.renderTooltip(pose, tooltip, x, y);
        }
    }

    public void renderTooltip(Font font, List<Component> tooltip, Optional<TooltipComponent> image, int x, int y)
    {
        Screen screen = Minecraft.getInstance().screen;
        if (screen != null)
        {
            screen.renderTooltip(pose, tooltip, image, x, y);
        }
    }

    public void renderTooltipBackground(int x, int y, int width, int height, int blitOffset)
    {
        Tesselator tesselator = Tesselator.getInstance();
        BufferBuilder builder = tesselator.getBuilder();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = pose.last().pose();
        // Vanilla tooltip box of 1.19.2: background with rounded corners and a gradient border
        int bg = 0xF0100010, top = 0x505000FF, bottom = 0x5028007F;
        int right = x + width, low = y + height;
        GuiComponent.fillGradient(matrix, builder, x - 3, y - 4, right + 3, y - 3, blitOffset, bg, bg);
        GuiComponent.fillGradient(matrix, builder, x - 3, low + 3, right + 3, low + 4, blitOffset, bg, bg);
        GuiComponent.fillGradient(matrix, builder, x - 3, y - 3, right + 3, low + 3, blitOffset, bg, bg);
        GuiComponent.fillGradient(matrix, builder, x - 4, y - 3, x - 3, low + 3, blitOffset, bg, bg);
        GuiComponent.fillGradient(matrix, builder, right + 3, y - 3, right + 4, low + 3, blitOffset, bg, bg);
        GuiComponent.fillGradient(matrix, builder, x - 3, y - 2, x - 2, low + 2, blitOffset, top, bottom);
        GuiComponent.fillGradient(matrix, builder, right + 2, y - 2, right + 3, low + 2, blitOffset, top, bottom);
        GuiComponent.fillGradient(matrix, builder, x - 3, y - 3, right + 3, y - 2, blitOffset, top, top);
        GuiComponent.fillGradient(matrix, builder, x - 3, low + 2, right + 3, low + 3, blitOffset, bottom, bottom);
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        BufferUploader.drawWithShader(builder.end());
        RenderSystem.disableBlend();
    }
}
