package io.github.xfacthd.framedblocks.common.data.shapes.pane;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;
import java.util.EnumMap;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.shapes.ShapeContainer;
import io.github.xfacthd.framedblocks.api.shapes.ShapeUtils;

public final class WallBoardShapes
{
    public static ShapeContainer generate(List<BlockState> states)
    {
        Map<BlockState, VoxelShape> map = new IdentityHashMap<>(states.size());

        VoxelShape shape = Block.box(0, 0, 0, 16, 16, 1);
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        ShapeUtils.makeHorizontalRotations(shape, Direction.NORTH, shapes);

        for (BlockState state : states)
        {
            Direction dir = state.getValue(FramedProperties.FACING_HOR);
            map.put(state, shapes.get(dir));
        }

        return ShapeContainer.of(map);
    }

    private WallBoardShapes() { }
}
