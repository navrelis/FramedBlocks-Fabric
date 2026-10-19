package io.github.xfacthd.framedblocks.platform.light;

import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.Nullable;

/**
 * Implemented on {@link net.minecraft.world.level.chunk.ChunkAccess} by {@code MixinChunkAccess}, delegated to the
 * wrapped chunk by {@code MixinImposterProtoChunk}
 */
@ApiStatus.Internal
public interface AuxLightHolder
{
    /**
     * {@return the store of this chunk or null if it holds no emission}. Safe to call from any thread
     */
    @Nullable
    AuxLightMap framedblocks$getAuxLight();

    /**
     * Replace the store of this chunk. Must only be called by the thread owning the chunk (or while the chunk is not
     * yet visible to any other thread)
     */
    void framedblocks$setAuxLight(@Nullable AuxLightMap lights);

    /**
     * {@return the {@link AuxiliaryLightManager} view of this chunk}
     */
    AuxiliaryLightManager framedblocks$getAuxLightManager();
}
