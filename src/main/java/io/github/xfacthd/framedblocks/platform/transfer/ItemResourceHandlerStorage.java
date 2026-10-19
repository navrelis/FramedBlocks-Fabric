package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.SlottedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;

/**
 * Exposes a {@link ResourceHandler} of items to the Fabric Transfer API. The adapter is stateless: it holds no
 * snapshot participants and no copies of the handler contents, every call is forwarded to the handler through the
 * <em>indexed</em> {@code insert()}/{@code extract()} methods (directly for slot views, through the index-less defaults
 * of {@link ResourceHandler} for the storage itself), so slot restrictions of the handler are always honored. Snapshots
 * and change notifications are the business of the leaf handlers
 * <p>
 * Owner: N-C3
 */
public final class ItemResourceHandlerStorage implements SlottedStorage<ItemVariant>
{
    private final ResourceHandler<ItemResource> handler;

    private ItemResourceHandlerStorage(ResourceHandler<ItemResource> handler)
    {
        this.handler = handler;
    }

    /**
     * {@return the Fabric storage for the given handler}. Wrappers of Fabric storages are unwrapped
     */
    public static Storage<ItemVariant> of(ResourceHandler<ItemResource> handler)
    {
        if (handler instanceof VanillaContainerWrapper wrapper)
        {
            return wrapper.storage();
        }
        return new ItemResourceHandlerStorage(handler);
    }

    private static io.github.xfacthd.framedblocks.platform.transfer.TransactionContext wrap(TransactionContext transaction)
    {
        return io.github.xfacthd.framedblocks.platform.transfer.TransactionContext.of(transaction);
    }

    @Override
    public int getSlotCount()
    {
        return handler.size();
    }

    @Override
    public SingleSlotStorage<ItemVariant> getSlot(int slot)
    {
        Objects.checkIndex(slot, handler.size());
        return new SlotView(slot);
    }

    @Override
    public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
        return handler.insert(ItemResource.of(resource), amount, wrap(transaction));
    }

    @Override
    public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
        return handler.extract(ItemResource.of(resource), amount, wrap(transaction));
    }

    @Override
    public Iterator<StorageView<ItemVariant>> iterator()
    {
        int size = handler.size();
        List<StorageView<ItemVariant>> views = new ArrayList<>(size);
        for (int i = 0; i < size; i++)
        {
            views.add(new SlotView(i));
        }
        return views.iterator();
    }

    @Override
    public String toString()
    {
        return "ItemResourceHandlerStorage[" + handler + "]";
    }

    private final class SlotView implements SingleSlotStorage<ItemVariant>
    {
        private final int slot;

        private SlotView(int slot)
        {
            this.slot = slot;
        }

        @Override
        public long insert(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
            return handler.insert(slot, ItemResource.of(resource), amount, wrap(transaction));
        }

        @Override
        public long extract(ItemVariant resource, long maxAmount, TransactionContext transaction)
        {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
            return handler.extract(slot, ItemResource.of(resource), amount, wrap(transaction));
        }

        @Override
        public boolean isResourceBlank()
        {
            return handler.getAmountAsLong(slot) <= 0 || handler.getResource(slot).isEmpty();
        }

        @Override
        public ItemVariant getResource()
        {
            return isResourceBlank() ? ItemVariant.blank() : handler.getResource(slot).toVariant();
        }

        @Override
        public long getAmount()
        {
            return isResourceBlank() ? 0 : handler.getAmountAsLong(slot);
        }

        @Override
        public long getCapacity()
        {
            return handler.getCapacityAsLong(slot, handler.getResource(slot));
        }

        @Override
        public String toString()
        {
            return "ItemResourceHandlerStorage.Slot[" + slot + "]";
        }
    }
}
