package xfacthd.framedblocks.client.model.slopepanelcorner;

import xfacthd.framedblocks.api.block.FramedProperties;
import xfacthd.framedblocks.api.model.data.QuadMap;
import xfacthd.framedblocks.api.model.geometry.Geometry;
import xfacthd.framedblocks.api.model.quad.Modifiers;
import xfacthd.framedblocks.api.model.quad.QuadModifier;
import xfacthd.framedblocks.api.model.wrapping.GeometryFactory;
import xfacthd.framedblocks.api.util.Utils;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import org.joml.Vector3f;

import java.util.function.BiConsumer;

public class FramedLargeInnerPrismSlopePanelCornerGeometry extends Geometry
{
    private static final float PRISM_ANGLE_HOR = FramedSmallPrismSlopePanelCornerGeometry.PRISM_ANGLE_HOR;
    private static final float PRISM_ANGLE_VERT = FramedSmallPrismSlopePanelCornerGeometry.PRISM_ANGLE_VERT;

    private final Direction dir;
    private final boolean top;
    private final Direction upDir;
    private final boolean ySlope;
    private final boolean offset;
    private final Vector3f tiltOrigin;
    private final boolean invAngle;
    private final Vector3f yRotOrigin;

    public FramedLargeInnerPrismSlopePanelCornerGeometry(GeometryFactory.Context ctx)
    {
        this.dir = ctx.state().getValue(FramedProperties.FACING_HOR);
        this.top = ctx.state().getValue(FramedProperties.TOP);
        this.upDir = top ? Direction.DOWN : Direction.UP;
        this.ySlope = ctx.state().getValue(FramedProperties.Y_SLOPE);
        this.offset = ctx.state().getValue(FramedProperties.OFFSET);
        this.tiltOrigin = FramedLargePrismSlopePanelCornerGeometry.getTiltOrigin(dir, !top, ySlope);
        this.invAngle = Utils.isPositive(dir.getClockWise()) ^ top ^ ySlope;
        this.yRotOrigin = FramedLargePrismSlopePanelCornerGeometry.getYRotOrigin(dir);
    }

    @Override
    public void transformQuad(QuadMap quadMap, BakedQuad quad)
    {
        Direction quadDir = quad.getDirection();
        if (quadDir == dir.getClockWise())
        {
            QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getOpposite(), top ? .5F : 0F, top ? 0F : .5F))
                    .export(quadMap.get(quadDir));
        }
        else if (quadDir == dir.getOpposite())
        {
            QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getClockWise(), top ? .5F : 0F, top ? 0F : .5F))
                    .export(quadMap.get(quadDir));

            if (!ySlope)
            {
                makePrismSlope(quadMap, quad, this::makePrismSlopeHorizontal);
            }
        }
        else if (quadDir == upDir)
        {
            QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getOpposite(), 1F, 0F))
                    .export(quadMap.get(quadDir));

            if (ySlope)
            {
                makePrismSlope(quadMap, quad, this::makePrismSlopeVertical);
            }
        }
        else if (quadDir == upDir.getOpposite())
        {
            QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getOpposite(), .5F))
                    .export(quadMap.get(quadDir));

            QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir, .5F))
                    .apply(Modifiers.cut(dir.getClockWise(), .5F, 1.5F))
                    .export(quadMap.get(quadDir));
        }
    }

    private void makePrismSlope(QuadMap quadMap, BakedQuad quad, BiConsumer<QuadMap, QuadModifier> slopeMaker)
    {
        if (offset)
        {
            QuadModifier modOne = QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getClockWise(), .5F))
                    .apply(Modifiers.offset(dir.getClockWise(), .5F));
            QuadModifier modTwo = QuadModifier.geometry(quad)
                    .apply(Modifiers.cut(dir.getCounterClockWise(), .5F))
                    .apply(Modifiers.offset(dir.getCounterClockWise(), .5F));
            slopeMaker.accept(quadMap, modTwo);
            slopeMaker.accept(quadMap, modOne);
        }
        else
        {
            slopeMaker.accept(quadMap, QuadModifier.geometry(quad));
        }
    }

    private void makePrismSlopeHorizontal(QuadMap quadMap, QuadModifier modifier)
    {
        float tiltAngle = invAngle ? -PRISM_ANGLE_HOR : PRISM_ANGLE_HOR;
        modifier.apply(Modifiers.cut(dir.getClockWise(), top ? .75F : 1F, top ? 1F : .75F))
                .apply(Modifiers.cut(dir.getCounterClockWise(), top ? .75F : 1F, top ? 1F : .75F))
                .apply(Modifiers.rotate(dir.getClockWise().getAxis(), tiltOrigin, tiltAngle, true))
                .apply(Modifiers.rotate(Direction.Axis.Y, yRotOrigin, 45F, true))
                .export(quadMap.get(null));
    }

    private void makePrismSlopeVertical(QuadMap quadMap, QuadModifier modifier)
    {
        float tiltAngle = invAngle ? -PRISM_ANGLE_VERT : PRISM_ANGLE_VERT;
        modifier.apply(Modifiers.cut(dir.getClockWise(), .75F, 1F))
                .apply(Modifiers.cut(dir.getCounterClockWise(), 1F, .75F))
                .apply(Modifiers.setPosition(0F))
                .apply(Modifiers.rotate(dir.getClockWise().getAxis(), tiltOrigin, tiltAngle, true))
                .apply(Modifiers.offset(dir.getOpposite(), .25F))
                .apply(Modifiers.rotate(Direction.Axis.Y, yRotOrigin, 45F, true))
                .export(quadMap.get(null));
    }
}
