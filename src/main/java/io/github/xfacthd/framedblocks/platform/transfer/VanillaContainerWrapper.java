package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.world.Container;

/**
 * Stand-in for NeoForge's {@code VanillaContainerWrapper}: exposes a vanilla {@link Container} as a {@link ResourceHandler}.
 * Fabric counterpart: {@code InventoryStorage}
 * <p>
 * Owner: N-C3 (transactional {@code insert()}/{@code extract()} are not implemented yet and transfer nothing)
 */
public final class VanillaContainerWrapper implements ResourceHandler<ItemResource>
{
    private final Container container;

    private VanillaContainerWrapper(Container container)
    {
        this.container = container;
    }

    public static VanillaContainerWrapper of(Container container)
    {
        return new VanillaContainerWrapper(container);
    }

    @Override
    public int size()
    {
        return container.getContainerSize();
    }

    @Override
    public ItemResource getResource(int index)
    {
        return ItemResource.of(container.getItem(index));
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return container.getItem(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource)
    {
        return Math.min(container.getMaxStackSize(), resource.isEmpty() ? 64 : resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource)
    {
        return container.canPlaceItem(index, resource.toStack());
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
}
