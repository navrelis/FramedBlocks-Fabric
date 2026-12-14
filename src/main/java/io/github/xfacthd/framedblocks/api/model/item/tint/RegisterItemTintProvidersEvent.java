package io.github.xfacthd.framedblocks.api.model.item.tint;

import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.BiConsumer;

public final class RegisterItemTintProvidersEvent
{
    private final BiConsumer<ResourceLocation, DynamicItemTintProvider> registrar;

    @ApiStatus.Internal
    public RegisterItemTintProvidersEvent(BiConsumer<ResourceLocation, DynamicItemTintProvider> registrar)
    {
        this.registrar = registrar;
    }

    public void register(ResourceLocation id, DynamicItemTintProvider tintProvider)
    {
        registrar.accept(id, tintProvider);
    }
}
