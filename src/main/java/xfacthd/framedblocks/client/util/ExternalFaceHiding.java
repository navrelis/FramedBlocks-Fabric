package xfacthd.framedblocks.client.util;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import xfacthd.framedblocks.api.block.IFramedBlock;

public final class ExternalFaceHiding
{
    /**
     * {@return whether the face of the given block is hidden by the framed block next to it}
     */
    public static boolean isHidden(BlockGetter level, BlockPos pos, BlockState state, BlockState adjState, Direction face)
    {
        if (!(adjState.getBlock() instanceof IFramedBlock block) || ItemBlockRenderTypes.getChunkRenderType(state) == RenderType.solid())
        {
            return false;
        }
        return block.hidesNeighborFace(level, pos.relative(face), adjState, state, face.getOpposite());
    }

    private ExternalFaceHiding() { }
}
