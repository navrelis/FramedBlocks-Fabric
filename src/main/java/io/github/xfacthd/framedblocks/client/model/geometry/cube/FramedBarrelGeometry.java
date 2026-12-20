package io.github.xfacthd.framedblocks.client.model.geometry.cube;

import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import io.github.xfacthd.framedblocks.api.model.data.FramedBlockData;
import io.github.xfacthd.framedblocks.api.model.data.QuadMapBuilder;
import io.github.xfacthd.framedblocks.api.model.geometry.Geometry;
import io.github.xfacthd.framedblocks.api.model.quad.Modifiers;
import io.github.xfacthd.framedblocks.api.model.quad.QuadModifier;
import io.github.xfacthd.framedblocks.api.model.wrapping.GeometryFactory;

import org.jspecify.annotations.Nullable;

public class FramedBarrelGeometry extends Geometry
{
    private static final float RIM = 1F / 16F;
    private static final float INNER = 1F - RIM;

    private final Direction facing;
    private final Direction.Axis axisA;
    private final Direction.Axis axisB;

    public FramedBarrelGeometry(GeometryFactory.Context ctx)
    {
        this.facing = ctx.state().getValue(BlockStateProperties.FACING);
        this.axisA = facing.getAxis() == Direction.Axis.X ? Direction.Axis.Y : Direction.Axis.X;
        this.axisB = facing.getAxis() == Direction.Axis.Z ? Direction.Axis.Y : Direction.Axis.Z;
    }

    @Override
    public void transformQuad(QuadMapBuilder quadMap, BakedQuad quad, FramedBlockData blockData, @Nullable Object cacheKeyUserData)
    {
        Direction quadDir = quad.direction();
        if (quadDir == facing)
        {
            makeRim(quadMap, quad, quadDir);

            QuadModifier.of(quad)
                    .apply(cutBothEdges(axisA))
                    .apply(cutBothEdges(axisB))
                    .apply(Modifiers.setPosition(INNER))
                    .export(quadMap, null);
        }
        else if (quadDir != facing.getOpposite())
        {
            // The side walls of the recess are made from the quad on the opposite side of the block
            Direction.Axis wallAxis = quadDir.getAxis() == axisA ? axisB : axisA;

            QuadModifier.of(quad)
                    .apply(Modifiers.cut(facing.getOpposite(), RIM))
                    .apply(cutBothEdges(wallAxis))
                    .apply(Modifiers.setPosition(RIM))
                    .export(quadMap, null);
        }
    }

    private void makeRim(QuadMapBuilder quadMap, BakedQuad quad, Direction face)
    {
        QuadModifier.of(quad)
                .apply(Modifiers.cut(positive(axisA), RIM))
                .export(quadMap, face);
        QuadModifier.of(quad)
                .apply(Modifiers.cut(negative(axisA), RIM))
                .export(quadMap, face);
        QuadModifier.of(quad)
                .apply(Modifiers.cut(positive(axisB), RIM))
                .apply(cutBothEdges(axisA))
                .export(quadMap, face);
        QuadModifier.of(quad)
                .apply(Modifiers.cut(negative(axisB), RIM))
                .apply(cutBothEdges(axisA))
                .export(quadMap, face);
    }

    /**
     * Cuts the quad down to the area between the rims on both sides of the given axis
     */
    private static QuadModifier.Modifier cutBothEdges(Direction.Axis axis)
    {
        QuadModifier.Modifier cutPos = Modifiers.cut(positive(axis), INNER);
        QuadModifier.Modifier cutNeg = Modifiers.cut(negative(axis), INNER);
        return data -> cutPos.accept(data) && cutNeg.accept(data);
    }

    private static Direction positive(Direction.Axis axis)
    {
        return Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
    }

    private static Direction negative(Direction.Axis axis)
    {
        return Direction.fromAxisAndDirection(axis, Direction.AxisDirection.NEGATIVE);
    }

    @Override
    public boolean transformAllQuads()
    {
        return true;
    }
}
