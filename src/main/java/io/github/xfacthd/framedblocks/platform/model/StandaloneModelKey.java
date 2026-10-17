package io.github.xfacthd.framedblocks.platform.model;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;

import java.util.function.Supplier;

/**
 * Stand-in for NeoForge's {@code StandaloneModelKey}, backed by Fabric's {@link ExtraModelKey}
 * <p>
 * Owner: N-B1
 */
public final class StandaloneModelKey<T>
{
    private final ExtraModelKey<T> key;

    public StandaloneModelKey(Supplier<String> name)
    {
        this.key = ExtraModelKey.create(name);
    }

    public ExtraModelKey<T> fabricKey()
    {
        return key;
    }

    @Override
    public String toString()
    {
        return key.toString();
    }
}
