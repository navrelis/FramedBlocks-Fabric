package xfacthd.framedblocks.client.model.cube;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class FramedRedstoneLampModel extends FramedGlowingCubeModel
{
    public FramedRedstoneLampModel(BlockState state, BakedModel baseModel)
    {
        super(state, baseModel, state.getValue(BlockStateProperties.LIT));
    }
}
