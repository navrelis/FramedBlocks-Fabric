package io.github.xfacthd.framedblocks.platform.model;

import io.github.xfacthd.framedblocks.api.block.IFramedBlock;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

/**
 * Replacements for the NeoForge rendering hooks {@code IBlockExtension#hidesNeighborFace()} and
 * {@code IBlockExtension#shouldDisplayFluidOverlay()}, called from the render mixins (vanilla
 * {@code ModelBlockRenderer}, Indigo's {@code BlockRenderInfo}, Sodium's {@code FabricBlockAccess},
 * vanilla {@code LiquidBlockRenderer})
 * <p>
 * Owner: N-B1
 */
public final class FaceCullingHooks
{
    private static final BlockState GLASS = Blocks.GLASS.defaultBlockState();

    /**
     * {@return true if the framed block at {@code adjPos} hides the face of the block being rendered which points at it}
     * Only non-solid faces are tested, solid ones are handled by the vanilla occlusion shapes
     *
     * @param level    The level
     * @param state    The block being rendered
     * @param adjState The neighbor the face points at
     * @param adjPos   The position of the neighbor
     * @param face     The face of the rendered block, pointing at the neighbor
     */
    public static boolean hidesNeighborFace(BlockGetter level, BlockState state, BlockState adjState, BlockPos adjPos, Direction face)
    {
        return adjState.getBlock() instanceof IFramedBlock block &&
               ItemBlockRenderTypes.getChunkRenderType(state) != ChunkSectionLayer.SOLID &&
               block.hidesNeighborFace(level, adjPos, adjState, state, face.getOpposite());
    }

    /**
     * {@return true if the given block requests the "water behind glass" overlay texture on the fluid side facing it}
     */
    public static boolean shouldDisplayFluidOverlay(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluid)
    {
        return state.getBlock() instanceof IFramedBlock block && block.shouldDisplayFluidOverlay(state, level, pos, fluid);
    }

    /**
     * {@return the state the vanilla fluid renderer should see at the overlay test} Framed blocks requesting the
     * overlay are presented as glass, which vanilla and Fabric's fluid API treat as transparent
     */
    public static BlockState getFluidOverlayTestState(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluid)
    {
        return shouldDisplayFluidOverlay(state, level, pos, fluid) ? GLASS : state;
    }

    private FaceCullingHooks() { }
}
