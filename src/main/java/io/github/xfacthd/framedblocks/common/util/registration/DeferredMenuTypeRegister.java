package io.github.xfacthd.framedblocks.common.util.registration;

import io.github.xfacthd.framedblocks.api.util.registration.DeferredMenuType;
import io.github.xfacthd.framedblocks.platform.net.IContainerFactory;
import io.github.xfacthd.framedblocks.platform.net.MenuHelper;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import io.github.xfacthd.framedblocks.platform.registry.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class DeferredMenuTypeRegister extends DeferredRegister<MenuType<?>>
{
    private DeferredMenuTypeRegister(String namespace)
    {
        super(Registries.MENU, namespace);
    }

    @Override
    @SuppressWarnings({ "unchecked", "NullableProblems" })
    protected <I extends MenuType<?>> DeferredHolder<MenuType<?>, I> createHolder(
            ResourceKey<? extends Registry<MenuType<?>>> registryKey, ResourceLocation key
    )
    {
        return (DeferredHolder<MenuType<?>, I>) DeferredMenuType.createMenuType(ResourceKey.create(registryKey, key));
    }

    public <T extends AbstractContainerMenu> DeferredMenuType<T> registerSimpleMenuType(
            String name, MenuType.MenuSupplier<T> constructor
    )
    {
        return (DeferredMenuType<T>) register(name, () -> new MenuType<>(constructor, FeatureFlags.DEFAULT_FLAGS));
    }

    public <T extends AbstractContainerMenu> DeferredMenuType<T> registerAdvancedMenuType(
            String name, IContainerFactory<T> constructor
    )
    {
        return (DeferredMenuType<T>) register(name, () -> MenuHelper.createPosMenuType(constructor));
    }

    public static DeferredMenuTypeRegister create(String namespace)
    {
        return new DeferredMenuTypeRegister(namespace);
    }
}
