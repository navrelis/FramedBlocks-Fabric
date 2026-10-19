package io.github.xfacthd.framedblocks.platform.light;

import net.minecraft.world.level.BlockGetter;
import org.jetbrains.annotations.ApiStatus;

/**
 * Implemented by mixin on {@link BlockGetter}s which copy block states from a level but not its chunks (the client's
 * {@code RenderSectionRegion}), names the level whose chunks hold the stored emissions
 */
@ApiStatus.Internal
public interface AuxLightLevelSource
{
    BlockGetter framedblocks$getAuxLightSource();
}
