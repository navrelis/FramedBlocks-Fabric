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
     */
    @Nullable
    public static AuxiliaryLightManager get(BlockGetter level, BlockPos pos)
    {
        // TODO N-C5: resolve the per-chunk light store
        return null;
    }

    private AuxLightAccess() { }
}
