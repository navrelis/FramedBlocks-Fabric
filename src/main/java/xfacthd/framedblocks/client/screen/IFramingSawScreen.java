package xfacthd.framedblocks.client.screen;

import net.minecraft.world.item.ItemStack;
import xfacthd.framedblocks.platform.crafting.RecipeInput;

public interface IFramingSawScreen
{
    ItemStack getInputStack();

    ItemStack getAdditiveStack(int slot);

    RecipeInput getRecipeInput();
}
