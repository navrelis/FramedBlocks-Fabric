package io.github.xfacthd.framedblocks.common.capability.item;

import io.github.xfacthd.framedblocks.platform.transfer.ItemStacksResourceHandler;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

public class RecipeInputItemResourceHandler extends ItemStacksResourceHandler implements RecipeInput
{
    public RecipeInputItemResourceHandler(int slots)
    {
        super(slots);
    }

    @Override
    public ItemStack getItem(int slot)
    {
        return getResource(slot).toStack(getAmountAsInt(slot));
    }
}
