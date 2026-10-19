package io.github.xfacthd.framedblocks.platform.model;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import org.jspecify.annotations.Nullable;

/**
 * Implemented by model parts whose render layer does not depend on the block state they are rendered for. Used by
 * {@link ModelHelper#emitPart} to pick the render layer when a part is emitted through
 * {@code FabricBlockModelPart#emitQuads(QuadEmitter, Predicate)}, which has no block state
 * <p>
 * Owner: N-B1
 */
public interface FixedLayerModelPart
{
    /**
     * {@return the render layer of this part or {@code null} to use the layer of the block being rendered}
     */
    @Nullable
    ChunkSectionLayer fixedRenderLayer();
}
