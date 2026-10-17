package io.github.xfacthd.framedblocks.platform.transfer;

import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stand-in for NeoForge's {@code FluidStacksResourceHandler}: a handler backed by a list of {@link FluidStack}s
 * <p>
 * Owner: N-C3 (transactional {@code insert()}/{@code extract()} are not implemented yet and transfer nothing)
 */
public class FluidStacksResourceHandler implements ResourceHandler<FluidResource>, ValueIOSerializable
{
    protected final NonNullList<FluidStack> stacks;
    protected final int capacity;

    public FluidStacksResourceHandler(int size, int capacity)
    {
        this.stacks = NonNullList.withSize(size, FluidStack.EMPTY);
        this.capacity = capacity;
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
        // TODO N-C3
        return 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }

    /**
     * Directly sets the content of the given slot, bypassing validation and transactions
     */
    public void set(int index, FluidResource resource, int amount)
    {
        FluidStack prev = stacks.get(index);
        stacks.set(index, resource.toStack(amount));
        onContentsChanged(index, prev);
    }

    protected void onContentsChanged(int index, FluidStack previousContents) { }

    @Override
    public void serialize(ValueOutput output)
    {
        // TODO N-C3
    }

    @Override
    public void deserialize(ValueInput input)
    {
        // TODO N-C3
    }
}
