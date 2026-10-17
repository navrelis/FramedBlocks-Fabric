package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stand-in for NeoForge's {@code ItemStacksResourceHandler}: a handler backed by a list of {@link ItemStack}s
 * <p>
 * Owner: N-C3 (transactional {@code insert()}/{@code extract()} are not implemented yet and transfer nothing)
 */
public class ItemStacksResourceHandler implements ResourceHandler<ItemResource>, ValueIOSerializable
{
    protected final NonNullList<ItemStack> stacks;

    public ItemStacksResourceHandler(int size)
    {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public int size()
    {
        return stacks.size();
    }

    @Override
    public ItemResource getResource(int index)
    {
        return ItemResource.of(stacks.get(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return stacks.get(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource)
    {
        return resource.isEmpty() ? getSlotLimit(index) : Math.min(getSlotLimit(index), resource.getMaxStackSize());
    }

    protected int getSlotLimit(int index)
    {
        return 64;
    }

    @Override
    public boolean isValid(int index, ItemResource resource)
    {
        return true;
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }

    /**
     * Directly sets the content of the given slot, bypassing validation and transactions
     */
    public void set(int index, ItemResource resource, int amount)
    {
        ItemStack prev = stacks.get(index);
        stacks.set(index, resource.toStack(amount));
        onContentsChanged(index, prev);
    }

    protected void onContentsChanged(int index, ItemStack previousContents) { }

    @Override
    public void serialize(ValueOutput output)
    {
        ContainerHelper.saveAllItems(output, stacks);
    }

    @Override
    public void deserialize(ValueInput input)
    {
        stacks.clear();
        ContainerHelper.loadAllItems(input, stacks);
    }
}
