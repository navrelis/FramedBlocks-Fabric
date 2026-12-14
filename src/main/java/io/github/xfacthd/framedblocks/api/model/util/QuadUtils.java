package io.github.xfacthd.framedblocks.api.model.util;

import io.github.xfacthd.framedblocks.platform.model.BakedColors;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadHelper;
import net.minecraft.client.renderer.block.model.BakedQuad;

public final class QuadUtils
{
    /**
     * Creates a shallow copy of the given BakedQuad in order to invert the tint index for BakedQuads
     * used by the second model of a double block
     */
    public static BakedQuad invertTintIndex(BakedQuad quad)
    {
        // Avoid the unnecessary copy if the quad isn't tinted at all
        if (quad.tintIndex() == -1) return quad;

        return BakedQuadHelper.create(
                BakedQuadHelper.position(quad, 0),
                BakedQuadHelper.position(quad, 1),
                BakedQuadHelper.position(quad, 2),
                BakedQuadHelper.position(quad, 3),
                BakedQuadHelper.packedUV(quad, 0),
                BakedQuadHelper.packedUV(quad, 1),
                BakedQuadHelper.packedUV(quad, 2),
                BakedQuadHelper.packedUV(quad, 3),
                ModelUtils.encodeSecondaryTintIndex(quad.tintIndex()),
                quad.direction(),
                quad.sprite(),
                quad.shade(),
                quad.lightEmission(),
                BakedQuadHelper.normals(quad),
                BakedQuadHelper.colors(quad),
                BakedQuadHelper.hasAmbientOcclusion(quad)
        );
    }

    public static BakedQuad setLightEmission(BakedQuad quad, int lightEmission)
    {
        return setLightEmission(quad, lightEmission, quad.shade(), BakedQuadHelper.hasAmbientOcclusion(quad));
    }

    public static BakedQuad setLightEmission(BakedQuad quad, int lightEmission, boolean shade, boolean ao)
    {
        return BakedQuadHelper.create(
                BakedQuadHelper.position(quad, 0),
                BakedQuadHelper.position(quad, 1),
                BakedQuadHelper.position(quad, 2),
                BakedQuadHelper.position(quad, 3),
                BakedQuadHelper.packedUV(quad, 0),
                BakedQuadHelper.packedUV(quad, 1),
                BakedQuadHelper.packedUV(quad, 2),
                BakedQuadHelper.packedUV(quad, 3),
                quad.tintIndex(),
                quad.direction(),
                quad.sprite(),
                shade,
                lightEmission,
                BakedQuadHelper.normals(quad),
                BakedQuadHelper.colors(quad),
                ao
        );
    }

    public static BakedQuad setBakedColors(BakedQuad quad, BakedColors colors, boolean clearTintIndex)
    {
        return BakedQuadHelper.create(
                BakedQuadHelper.position(quad, 0),
                BakedQuadHelper.position(quad, 1),
                BakedQuadHelper.position(quad, 2),
                BakedQuadHelper.position(quad, 3),
                BakedQuadHelper.packedUV(quad, 0),
                BakedQuadHelper.packedUV(quad, 1),
                BakedQuadHelper.packedUV(quad, 2),
                BakedQuadHelper.packedUV(quad, 3),
                clearTintIndex ? -1 : quad.tintIndex(),
                quad.direction(),
                quad.sprite(),
                quad.shade(),
                quad.lightEmission(),
                BakedQuadHelper.normals(quad),
                colors,
                BakedQuadHelper.hasAmbientOcclusion(quad)
        );
    }

    private QuadUtils() { }
}
