package io.github.xfacthd.framedblocks.client.render.util;

import com.mojang.blaze3d.vertex.VertexConsumer;
import io.github.xfacthd.framedblocks.platform.model.VertexConsumerWrapper;
import net.minecraft.util.ARGB;

public final class GhostVertexConsumer extends VertexConsumerWrapper
{
    private final int alpha;
    private final int white;

    public GhostVertexConsumer(VertexConsumer wrapped, int alpha)
    {
        super(wrapped);
        this.alpha = alpha;
        this.white = ARGB.color(alpha, 0xFFFFFF);
    }

    @Override
    public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz)
    {
        parent.addVertex(x, y, z, ARGB.multiply(white, color), u, v, overlay, light, nx, ny, nz);
    }

    @Override
    public VertexConsumer setColor(int color)
    {
        parent.setColor(ARGB.multiply(white, color));
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha)
    {
        parent.setColor(red, green, blue, (alpha * this.alpha) / 0xFF);
        return this;
    }
}
