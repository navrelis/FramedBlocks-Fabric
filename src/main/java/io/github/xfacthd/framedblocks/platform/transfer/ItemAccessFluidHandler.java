package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.core.component.DataComponentType;

/**
 * Stand-in for NeoForge's {@code ItemAccessFluidHandler}: a single-tank fluid handler for items which store their
 * fluid in a data component. Fabric counterpart: {@code SingleVariantItemStorage}
 * <p>
 * Owner: N-C3 (transactional {@code insert()}/{@code extract()} are not implemented yet and transfer nothing)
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
        return itemAccess.getResource().toStack().getOrDefault(component, SimpleFluidContent.EMPTY);
    }

    @Override
    public int size()
    {
        return 1;
    }

    @Override
    public FluidResource getResource(int index)
    {
        return FluidResource.of(getContent().getFluid());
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
        // TODO N-C3
        return 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }
}
