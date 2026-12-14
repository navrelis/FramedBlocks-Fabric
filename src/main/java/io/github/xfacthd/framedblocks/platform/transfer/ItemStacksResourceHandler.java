package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code ItemStacksResourceHandler}: a handler backed by a list of {@link ItemStack}s. This is
 * a leaf handler: every slot owns a private snapshot participant, the stacks are only ever replaced (never mutated in
 * place), an aborted transaction restores the previous stack of every touched slot and
 * {@link #onContentsChanged(int, ItemStack)} is only called from the final commit of the outermost transaction (once
 * per changed slot, with the stack the slot held before the transaction) or by {@link #set(int, ItemResource, int)}
 * <p>
 * Owner: N-C3
 */
public class ItemStacksResourceHandler implements ResourceHandler<ItemResource>, ValueIOSerializable
{
    protected final NonNullList<ItemStack> stacks;
    private final SlotParticipant[] participants;

    public ItemStacksResourceHandler(int size)
    {
        this.stacks = NonNullList.withSize(size, ItemStack.EMPTY);
        this.participants = new SlotParticipant[size];
        for (int i = 0; i < size; i++)
        {
            participants[i] = new SlotParticipant(i);
        }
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
        if (resource.isEmpty())
        {
            return getSlotLimit(index);
        }
        // As in NeoForge, a resource which the slot does not accept has no capacity
        return isValid(index, resource) ? Math.min(getSlotLimit(index), resource.getMaxStackSize()) : 0;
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
        Objects.checkIndex(index, stacks.size());
        if (amount <= 0 || resource.isEmpty() || !isValid(index, resource))
        {
            return 0;
        }

        ItemStack current = stacks.get(index);
        int limit = (int) Math.min(Integer.MAX_VALUE, getCapacityAsLong(index, resource));
        if (current.isEmpty())
        {
            int inserted = Math.min(amount, limit);
            if (inserted <= 0)
            {
                return 0;
            }
            participants[index].touch(transaction.fabric());
            stacks.set(index, resource.toStack(inserted));
            return inserted;
        }

        if (!resource.matches(current))
        {
            return 0;
        }
        int inserted = Math.min(amount, limit - current.getCount());
        if (inserted <= 0)
        {
            return 0;
        }
        participants[index].touch(transaction.fabric());
        stacks.set(index, current.copyWithCount(current.getCount() + inserted));
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, stacks.size());
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }

        ItemStack current = stacks.get(index);
        if (current.isEmpty() || !resource.matches(current))
        {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        participants[index].touch(transaction.fabric());
        int remaining = current.getCount() - extracted;
        stacks.set(index, remaining <= 0 ? ItemStack.EMPTY : current.copyWithCount(remaining));
        return extracted;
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

    /**
     * Called after the content of a slot was changed by {@link #set(int, ItemResource, int)} or by a committed
     * outermost transaction
     * @param previousContents the content of the slot before the change
     */
    protected void onContentsChanged(int index, ItemStack previousContents) { }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag tag = new CompoundTag();
        ContainerHelper.saveAllItems(tag, stacks, provider);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag)
    {
        stacks.clear();
        ContainerHelper.loadAllItems(tag, stacks, provider);
    }

    private final class SlotParticipant extends TrackedParticipant<ItemStack>
    {
        private final int index;

        private SlotParticipant(int index)
        {
            this.index = index;
        }

        @Override
        ItemStack copyState()
        {
            return stacks.get(index).copy();
        }

        @Override
        void restoreState(ItemStack state)
        {
            stacks.set(index, state);
        }

        @Override
        boolean isSameState(ItemStack first, ItemStack second)
        {
            return ItemStack.matches(first, second);
        }

        @Override
        void onStateChanged(ItemStack previous)
        {
            onContentsChanged(index, previous);
        }
    }
}
