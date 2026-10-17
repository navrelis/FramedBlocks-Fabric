package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;

/**
 * Access to the data NeoForge added to the vanilla {@link BakedQuad} record (per-vertex normals and colors, per-quad
 * ambient occlusion flag). Vanilla's record has no room for these, the stand-in values are therefore derived:
 * the normals from the vertex positions, the colors are empty and ambient occlusion is enabled.
 * <p>
 * Owner: N-B1 (decides how the extra data is carried, i.e. folded into the model part or a side table)
 */
public final class BakedQuadHelper
{
    public static BakedNormals normals(BakedQuad quad)
    {
        // TODO N-B1: carry explicit normals of the source quads
        return BakedNormals.of(BakedNormals.computeQuadNormal(
                quad.position0(), quad.position1(), quad.position2(), quad.position3()
        ));
    }

    public static BakedColors colors(BakedQuad quad)
    {
        // TODO N-B1
        return BakedColors.EMPTY;
    }

    public static boolean hasAmbientOcclusion(BakedQuad quad)
    {
        // TODO N-B1: per-quad AO is folded into the part level AO of the model part
        return true;
    }

    /**
     * Creates a quad from the given data, normals, colors and the AO flag are currently dropped
     */
    public static BakedQuad create(
            Vector3fc pos0,
            Vector3fc pos1,
            Vector3fc pos2,
            Vector3fc pos3,
            long uv0,
            long uv1,
            long uv2,
            long uv3,
            int tintIndex,
            Direction direction,
            TextureAtlasSprite sprite,
            boolean shade,
            int lightEmission,
            BakedNormals normals,
            BakedColors colors,
            boolean ambientOcclusion
    )
    {
        // TODO N-B1
        return new BakedQuad(pos0, pos1, pos2, pos3, uv0, uv1, uv2, uv3, tintIndex, direction, sprite, shade, lightEmission);
    }

    private BakedQuadHelper() { }
}
