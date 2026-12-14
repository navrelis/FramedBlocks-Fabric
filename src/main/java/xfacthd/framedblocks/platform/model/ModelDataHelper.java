package xfacthd.framedblocks.platform.model;

import org.jetbrains.annotations.Nullable;
import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachmentBlockEntity;
import net.fabricmc.fabric.api.rendering.data.v1.RenderAttachedBlockView;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;

public final class ModelDataHelper
{
    /**
     * {@return the {@link ModelData} provided as render data by the block entity at the given position or
     * {@link ModelData#EMPTY} if there is none} Safe to be called from chunk meshing threads
     */
    public static ModelData get(BlockGetter level, BlockPos pos)
    {
        if (getRenderAttachment(level, pos) instanceof ModelData data)
        {
            return data;
        }
        return ModelData.EMPTY;
    }

    @Nullable
    private static Object getRenderAttachment(BlockGetter level, BlockPos pos)
    {
        if (level instanceof RenderAttachedBlockView view)
        {
            return view.getBlockEntityRenderAttachment(pos);
        }
        return level.getBlockEntity(pos) instanceof RenderAttachmentBlockEntity be ? be.getRenderAttachmentData() : null;
    }



    private ModelDataHelper() { }
}
