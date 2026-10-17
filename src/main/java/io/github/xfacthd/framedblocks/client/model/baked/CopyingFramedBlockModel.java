package io.github.xfacthd.framedblocks.client.model.baked;

import io.github.xfacthd.framedblocks.api.model.AbstractFramedBlockModel;
import io.github.xfacthd.framedblocks.api.model.item.ItemModelInfo;
import io.github.xfacthd.framedblocks.api.model.util.ModelUtils;
import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Supplier;

public final class CopyingFramedBlockModel extends AbstractFramedBlockModel
{
    private final Supplier<BlockStateModel> srcModel;

    public CopyingFramedBlockModel(BlockStateModel baseModel, BlockState srcState)
    {
        super(baseModel, srcState, ItemModelInfo.DEFAULT);
        this.srcModel = ModelUtils.getModelDeferred(srcState);
    }

    @Override
    public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockModelPart> parts)
    {
        ModelHelper.collectParts(srcModel.get(), level, pos, state, random, parts);
    }

    @Override
    public TextureAtlasSprite particleIcon(BlockAndTintGetter level, BlockPos pos, BlockState state)
    {
        return ModelHelper.particleIcon(srcModel.get(), level, pos, state);
    }
}
