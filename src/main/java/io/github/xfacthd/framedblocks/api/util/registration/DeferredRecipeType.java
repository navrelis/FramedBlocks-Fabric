package io.github.xfacthd.framedblocks.api.util.registration;

import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;

public final class DeferredRecipeType<T extends Recipe<?>> extends DeferredHolder<RecipeType<?>, RecipeType<T>>
{
    private DeferredRecipeType(ResourceKey<RecipeType<?>> key)
    {
        super(key);
    }



    public static <T extends Recipe<?>> DeferredRecipeType<T> createRecipeType(ResourceLocation name)
    {
        return createRecipeType(ResourceKey.create(Registries.RECIPE_TYPE, name));
    }

    public static <T extends Recipe<?>> DeferredRecipeType<T> createRecipeType(ResourceKey<RecipeType<?>> key)
    {
        return new DeferredRecipeType<>(key);
    }
}
