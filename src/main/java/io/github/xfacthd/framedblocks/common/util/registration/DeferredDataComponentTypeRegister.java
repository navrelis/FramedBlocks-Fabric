package io.github.xfacthd.framedblocks.common.util.registration;

import io.github.xfacthd.framedblocks.api.util.registration.DeferredDataComponentType;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import io.github.xfacthd.framedblocks.platform.registry.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;

import java.util.function.UnaryOperator;

public final class DeferredDataComponentTypeRegister extends DeferredRegister.DataComponents
{
    private DeferredDataComponentTypeRegister(String namespace)
    {
        super(Registries.DATA_COMPONENT_TYPE, namespace);
    }

    @Override
    @SuppressWarnings({ "unchecked", "NullableProblems" })
    protected <I extends DataComponentType<?>> DeferredHolder<DataComponentType<?>, I> createHolder(
            ResourceKey<? extends Registry<DataComponentType<?>>> registryKey, ResourceLocation key
    )
    {
        return (DeferredHolder<DataComponentType<?>, I>) DeferredDataComponentType.createDataComponent(ResourceKey.create(registryKey, key));
    }

    @Override
    public <D> DeferredDataComponentType<D> registerComponentType(String name, UnaryOperator<DataComponentType.Builder<D>> builder)
    {
        return (DeferredDataComponentType<D>) super.registerComponentType(name, builder);
    }

    public static DeferredDataComponentTypeRegister create(String namespace)
    {
        return new DeferredDataComponentTypeRegister(namespace);
    }
}
