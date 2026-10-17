package io.github.xfacthd.framedblocks.platform.model;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code QuadBakingVertexConsumer}: collects four vertices and bakes them into a
 * {@link BakedQuad} via {@link BakedQuadHelper#create}. The consumer can be reused after {@link #bakeQuad()}
 */
public final class QuadBakingVertexConsumer implements VertexConsumer
{
    private final Vector3f[] positions = { new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f() };
    private final long[] uvs = new long[4];
    private final int[] normals = new int[4];
    private final int[] colors = new int[4];
    private int vertex = -1;
    private int tintIndex = -1;
    private Direction direction = Direction.DOWN;
    private TextureAtlasSprite sprite;
    private boolean shade = true;
    private boolean hasAmbientOcclusion = true;
    private int lightEmission = 0;

    public void setTintIndex(int tintIndex)
    {
        this.tintIndex = tintIndex;
    }

    public void setDirection(Direction direction)
    {
        this.direction = direction;
    }

    public void setSprite(TextureAtlasSprite sprite)
    {
        this.sprite = sprite;
    }

    public void setShade(boolean shade)
    {
        this.shade = shade;
    }

    public void setHasAmbientOcclusion(boolean hasAmbientOcclusion)
    {
        this.hasAmbientOcclusion = hasAmbientOcclusion;
    }

    public void setLightEmission(int lightEmission)
    {
        this.lightEmission = lightEmission;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z)
    {
        vertex++;
        if (vertex > 3)
        {
            throw new IllegalStateException("A quad has only four vertices");
        }
        positions[vertex].set(x, y, z);
        normals[vertex] = BakedNormals.UNSPECIFIED;
        colors[vertex] = -1;
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha)
    {
        colors[vertex] = (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
        return this;
    }

    @Override
    public VertexConsumer setColor(int color)
    {
        colors[vertex] = color;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v)
    {
        uvs[vertex] = UVPair.pack(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v)
    {
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v)
    {
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z)
    {
        normals[vertex] = BakedNormals.pack(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setLineWidth(float width)
    {
        return this;
    }

    public BakedQuad bakeQuad()
    {
        if (vertex != 3)
        {
            throw new IllegalStateException("Not enough vertices to bake a quad: " + (vertex + 1));
        }
        vertex = -1;

        boolean colorsSet = false;
        for (int color : colors)
        {
            colorsSet |= color != -1;
        }

        return BakedQuadHelper.create(
                new Vector3f(positions[0]),
                new Vector3f(positions[1]),
                new Vector3f(positions[2]),
                new Vector3f(positions[3]),
                uvs[0], uvs[1], uvs[2], uvs[3],
                tintIndex,
                direction,
                Objects.requireNonNull(sprite, "Sprite not set"),
                shade,
                lightEmission,
                BakedNormals.of(normals[0], normals[1], normals[2], normals[3]),
                colorsSet ? BakedColors.of(colors[0], colors[1], colors[2], colors[3]) : BakedColors.EMPTY,
                hasAmbientOcclusion
        );
    }

}
