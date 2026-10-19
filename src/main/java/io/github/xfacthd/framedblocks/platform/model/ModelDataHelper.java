package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;

public final class ModelDataHelper
{
    /**
     * {@return the {@link ModelData} provided as render data by the block entity at the given position or
     * {@link ModelData#EMPTY} if there is none} Safe to be called from chunk meshing threads (render section regions
     * return the snapshot taken on the main thread). Server levels always return {@link ModelData#EMPTY} (as NeoForge's
     * {@code getModelData()} does), the block entity render data is never computed on the server
     */
    public static ModelData get(BlockGetter level, BlockPos pos)
    {
        if (level instanceof ServerLevelAccessor || (level instanceof Level realLevel && !realLevel.isClientSide()))
        {
            return ModelData.EMPTY;
        }
        if (level.getBlockEntityRenderData(pos) instanceof ModelData data)
        {
            return data;
        }
        return ModelData.EMPTY;
    }



    private ModelDataHelper() { }
}
