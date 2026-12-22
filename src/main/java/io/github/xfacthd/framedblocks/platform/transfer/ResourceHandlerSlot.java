package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Stand-in for NeoForge's {@code ResourceHandlerSlot}: a menu slot backed by a slot of a {@link ResourceHandler}.
 * <p>
 * Vanilla menu code (shift-click via {@code moveItemStackTo()}, {@code safeInsert()}, ...) modifies the stack returned
 * by {@link #getItem()} in place and relies on that modification reaching the container, either by aliasing or by a
 * following {@link #setChanged()}. The handler hands out copies, so this slot caches the stack it returned and
 * {@link #setChanged()} writes the cached stack back through the {@link IndexModifier} if it was modified. Writes made
 * through {@link #set(ItemStack)} and {@link #remove(int)} refresh the cache; a cache which no longer matches the handler
 * (the handler was changed from elsewhere) is dropped on the next {@link #getItem()}
 * <p>
 * Owner: N-C3
 */
public class ResourceHandlerSlot extends Slot
{
    private static final Container EMPTY_CONTAINER = new SimpleContainer(0);

    private final ResourceHandler<ItemResource> handler;
    private final IndexModifier<ItemResource> indexModifier;
    private final int index;
    private ItemStack cachedStack = ItemStack.EMPTY;
    private ItemResource cachedResource = ItemResource.EMPTY;
    private int cachedAmount = 0;

    public ResourceHandlerSlot(ResourceHandler<ItemResource> handler, IndexModifier<ItemResource> indexModifier, int index, int x, int y, Slot.Section section)
    {
        super(EMPTY_CONTAINER, index, x, y, section);
        this.handler = handler;
        this.indexModifier = indexModifier;
        this.index = index;
    }

    @Override
    public ItemStack getItem()
    {
        ItemResource resource = handler.getResource(index);
        int amount = handler.getAmountAsInt(index);
        if (amount <= 0 || resource.isEmpty())
        {
            resource = ItemResource.EMPTY;
            amount = 0;
        }
        if (amount != cachedAmount || !resource.equals(cachedResource))
        {
            cachedResource = resource;
            cachedAmount = amount;
            cachedStack = resource.toStack(amount);
        }
        return cachedStack;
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
        refreshCache();
        super.setChanged();
    }

    public void initialize(ItemStack stack)
    {
        set(stack);
    }

    /**
     * Writes the stack returned by {@link #getItem()} back to the handler if it was modified in place
     */
    @Override
    public void setChanged()
    {
        ItemResource resource = ItemResource.of(cachedStack);
        int amount = cachedStack.isEmpty() ? 0 : cachedStack.getCount();
        if (amount != cachedAmount || !resource.equals(cachedResource))
        {
            indexModifier.set(index, resource, amount);
            refreshCache();
        }
        super.setChanged();
    }

    private void refreshCache()
    {
        // Re-reads the handler, the next getItem() returns a fresh stack which is in sync with the handler
        cachedResource = ItemResource.EMPTY;
        cachedAmount = 0;
        cachedStack = ItemStack.EMPTY;
        getItem();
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
        refreshCache();
        super.setChanged();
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
