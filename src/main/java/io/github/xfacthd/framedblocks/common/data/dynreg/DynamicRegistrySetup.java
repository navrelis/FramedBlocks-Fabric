package io.github.xfacthd.framedblocks.common.data.dynreg;

import io.github.xfacthd.framedblocks.api.block.overlay.BlockOverlay;
import io.github.xfacthd.framedblocks.api.util.FramedConstants;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;

public final class DynamicRegistrySetup
{
    public static void init()
    {
        DynamicRegistries.registerSynced(FramedConstants.BLOCK_OVERLAY_REGISTRY_KEY, BlockOverlay.DIRECT_CODEC, BlockOverlay.DIRECT_CODEC);
    }

    private DynamicRegistrySetup() { }
}
