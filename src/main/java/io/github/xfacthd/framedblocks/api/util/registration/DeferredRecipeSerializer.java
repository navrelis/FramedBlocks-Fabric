package io.github.xfacthd.framedblocks.api.util.registration;

import io.github.xfacthd.framedblocks.platform.registry.DeferredHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class DeferredRecipeSerializer<T extends Recipe<?>> extends DeferredHolder<RecipeSerializer<?>, RecipeSerializer<T>>
{
    private DeferredRecipeSerializer(ResourceKey<RecipeSerializer<?>> key)
    {
        super(key);
    }



    public static <T extends Recipe<?>> DeferredRecipeSerializer<T> createRecipeSerializer(ResourceLocation name)
    {
        return createRecipeSerializer(ResourceKey.create(Registries.RECIPE_SERIALIZER, name));
    }

    public static <T extends Recipe<?>> DeferredRecipeSerializer<T> createRecipeSerializer(ResourceKey<RecipeSerializer<?>> key)
    {
        return new DeferredRecipeSerializer<>(key);
    }
}
