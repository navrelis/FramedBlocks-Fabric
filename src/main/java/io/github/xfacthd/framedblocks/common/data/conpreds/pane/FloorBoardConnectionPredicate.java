package io.github.xfacthd.framedblocks.common.data.conpreds.pane;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.predicate.contex.ConnectionPredicate;
import io.github.xfacthd.framedblocks.api.util.DirUtils;

public final class FloorBoardConnectionPredicate implements ConnectionPredicate
{
    @Override
    public boolean canConnectFullEdge(BlockState state, Direction side, @Nullable Direction edge)
    {
        Direction dir = state.getValue(FramedProperties.TOP) ? Direction.UP : Direction.DOWN;
        if (side == dir)
        {
            return true;
        }
        return !DirUtils.isY(side) && edge == dir;
    }

    @Override
    public boolean canConnectDetailed(BlockState state, Direction side, Direction edge)
    {
        Direction dir = state.getValue(FramedProperties.TOP) ? Direction.DOWN : Direction.UP;
        if (side == dir)
        {
            return true;
        }
        return !DirUtils.isY(side) && edge.getAxis() != dir.getAxis();
    }
}
