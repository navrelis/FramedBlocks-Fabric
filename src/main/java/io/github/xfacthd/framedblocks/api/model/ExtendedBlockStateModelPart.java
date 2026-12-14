package io.github.xfacthd.framedblocks.api.model;


import io.github.xfacthd.framedblocks.platform.model.ModelHelper;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.Direction;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.Predicate;

public interface ExtendedBlockStateModelPart extends BlockStateModelPart
{
    /**
     * Replacement for NeoForge's {@code BlockStateModelPart#ambientOcclusion()}, which is not part of the vanilla interface
     */
    default TriState ambientOcclusion()
    {
        return useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE;
    }

    // Soft-override of an Iris extension to provide the "shader state" to its pipeline
    @Nullable
    BlockState getBlockAppearance();

    /**
     * Fabric Renderer API emission of this part: AO is taken from {@link #ambientOcclusion()}, everything else from the quads
     */
    @Override
    default void emitQuads(QuadEmitter emitter, Predicate<@Nullable Direction> cullTest)
    {
        ModelHelper.emitPart(this, emitter, cullTest);
    }
}
