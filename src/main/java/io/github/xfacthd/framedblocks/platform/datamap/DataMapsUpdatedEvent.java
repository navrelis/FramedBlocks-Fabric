package io.github.xfacthd.framedblocks.platform.datamap;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Stand-in for NeoForge's {@code DataMapsUpdatedEvent}: fired on both sides when the data maps of a registry were
 * (re)loaded or received from the server
 * <p>
 * Owner: N-C2
 */
public final class DataMapsUpdatedEvent
{
    private final ResourceKey<? extends Registry<?>> registryKey;

    public DataMapsUpdatedEvent(ResourceKey<? extends Registry<?>> registryKey)
    {
        this.registryKey = registryKey;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey()
    {
        return registryKey;
    }
}
