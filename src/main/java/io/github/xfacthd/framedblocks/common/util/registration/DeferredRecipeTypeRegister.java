package io.github.xfacthd.framedblocks.common.util.registration;

import io.github.xfacthd.framedblocks.api.util.registration.DeferredRecipeType;
import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import io.github.xfacthd.framedblocks.platform.registry.DeferredRegister;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public final class DeferredRecipeTypeRegister extends DeferredRegister<RecipeType<?>>
{
    private DeferredRecipeTypeRegister(String namespace)
    {
        super(Registries.RECIPE_TYPE, namespace);
    }

    @Override
    @SuppressWarnings({ "unchecked", "NullableProblems" })
    protected <I extends RecipeType<?>> DeferredHolder<RecipeType<?>, I> createHolder(
            ResourceKey<? extends Registry<RecipeType<?>>> registryKey, ResourceLocation key
    )
    {
        return (DeferredHolder<RecipeType<?>, I>) DeferredRecipeType.createRecipeType(ResourceKey.create(registryKey, key));
    }

    public <R extends Recipe<?>> DeferredRecipeType<R> registerRecipeType(String name)
    {
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath(getNamespace(), name);
        Holder<RecipeType<?>> holder = register(name, () -> new RecipeType<R>()
        {
            @Override
            public String toString()
            {
                return location.toString();
            }
        });
        return (DeferredRecipeType<R>) holder;
    }

    public static DeferredRecipeTypeRegister create(String namespace)
    {
        return new DeferredRecipeTypeRegister(namespace);
    }
}
