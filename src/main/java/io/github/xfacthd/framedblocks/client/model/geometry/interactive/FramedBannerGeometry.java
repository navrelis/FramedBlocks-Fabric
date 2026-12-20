package io.github.xfacthd.framedblocks.client.model.geometry.interactive;

import io.github.xfacthd.framedblocks.api.model.data.FramedBlockData;
import io.github.xfacthd.framedblocks.api.model.data.QuadMapBuilder;
import io.github.xfacthd.framedblocks.api.model.geometry.Geometry;
import io.github.xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import net.minecraft.client.renderer.block.model.BakedQuad;
import org.jspecify.annotations.Nullable;

/**
 * Static block model of the standing and wall banner. The banner is drawn entirely by the
 * {@code FramedBannerRenderer}: the pole and bar are the vanilla banner model and the camo flag sways, so the static
 * model produces no quads
 */
public final class FramedBannerGeometry extends Geometry
{
    @SuppressWarnings("unused")
    public FramedBannerGeometry(GeometryFactory.Context ctx) { }

    @Override
    public void transformQuad(QuadMapBuilder quadMap, BakedQuad quad, FramedBlockData blockData, @Nullable Object modelData) { }
}
