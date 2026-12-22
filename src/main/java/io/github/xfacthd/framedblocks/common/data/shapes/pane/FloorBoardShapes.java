package io.github.xfacthd.framedblocks.common.data.shapes.pane;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.shapes.ShapeContainer;

public final class FloorBoardShapes
{
    public static ShapeContainer generate(List<BlockState> states)
    {
        VoxelShape shapeBottom = Block.box(0, 0, 0, 16, 1, 16);
        VoxelShape shapeTop = Block.box(0, 15, 0, 16, 16, 16);

        Map<BlockState, VoxelShape> map = new IdentityHashMap<>(states.size());

        for (BlockState state : states)
        {
            boolean top = state.getValue(FramedProperties.TOP);
            map.put(state, top ? shapeTop : shapeBottom);
        }

        return ShapeContainer.of(map);
    }

    private FloorBoardShapes() { }
}
