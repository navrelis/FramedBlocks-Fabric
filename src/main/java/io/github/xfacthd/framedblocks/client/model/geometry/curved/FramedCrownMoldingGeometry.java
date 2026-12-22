package io.github.xfacthd.framedblocks.client.model.geometry.curved;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import org.jspecify.annotations.Nullable;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.model.data.FramedBlockData;
import io.github.xfacthd.framedblocks.api.model.data.QuadMapBuilder;
import io.github.xfacthd.framedblocks.api.model.geometry.Geometry;
import io.github.xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import io.github.xfacthd.framedblocks.common.block.curved.CurvedFrames;
import io.github.xfacthd.framedblocks.common.data.PropertyHolder;
import io.github.xfacthd.framedblocks.common.data.property.SlopeType;
import io.github.xfacthd.framedblocks.common.data.shapes.curved.CurvedProfile;

import static io.github.xfacthd.framedblocks.common.data.shapes.curved.CurvedProfile.MoldingConst.FILLET;
import static io.github.xfacthd.framedblocks.common.data.shapes.curved.CurvedProfile.MoldingConst.SIZE;

/**
 * Straight crown molding: half of the back face, half of the base (mass) face, the two fillets, the cove and the caps
 */
public class FramedCrownMoldingGeometry extends Geometry
{
    private final ProfileFrame frame;

    public FramedCrownMoldingGeometry(GeometryFactory.Context ctx)
    {
        Direction dir = ctx.state().getValue(FramedProperties.FACING_HOR);
        SlopeType type = ctx.state().getValue(PropertyHolder.SLOPE_TYPE);
        this.frame = ProfileFrame.straight(dir, CurvedFrames.getBaseFace(dir, type));
    }

    @Override
    public void transformQuad(QuadMapBuilder quadMap, BakedQuad quad, FramedBlockData blockData, @Nullable Object cacheKeyUserData)
    {
        Direction quadDir = quad.direction();
        if (quadDir == frame.back())
        {
            CurvedQuads.emitRect(quad, frame, 0F, 0F, 0F, SIZE, 0F, 1F, quadMap.getOrCreate(quadDir));
        }
        else if (quadDir == frame.base())
        {
            CurvedQuads.emitRect(quad, frame, 0F, SIZE, 0F, 0F, 0F, 1F, quadMap.getOrCreate(quadDir));
        }
        else if (quadDir == frame.base().getOpposite())
        {
            // Fillet along the back face
            CurvedQuads.emitRect(quad, frame, 0F, FILLET, SIZE, SIZE, 0F, 1F, quadMap.getOrCreate(null));
        }
        else if (quadDir == frame.front())
        {
            // Fillet along the base face, continues seamlessly into the cove's texture
            CurvedQuads.emitRect(quad, frame, SIZE, SIZE, 0F, FILLET, 0F, 1F, quadMap.getOrCreate(null));
            CurvedQuads.emitArcFacets(quad, frame, CurvedProfile.CROWN_MOLDING, quadMap.getOrCreate(null));
        }
        else
        {
            CurvedQuads.emitCap(quad, frame, CurvedProfile.CROWN_MOLDING, quadMap.getOrCreate(quadDir));
        }
    }
}
