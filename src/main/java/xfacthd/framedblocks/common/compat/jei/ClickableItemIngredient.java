package xfacthd.framedblocks.common.compat.jei;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.runtime.IClickableIngredient;
import mezz.jei.api.runtime.IIngredientManager;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/** JEI only provides IClickableIngredientFactory since 1.21 */
record ClickableItemIngredient(ITypedIngredient<ItemStack> typedIngredient, Rect2i area) implements IClickableIngredient<ItemStack>
{
    static Optional<IClickableIngredient<?>> of(IIngredientManager ingredients, ItemStack stack, Rect2i area)
    {
        return ingredients.createTypedIngredient(VanillaTypes.ITEM_STACK, stack)
                .map(ingredient -> new ClickableItemIngredient(ingredient, area));
    }

    @Override
    public ITypedIngredient<ItemStack> getTypedIngredient()
    {
        return typedIngredient;
    }

    @Override
    public Rect2i getArea()
    {
        return area;
    }
}
