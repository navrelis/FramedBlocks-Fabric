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
                quad.position0(),
                quad.position1(),
                quad.position2(),
                quad.position3(),
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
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
                quad.position0(),
                quad.position1(),
                quad.position2(),
                quad.position3(),
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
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
                quad.position0(),
                quad.position1(),
                quad.position2(),
                quad.position3(),
                quad.packedUV0(),
                quad.packedUV1(),
                quad.packedUV2(),
                quad.packedUV3(),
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
