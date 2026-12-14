package xfacthd.framedblocks.platform.crafting;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Read-only recipe input. Vanilla's RecipeInput only exists since 1.21, before that recipes take a {@link Container}
 */
public interface RecipeInput extends Container
{
    int size();

    @Override
    default int getContainerSize()
    {
        return size();
    }

    @Override
    default boolean isEmpty()
    {
        for (int i = 0; i < size(); i++)
        {
            if (!getItem(i).isEmpty()) return false;
        }
        return true;
    }

    @Override
    default ItemStack removeItem(int slot, int amount)
    {
        throw new UnsupportedOperationException();
    }

    @Override
    default ItemStack removeItemNoUpdate(int slot)
    {
        throw new UnsupportedOperationException();
    }

    @Override
    default void setItem(int slot, ItemStack stack)
    {
        throw new UnsupportedOperationException();
    }

    @Override
    default void setChanged() { }

    @Override
    default boolean stillValid(Player player)
    {
        return false;
    }

    @Override
    default void clearContent()
    {
        throw new UnsupportedOperationException();
    }
}
