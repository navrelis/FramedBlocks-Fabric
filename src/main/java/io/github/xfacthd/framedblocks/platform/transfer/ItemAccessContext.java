package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import java.util.List;

/**
 * Presents an {@link ItemAccess} as a Fabric {@link ContainerItemContext}, so Fabric item storages (buckets, bottles,
 * ...) can be queried and operated on through an access which is not backed by a Fabric context. Stateless. The access
 * handles overflow itself ({@link ItemAccess#insert} already inserts elsewhere if the accessed stack cannot take the
 * resource), therefore {@link #insertOverflow} never inserts anything and the main slot forwards to the access
 * <p>
 * Owner: N-C3
 */
final class ItemAccessContext implements ContainerItemContext
{
    private final ItemAccess access;
    private final SingleSlotStorage<ItemVariant> mainSlot = new MainSlot();

    ItemAccessContext(ItemAccess access)
    {
        this.access = access;
    }

    /**
     * {@return a Fabric context for the given access}
     */
    static ContainerItemContext of(ItemAccess access)
    {
        if (access instanceof ContextItemAccess contextAccess)
        {
            return contextAccess.context();
        }
        return new ItemAccessContext(access);
    }

    ItemAccess access()
    {
        return access;
    }

    private static io.github.xfacthd.framedblocks.platform.transfer.TransactionContext wrap(TransactionContext transaction)
    {
        return io.github.xfacthd.framedblocks.platform.transfer.TransactionContext.of(transaction);
    }

    @Override
    public SingleSlotStorage<ItemVariant> getMainSlot()
    {
        return mainSlot;
    }

    @Override
    public long insertOverflow(ItemVariant itemVariant, long maxAmount, TransactionContext transactionContext)
    {
        return 0;
    }

    @Override
    public List<SingleSlotStorage<ItemVariant>> getAdditionalSlots()
    {
        return List.of();
    }

    private final class MainSlot implements SingleSlotStorage<ItemVariant>
    {
        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return access.insert(ItemResource.of(resource), (int) Math.min(maxAmount, Integer.MAX_VALUE), wrap(transaction));
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            return access.extract(ItemResource.of(resource), (int) Math.min(maxAmount, Integer.MAX_VALUE), wrap(transaction));
        }

        @Override
        public boolean isResourceBlank()
        {
            return access.getResource().isEmpty() || access.getAmount() <= 0;
        }

        @Override
        public ItemVariant getResource()
        {
            return isResourceBlank() ? ItemVariant.blank() : access.getResource().toVariant();
        }

        @Override
        public long getAmount()
        {
            return isResourceBlank() ? 0 : access.getAmount();
        }

        @Override
        public long getCapacity()
        {
            ItemResource resource = access.getResource();
            return resource.isEmpty() ? 64 : resource.getMaxStackSize();
        }
    }
}
