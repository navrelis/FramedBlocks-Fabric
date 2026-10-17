package io.github.xfacthd.framedblocks.api.model;

import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

public interface ExtendedBlockModelPart extends BlockModelPart
{
    /**
     * Replacement for NeoForge's {@code BlockModelPart#getRenderType(BlockState)}, which is not part of the vanilla interface
     */
    ChunkSectionLayer getRenderType(BlockState state);

    /**
     * Replacement for NeoForge's {@code BlockModelPart#ambientOcclusion()}, which is not part of the vanilla interface
     */
    default TriState ambientOcclusion()
    {
        return useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    // Soft-override of an Iris extension to provide the "shader state" to its pipeline
    @Nullable
    BlockState getBlockAppearance();
}
