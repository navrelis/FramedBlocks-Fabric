package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Stand-in for NeoForge's {@code ResourceHandlerSlot}: a menu slot backed by a slot of a {@link ResourceHandler}
 * <p>
 * Owner: N-C3
 */
public class ResourceHandlerSlot extends Slot
{
    private static final Container EMPTY_CONTAINER = new SimpleContainer(0);

    private final ResourceHandler<ItemResource> handler;
    private final IndexModifier<ItemResource> indexModifier;
    private final int index;

    public ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> indexModifier, int index, int x, int y)
    {
        super(EMPTY_CONTAINER, index, x, y);
        this.handler = handler;
        this.indexModifier = indexModifier;
        this.index = index;
    }

    @Override
    public ItemStack getItem()
    {
        return handler.getResource(index).toStack(handler.getAmountAsInt(index));
    }

    @Override
    public boolean hasItem()
    {
        return handler.getAmountAsLong(index) > 0 && !handler.getResource(index).isEmpty();
    }

    @Override
    public void set(ItemStack stack)
    {
        indexModifier.set(index, ItemResource.of(stack), stack.isEmpty() ? 0 : stack.getCount());
        setChanged();
    }

    public void initialize(ItemStack stack)
    {
        set(stack);
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return !stack.isEmpty() && handler.isValid(index, ItemResource.of(stack));
    }

    @Override
    public boolean mayPickup(Player player)
    {
        return hasItem();
    }

    @Override
    public ItemStack remove(int amount)
    {
        ItemStack current = getItem();
        int taken = Math.min(amount, current.getCount());
        if (taken <= 0)
        {
            return ItemStack.EMPTY;
        }

        ItemStack result = current.copyWithCount(taken);
        indexModifier.set(index, ItemResource.of(current), current.getCount() - taken);
        setChanged();
        return result;
    }

    @Override
    public int getMaxStackSize()
    {
        return handler.getCapacityAsInt(index, ItemResource.EMPTY);
    }

    @Override
    public int getMaxStackSize(ItemStack stack)
    {
        return handler.getCapacityAsInt(index, ItemResource.of(stack));
    }

    public boolean isSameInventory(Slot other)
    {
        return other instanceof ResourceHandlerSlot slot && slot.handler == handler;
    }
}
