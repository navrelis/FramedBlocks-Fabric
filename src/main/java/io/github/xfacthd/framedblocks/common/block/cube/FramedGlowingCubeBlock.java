package io.github.xfacthd.framedblocks.common.block.cube;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.common.block.FramedBlock;
import io.github.xfacthd.framedblocks.common.data.BlockType;

public class FramedGlowingCubeBlock extends FramedBlock
{
    public FramedGlowingCubeBlock(Properties props)
    {
        super(BlockType.FRAMED_GLOWING_CUBE, props);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder)
    {
        super.createBlockStateDefinition(builder);
    }

    @Override
    public BlockState getItemModelSource()
    {
        return defaultBlockState();
    }

    @Override
    public BlockState getJadeRenderState(BlockState state)
    {
        return state;
    }

    @Override
    public Direction getHorizontalOrientation(BlockState state)
    {
        return null;
    }
}
