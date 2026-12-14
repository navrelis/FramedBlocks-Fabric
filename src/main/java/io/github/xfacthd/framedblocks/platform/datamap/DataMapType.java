package io.github.xfacthd.framedblocks.platform.datamap;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Stand-in for NeoForge's {@code DataMapType}: describes a data map which attaches a value to entries of a registry
 * and is loaded from {@code data/<namespace>/data_maps/<registry>/<name>.json} using NeoForge's file format
 * <p>
 * Owner: N-C2
 */
public final class DataMapType<R, T>
{
    private final ResourceLocation id;
    private final ResourceKey<? extends Registry<R>> registryKey;
    private final Codec<T> codec;
    @Nullable
    private final Codec<T> networkCodec;
    private final boolean mandatorySync;

    private DataMapType(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec, boolean mandatorySync)
    {
        this.id = id;
        this.registryKey = registryKey;
        this.codec = codec;
        this.networkCodec = networkCodec;
        this.mandatorySync = mandatorySync;
    }

    public ResourceLocation id()
    {
        return id;
    }

    public ResourceKey<? extends Registry<R>> registryKey()
    {
        return registryKey;
    }

    public Codec<T> codec()
    {
        return codec;
    }

    /**
     * {@return the codec used to sync the map to clients or null if the map is not synced}
     */
    @Nullable
    public Codec<T> networkCodec()
    {
        return networkCodec;
    }

    public boolean isMandatorySync()
    {
        return mandatorySync;
    }

    public static <R, T> Builder<R, T> builder(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec)
    {
        return new Builder<>(id, registryKey, codec);
    }

    public static final class Builder<R, T>
    {
        private final ResourceLocation id;
        private final ResourceKey<? extends Registry<R>> registryKey;
        private final Codec<T> codec;
        @Nullable
        private Codec<T> networkCodec = null;
        private boolean mandatorySync = false;

        private Builder(ResourceLocation id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec)
        {
            this.id = id;
            this.registryKey = registryKey;
            this.codec = codec;
        }

        public Builder<R, T> synced(Codec<T> networkCodec, boolean mandatory)
        {
            this.networkCodec = networkCodec;
            this.mandatorySync = mandatory;
            return this;
        }

        public DataMapType<R, T> build()
        {
            return new DataMapType<>(id, registryKey, codec, networkCodec, mandatorySync);
        }
    }
}
