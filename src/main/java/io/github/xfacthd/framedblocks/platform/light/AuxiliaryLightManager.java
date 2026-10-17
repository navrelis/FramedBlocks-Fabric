package io.github.xfacthd.framedblocks.platform.light;

import net.minecraft.core.BlockPos;

/**
 * Stand-in for NeoForge's {@code AuxiliaryLightManager}: stores a light value per position which is consulted by the
 * light engine in addition to the block state's light emission. Obtained through {@link AuxLightAccess}
 * <p>
 * Owner: N-C5
 */
public interface AuxiliaryLightManager
{
    /**
     * Sets the light emission at the given position
     * @return true if the stored value changed
     */
    boolean setLightAt(BlockPos pos, int light);

    /**
     * Removes the light emission stored at the given position
     * @return true if a value was removed
     */
    boolean removeLightAt(BlockPos pos);

    /**
     * {@return the light emission stored at the given position or 0 if there is none}
     */
    int getLightAt(BlockPos pos);
}
