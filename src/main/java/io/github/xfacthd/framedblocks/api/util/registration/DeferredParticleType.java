package io.github.xfacthd.framedblocks.api.util.registration;

import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

public final class DeferredParticleType<T extends ParticleOptions> extends DeferredHolder<ParticleType<?>, ParticleType<T>>
{
    private DeferredParticleType(ResourceKey<ParticleType<?>> key)
    {
        super(key);
    }

    public static <T extends ParticleOptions> DeferredParticleType<T> createParticleType(ResourceLocation name)
    {
        return createParticleType(ResourceKey.create(Registries.PARTICLE_TYPE, name));
    }

    public static <T extends ParticleOptions> DeferredParticleType<T> createParticleType(ResourceKey<ParticleType<?>> key)
    {
        return new DeferredParticleType<>(key);
    }
}
