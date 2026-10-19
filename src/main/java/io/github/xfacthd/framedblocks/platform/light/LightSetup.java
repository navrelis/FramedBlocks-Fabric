package io.github.xfacthd.framedblocks.platform.light;

import com.mojang.logging.LogUtils;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.slf4j.Logger;

/**
 * Entry point of the light lane, called from {@code FramedBlocks#onInitialize()}
 * <p>
 * Owner: N-C5
 */
public final class LightSetup
{
    private static final Logger LOGGER = LogUtils.getLogger();

    public static void init()
    {
        // The light mixin config is not required: if it could not be applied, framed blocks with a glowing camo
        // simply do not emit light. Make that visible instead of failing silently
        if (!AuxLightHolder.class.isAssignableFrom(ChunkAccess.class))
        {
            LOGGER.error("FramedBlocks light mixins were not applied, framed blocks will not emit the light of their camo");
        }
    }

    private LightSetup() { }
}
