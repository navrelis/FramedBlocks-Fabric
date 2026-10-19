package io.github.xfacthd.framedblocks.platform.light;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import org.jspecify.annotations.Nullable;

/**
 * Replacement for NeoForge's {@code LevelReader#getAuxLightManager(BlockPos)}
 * <p>
 * Owner: N-C5
 */
public final class AuxLightAccess
{
    /**
     * {@return the {@link AuxiliaryLightManager} responsible for the given position or null if there is none, i.e.
     * if the chunk is not loaded}
     * <p>
     * Resolves chunks ({@code ChunkAccess}, as passed by the light engine) directly, a {@code Level} through its
     * loaded chunks without blocking (on the server only from the server thread), any other {@code LevelReader}
     * through {@code getChunk(x, z, EMPTY, false)} and the client's section render regions through their level.
     * Reading through the returned manager is safe on any thread, writing must happen on the thread owning the level
     * and is only accepted for full chunks
     */
    @Nullable
    public static AuxiliaryLightManager get(BlockGetter level, BlockPos pos)
    {
        return AuxLight.getManager(level, pos);
    }

    private AuxLightAccess() { }
}
