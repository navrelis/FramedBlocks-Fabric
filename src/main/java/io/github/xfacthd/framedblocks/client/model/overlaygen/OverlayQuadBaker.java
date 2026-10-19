package io.github.xfacthd.framedblocks.client.model.overlaygen;

import io.github.xfacthd.framedblocks.platform.model.BakedColors;
import io.github.xfacthd.framedblocks.platform.model.BakedNormals;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadHelper;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.world.level.lighting.LightEngine;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.Objects;

/**
 * Small quad baker for the overlay generators, replaces NeoForge's {@code QuadBakingVertexConsumer}: collects the
 * position and UV of four vertices and bakes them into a {@link BakedQuad} with white vertex colors and the given
 * packed normals. Overlay quads are shaded and receive AO unless they are emissive, in which case they are rendered
 * with full light emission and without AO/shading.
 * <p>
 * Not thread-safe, reusable after {@link #bake}
 * <p>
 * Owner: N-B3
 */
final class OverlayQuadBaker
{
    private final Vector3f[] positions = { new Vector3f(), new Vector3f(), new Vector3f(), new Vector3f() };
    private final long[] uvs = new long[4];

    /**
     * Sets the position and UV (already mapped into the sprite's atlas coordinates) of the given vertex
     */
    void vertex(int index, Vector3fc pos, float u, float v)
    {
        positions[index].set(pos);
        uvs[index] = UVPair.pack(u, v);
    }

    /**
     * @param normals The packed per-vertex normals of the quad (the vertex data is kept as is, no re-packing)
     */
    BakedQuad bake(Direction face, TextureAtlasSprite sprite, int tintIndex, boolean emissive, BakedNormals normals)
    {
        return BakedQuadHelper.create(
                new Vector3f(positions[0]),
                new Vector3f(positions[1]),
                new Vector3f(positions[2]),
                new Vector3f(positions[3]),
                uvs[0], uvs[1], uvs[2], uvs[3],
                tintIndex,
                face,
                Objects.requireNonNull(sprite, "Sprite not set"),
                !emissive,
                emissive ? LightEngine.MAX_LEVEL : 0,
                normals,
                BakedColors.EMPTY,
                !emissive
        );
    }
}
