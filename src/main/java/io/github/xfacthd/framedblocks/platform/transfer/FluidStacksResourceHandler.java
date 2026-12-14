package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;
import net.minecraft.core.NonNullList;

import java.util.Objects;

/**
 * Stand-in for NeoForge's {@code FluidStacksResourceHandler}: a handler backed by a list of {@link FluidStack}s with
 * amounts in millibuckets. This is a leaf handler with the same transaction rules as {@link ItemStacksResourceHandler}:
 * one private snapshot participant per tank, stacks are replaced instead of mutated and
 * {@link #onContentsChanged(int, FluidStack)} is only called from the final commit of the outermost transaction or by
 * {@link #set(int, FluidResource, int)}
 * <p>
 * Owner: N-C3
 */
public class FluidStacksResourceHandler implements ResourceHandler<FluidResource>, ValueIOSerializable
{
    protected final NonNullList<FluidStack> stacks;
    protected final int capacity;
    private final TankParticipant[] participants;

    public FluidStacksResourceHandler(int size, int capacity)
    {
        this.stacks = NonNullList.withSize(size, FluidStack.EMPTY);
        this.capacity = capacity;
        this.participants = new TankParticipant[size];
        for (int i = 0; i < size; i++)
        {
            participants[i] = new TankParticipant(i);
        }
    }

    @Override
    public int size()
    {
        return stacks.size();
    }

    @Override
    public FluidResource getResource(int index)
    {
        return FluidResource.of(stacks.get(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return stacks.get(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        return capacity;
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return true;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, stacks.size());
        if (amount <= 0 || resource.isEmpty() || !isValid(index, resource))
        {
            return 0;
        }

        FluidStack current = stacks.get(index);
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
        int inserted = Math.min(amount, limit - current.getAmount());
        if (inserted <= 0)
        {
            return 0;
        }
        participants[index].touch(transaction.fabric());
        stacks.set(index, current.copyWithAmount(current.getAmount() + inserted));
        return inserted;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        Objects.checkIndex(index, stacks.size());
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }

        FluidStack current = stacks.get(index);
        if (current.isEmpty() || !resource.matches(current))
        {
            return 0;
        }
        int extracted = Math.min(amount, current.getAmount());
        participants[index].touch(transaction.fabric());
        int remaining = current.getAmount() - extracted;
        stacks.set(index, remaining <= 0 ? FluidStack.EMPTY : current.copyWithAmount(remaining));
        return extracted;
    }

    /**
     * Directly sets the content of the given tank, bypassing validation and transactions
     */
    public void set(int index, FluidResource resource, int amount)
    {
        FluidStack prev = stacks.get(index);
        stacks.set(index, resource.toStack(amount));
        onContentsChanged(index, prev);
    }

    /**
     * Called after the content of a tank was changed by {@link #set(int, FluidResource, int)} or by a committed
     * outermost transaction
     * @param previousContents the content of the tank before the change
     */
    protected void onContentsChanged(int index, FluidStack previousContents) { }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag tag = new CompoundTag();
        for (int i = 0; i < stacks.size(); i++)
        {
            tag.store("tank_" + i, FluidStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE), stacks.get(i));
        }
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag)
    {
        for (int i = 0; i < stacks.size(); i++)
        {
            stacks.set(i, tag.read("tank_" + i, FluidStack.OPTIONAL_CODEC, provider.createSerializationContext(NbtOps.INSTANCE)).orElse(FluidStack.EMPTY));
        }
    }

    private final class TankParticipant extends TrackedParticipant<FluidStack>
    {
        private final int index;

        private TankParticipant(int index)
        {
            this.index = index;
        }

        @Override
        FluidStack copyState()
        {
            return stacks.get(index).copy();
        }

        @Override
        void restoreState(FluidStack state)
        {
            stacks.set(index, state);
        }

        @Override
        boolean isSameState(FluidStack first, FluidStack second)
        {
            return first.equals(second);
        }

        @Override
        void onStateChanged(FluidStack previous)
        {
            onContentsChanged(index, previous);
        }
    }
}
