package io.github.xfacthd.framedblocks.client.model.overlaygen;

import io.github.xfacthd.framedblocks.platform.model.BakedNormals;
import io.github.xfacthd.framedblocks.platform.model.BakedQuadHelper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import org.joml.Vector3fc;

record OverlayCacheKey(
        Direction face,
        Vector3fc pos0,
        Vector3fc pos1,
        Vector3fc pos2,
        Vector3fc pos3,
        BakedNormals normals,
        TextureAtlasSprite sprite,
        boolean forceEmissive
) implements OverlayQuadGenerator.VertexCoordProvider
{
    public OverlayCacheKey(BakedQuad quad, TextureAtlasSprite sprite, boolean forceEmissive)
    {
        this(quad.direction(), BakedQuadHelper.position(quad, 0), BakedQuadHelper.position(quad, 1), BakedQuadHelper.position(quad, 2), BakedQuadHelper.position(quad, 3), BakedQuadHelper.normals(quad), sprite, forceEmissive);
    }

    @Override
    public Vector3fc pos(int vert)
    {
        return switch (vert)
        {
            case 0 -> pos0;
            case 1 -> pos1;
            case 2 -> pos2;
            case 3 -> pos3;
            default -> throw new IndexOutOfBoundsException(vert);
        };
    }
}
