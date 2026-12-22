package io.github.xfacthd.framedblocks.client.model.special;

import io.github.xfacthd.framedblocks.api.block.FramedProperties;
import io.github.xfacthd.framedblocks.api.model.standalone.CachingModel;
import io.github.xfacthd.framedblocks.api.model.AbstractFramedBlockModel;
import io.github.xfacthd.framedblocks.common.FBContent;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public final class FramedBannerFlagModel implements CachingModel
{
    private final BlockStateModel[] models = new BlockStateModel[4];

    public FramedBannerFlagModel(Map<BlockState, BlockStateModel> models)
    {
        for (Direction dir : Direction.Plane.HORIZONTAL)
        {
            BlockState state = FBContent.BLOCK_FRAMED_WALL_BANNER.value()
                    .defaultBlockState()
                    .setValue(FramedProperties.FACING_HOR, dir);
            this.models[dir.get2DDataValue()] = models.get(state);
        }
    }

    public BlockStateModel getModel(Direction dir)
    {
        return models[dir.get2DDataValue()];
    }

    @Override
    public void clearCache()
    {
        for (BlockStateModel model : models)
        {
            if (ModelHelper.unwrap(model) instanceof AbstractFramedBlockModel fbModel)
            {
                fbModel.clearCache();
            }
        }
    }
}
