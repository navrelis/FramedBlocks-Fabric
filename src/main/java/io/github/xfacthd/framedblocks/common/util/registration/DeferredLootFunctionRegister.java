package io.github.xfacthd.framedblocks.common.util.registration;

import com.mojang.serialization.MapCodec;
import io.github.xfacthd.framedblocks.api.util.registration.DeferredLootFunction;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import io.github.xfacthd.framedblocks.platform.registry.DeferredRegister;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public final class DeferredLootFunctionRegister extends DeferredRegister<LootItemFunctionType<?>>
{
    private DeferredLootFunctionRegister(String namespace)
    {
        super(Registries.LOOT_FUNCTION_TYPE, namespace);
    }

    @Override
    @SuppressWarnings({ "unchecked", "NullableProblems" })
    protected <I extends LootItemFunctionType<?>> DeferredHolder<LootItemFunctionType<?>, I> createHolder(
            ResourceKey<? extends Registry<LootItemFunctionType<?>>> registryKey, ResourceLocation key
    )
    {
        return (DeferredHolder<LootItemFunctionType<?>, I>) DeferredLootFunction.createLootFunction(ResourceKey.create(registryKey, key));
    }

    public <T extends LootItemFunction> DeferredLootFunction<T> registerLootFunction(String name, MapCodec<T> codec)
    {
        return (DeferredLootFunction<T>) register(name, () -> new LootItemFunctionType<>(codec));
    }

    public static DeferredLootFunctionRegister create(String namespace)
    {
        return new DeferredLootFunctionRegister(namespace);
    }
}
