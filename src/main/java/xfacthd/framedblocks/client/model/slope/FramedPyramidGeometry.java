package xfacthd.framedblocks.client.model.slope;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Vector3f;
import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.api.model.data.QuadMap;
import xfacthd.framedblocks.api.model.geometry.Geometry;
import xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import xfacthd.framedblocks.api.model.quad.Modifiers;
import xfacthd.framedblocks.api.model.quad.QuadModifier;
import xfacthd.framedblocks.api.model.wrapping.itemmodel.TranslatedItemModelInfo;
import xfacthd.framedblocks.api.model.wrapping.itemmodel.ItemModelInfo;
import xfacthd.framedblocks.api.util.Utils;
import xfacthd.framedblocks.client.model.slopepanel.FramedSlopePanelModel;
import xfacthd.framedblocks.client.model.slopeslab.FramedSlopeSlabModel;
import xfacthd.framedblocks.common.data.PropertyHolder;
import xfacthd.framedblocks.common.data.property.PillarConnection;

public class FramedPyramidGeometry extends Geometry
{
    static final Vector3f BOTTOM_CENTER = new Vector3f(.5F, 0, .5F);
    static final Vector3f TOP_CENTER = new Vector3f(.5F, 1, .5F);
    static final Vector3f ZERO = new Vector3f();

    final Direction facing;
    final boolean ySlope;
    final boolean hasPillar;
    final float slopeHeight;
    private final float pillarHeight;
    private final float pillarWidth;
    private final float pillarFaceMin;
    private final float pillarFaceMax;

    public FramedPyramidGeometry(GeometryFactory.Context ctx)
    {
        this.facing = ctx.state().getValue(BlockStateProperties.FACING);
        this.ySlope = ctx.state().getValue(FramedProperties.Y_SLOPE);
        PillarConnection pillar = ctx.state().getValue(PropertyHolder.PILLAR_CONNECTION);
        this.hasPillar = pillar != PillarConnection.NONE;
        this.slopeHeight = computeSlopeHeight(pillar);
        this.pillarHeight = computePillarHeight(pillar);
        this.pillarWidth = switch (pillar)
        {
            case NONE -> 0F;
            case POST -> 10F/16F;
            case PILLAR -> 12F/16F;
        };
        float pillarFaceRadius = switch (pillar)
        {
            case NONE -> 0F;
            case POST -> 2F/16F;
            case PILLAR -> 4F/16F;
        };
        this.pillarFaceMin = .5F - pillarFaceRadius;
        this.pillarFaceMax = .5F + pillarFaceRadius;
    }

    @Override
    public final void transformQuad(QuadMap quadMap, BakedQuad quad)
    {
        Direction quadDir = quad.getDirection();
        buildBody(quadMap, quad, quadDir);
        if (hasPillar)
        {
            buildPillar(quadMap, quad, quadDir);
        }
    }

    protected void buildBody(QuadMap quadMap, BakedQuad quad, Direction quadDir)
    {
        if (Utils.isY(facing))
        {
            boolean up = facing == Direction.UP;
            if (!ySlope && quadDir.getAxis() != facing.getAxis())
            {
                QuadModifier.geometry(quad)
                        .applyIf(Modifiers.cutSideUpDown(!up, slopeHeight), hasPillar)
                        .apply(Modifiers.cutSideLeftRight(false, up ? .5F : 1, up ? 1 : .5F))
                        .apply(Modifiers.cutSideLeftRight(true, up ? .5F : 1, up ? 1 : .5F))
                        .apply(Modifiers.makeVerticalSlope(up, FramedSlopePanelModel.SLOPE_ANGLE))
                        .export(quadMap.get(null));
            }
            else if (ySlope && quadDir == facing)
            {
                for (Direction dir : Direction.Plane.HORIZONTAL)
                {
                    float angle = up ? -FramedSlopePanelModel.SLOPE_ANGLE : FramedSlopePanelModel.SLOPE_ANGLE;
                    angle = (up ? -90F : 90F) - angle;
                    if (dir == Direction.NORTH || dir == Direction.EAST) { angle *= -1F; }

                    Vector3f origin = up ? TOP_CENTER : BOTTOM_CENTER;

                    QuadModifier.geometry(quad)
                            .applyIf(Modifiers.cutTopBottom(dir, slopeHeight), hasPillar)
                            .apply(Modifiers.cutTopBottom(dir.getCounterClockWise(), .5F, 1))
                            .apply(Modifiers.cutTopBottom(dir.getClockWise(), 1, .5F))
                            .apply(Modifiers.offset(dir.getOpposite(), .5F))
                            .apply(Modifiers.rotate(dir.getClockWise().getAxis(), origin, angle, true))
                            .export(quadMap.get(null));
                }
            }
        }
        else
        {
            if (!ySlope && quadDir.getAxis() == facing.getAxis())
            {
                QuadModifier.geometry(quad)
                        .applyIf(Modifiers.cutSideUpDown(true, slopeHeight), hasPillar)
                        .apply(Modifiers.cutSideLeftRight(facing.getClockWise(), 1, .5F))
                        .apply(Modifiers.cutSideLeftRight(facing.getCounterClockWise(), 1, .5F))
                        .apply(Modifiers.makeVerticalSlope(true, FramedSlopeSlabModel.SLOPE_ANGLE))
                        .apply(Modifiers.offset(Direction.UP, .5F))
                        .export(quadMap.get(null));

                QuadModifier.geometry(quad)
                        .applyIf(Modifiers.cutSideUpDown(false, slopeHeight), hasPillar)
                        .apply(Modifiers.cutSideLeftRight(facing.getClockWise(), .5F, 1))
                        .apply(Modifiers.cutSideLeftRight(facing.getCounterClockWise(), .5F, 1))
                        .apply(Modifiers.makeVerticalSlope(false, FramedSlopeSlabModel.SLOPE_ANGLE))
                        .apply(Modifiers.offset(Direction.DOWN, .5F))
                        .export(quadMap.get(null));
            }
            else if (ySlope && Utils.isY(quadDir))
            {
                boolean up = quadDir == Direction.UP;

                float angle = up ? FramedSlopePanelModel.SLOPE_ANGLE : -FramedSlopePanelModel.SLOPE_ANGLE;
                if (facing == Direction.NORTH || facing == Direction.EAST)
                {
                    angle *= -1F;
                }

                Vector3f origin = new Vector3f(facing.getOpposite().getStepX(), facing.getOpposite().getStepY(), facing.getOpposite().getStepZ()).max(ZERO);
                if (up)
                {
                    origin.add(0, 1, 0);
                }

                QuadModifier.geometry(quad)
                        .applyIf(Modifiers.cutTopBottom(facing, slopeHeight), hasPillar)
                        .apply(Modifiers.cutTopBottom(facing.getCounterClockWise(), .5F, 1))
                        .apply(Modifiers.cutTopBottom(facing.getClockWise(), 1, .5F))
                        .apply(Modifiers.rotate(facing.getClockWise().getAxis(), origin, angle, true))
                        .export(quadMap.get(null));
            }
            else if (quadDir.getAxis() == facing.getClockWise().getAxis())
            {
                boolean right = quadDir == facing.getClockWise();
                QuadModifier.geometry(quad)
                        .applyIf(Modifiers.cutSideLeftRight(facing, slopeHeight), hasPillar)
                        .apply(Modifiers.cutSideUpDown(true, right ? 1 : .5F, right ? .5F : 1))
                        .apply(Modifiers.cutSideUpDown(false, right ? 1 : .5F, right ? .5F : 1))
                        .apply(Modifiers.makeHorizontalSlope(!right, FramedSlopePanelModel.SLOPE_ANGLE))
                        .export(quadMap.get(null));
            }
        }
    }

    private void buildPillar(QuadMap quadMap, BakedQuad quad, Direction quadDir)
    {
        if (Utils.isY(facing))
        {
            if (quadDir == facing)
            {
                QuadModifier.geometry(quad)
                        .apply(Modifiers.cutTopBottom(pillarFaceMin, pillarFaceMin, pillarFaceMax, pillarFaceMax))
                        .export(quadMap.get(quadDir));
            }
            else if (quadDir != facing.getOpposite())
            {
                QuadModifier.geometry(quad)
                        .apply(Modifiers.cutSideUpDown(facing == Direction.UP, pillarHeight))
                        .apply(Modifiers.cutSideLeftRight(pillarWidth))
                        .apply(Modifiers.setPosition(pillarWidth))
                        .export(quadMap.get(null));
            }
        }
        else
        {
            if (Utils.isY(quadDir))
            {
                QuadModifier.geometry(quad)
                        .apply(Modifiers.cutTopBottom(facing.getOpposite(), pillarHeight))
                        .apply(Modifiers.cutTopBottom(facing.getClockWise().getAxis(), pillarWidth))
                        .apply(Modifiers.setPosition(pillarWidth))
                        .export(quadMap.get(null));
            }
            else if (quadDir == facing)
            {
                QuadModifier.geometry(quad)
                        .apply(Modifiers.cutSide(pillarFaceMin, pillarFaceMin, pillarFaceMax, pillarFaceMax))
                        .export(quadMap.get(quadDir));
            }
            else if (quadDir != facing.getOpposite())
            {
                QuadModifier.geometry(quad)
                        .apply(Modifiers.cutSideLeftRight(facing.getOpposite(), pillarHeight))
                        .apply(Modifiers.cutSideUpDown(pillarWidth))
                        .apply(Modifiers.setPosition(pillarWidth))
                        .export(quadMap.get(null));
            }
        }
    }

    protected float computeSlopeHeight(PillarConnection pillar)
    {
        return switch (pillar)
        {
            case NONE -> 1F;
            case POST -> 12F/16F;
            case PILLAR -> 8F/16F;
        };
    }

    protected float computePillarHeight(PillarConnection pillar)
    {
        return switch (pillar)
        {
            case NONE -> 0F;
            case POST -> 4F/16F;
            case PILLAR -> 8F/16F;
        };
    }

    @Override
    public ItemModelInfo getItemModelInfo()
    {
        return TranslatedItemModelInfo.HAND_Y_HALF_UP;
    }
}
