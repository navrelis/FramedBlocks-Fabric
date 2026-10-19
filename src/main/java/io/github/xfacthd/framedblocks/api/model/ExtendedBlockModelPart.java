package io.github.xfacthd.framedblocks.api.model;

import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.model.BlockModelPart;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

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

    /**
     * Fabric Renderer API emission of this part without block state context: the render layer is taken from
     * {@link io.github.xfacthd.framedblocks.platform.model.FixedLayerModelPart} if implemented (else the layer of
     * the block being rendered), AO from {@link #ambientOcclusion()}. Model-level emission
     * ({@link io.github.xfacthd.framedblocks.platform.model.DelegateBlockStateModel}) uses
     * {@link #getRenderType(BlockState)} instead
     */
    @Override
    default void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        ModelHelper.emitPart(this, null, emitter, cullTest);
    }
}
