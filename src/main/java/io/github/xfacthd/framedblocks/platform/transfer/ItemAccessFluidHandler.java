package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

/**
 * Stand-in for NeoForge's {@code ItemAccessFluidHandler}: a single-tank fluid handler (amounts in millibuckets) for
 * items which store their fluid in a data component. Fabric counterpart: {@code SingleVariantItemStorage}
 * <p>
 * The handler has no mutable state of its own and therefore no snapshot participant: the fluid lives in the data
 * component of the accessed stack, so every change is an exchange of the accessed stack for a stack with a modified
 * component (one item extracted and one item inserted through the {@link ItemAccess}, in a nested transaction which is
 * rolled back if either part fails). The {@link ItemAccess} is the leaf whose participants roll the change back or
 * commit it. If the accessed stack holds more than one item, the modified item goes through
 * {@link ItemAccess#insert}, which may move it to another slot or reject it
 * <p>
 * Owner: N-C3
 */
public class ItemAccessFluidHandler implements ResourceHandler<FluidResource>
{
    private final ItemAccess itemAccess;
    private final DataComponentType<SimpleFluidContent> component;
    private final int capacity;

    public ItemAccessFluidHandler(ItemAccess itemAccess, DataComponentType<SimpleFluidContent> component, int capacity)
    {
        this.itemAccess = itemAccess;
        this.component = component;
        this.capacity = capacity;
    }

    private SimpleFluidContent getContent()
    {
        ItemResource item = itemAccess.getResource();
        if (item.isEmpty() || itemAccess.getAmount() <= 0 || !item.has(component))
        {
            return SimpleFluidContent.EMPTY;
        }
        return item.getOrDefault(component, SimpleFluidContent.EMPTY);
    }

    @Override
    public int size()
    {
        return 1;
    }

    @Override
    public FluidResource getResource(int index)
    {
        SimpleFluidContent content = getContent();
        return FluidResource.of(content.copy());
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return getContent().getAmount();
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
        if (index != 0 || amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        ItemResource item = itemAccess.getResource();
        if (item.isEmpty() || itemAccess.getAmount() <= 0 || !item.has(component))
        {
            return 0;
        }

        FluidStack current = item.getOrDefault(component, SimpleFluidContent.EMPTY).copy();
        if (!current.isEmpty() && !resource.matches(current))
        {
            return 0;
        }
        int inserted = Math.min(amount, capacity - current.getAmount());
        if (inserted <= 0)
        {
            return 0;
        }
        FluidStack result = resource.toStack(current.getAmount() + inserted);
        return exchange(item, result, transaction) ? inserted : 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        if (index != 0 || amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        ItemResource item = itemAccess.getResource();
        if (item.isEmpty() || itemAccess.getAmount() <= 0 || !item.has(component))
        {
            return 0;
        }

        FluidStack current = item.getOrDefault(component, SimpleFluidContent.EMPTY).copy();
        if (current.isEmpty() || !resource.matches(current))
        {
            return 0;
        }
        int extracted = Math.min(amount, current.getAmount());
        FluidStack result = extracted >= current.getAmount() ? FluidStack.EMPTY : current.copyWithAmount(current.getAmount() - extracted);
        return exchange(item, result, transaction) ? extracted : 0;
    }

    private boolean exchange(ItemResource item, FluidStack newContent, TransactionContext transaction)
    {
        ItemStack newStack = item.toStack();
        newStack.set(component, SimpleFluidContent.copyOf(newContent));
        ItemResource newItem = ItemResource.of(newStack);

        try (Transaction nested = Transaction.open(transaction))
        {
            if (itemAccess.extract(item, 1, nested) != 1 || itemAccess.insert(newItem, 1, nested) != 1)
            {
                return false;
            }
            nested.commit();
            return true;
        }
    }
}
