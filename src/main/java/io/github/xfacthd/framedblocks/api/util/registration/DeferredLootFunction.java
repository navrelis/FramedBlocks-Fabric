package io.github.xfacthd.framedblocks.api.util.registration;

import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;

public final class DeferredLootFunction<T extends LootItemFunction> extends DeferredHolder<LootItemFunctionType<?>, LootItemFunctionType<T>>
{
    private DeferredLootFunction(ResourceKey<LootItemFunctionType<?>> key)
    {
        super(key);
    }

    public static <T extends LootItemFunction> DeferredLootFunction<T> createLootFunction(ResourceLocation name)
    {
        return createLootFunction(ResourceKey.create(Registries.LOOT_FUNCTION_TYPE, name));
    }

    public static <T extends LootItemFunction> DeferredLootFunction<T> createLootFunction(ResourceKey<LootItemFunctionType<?>> key)
    {
        return new DeferredLootFunction<>(key);
    }
}
