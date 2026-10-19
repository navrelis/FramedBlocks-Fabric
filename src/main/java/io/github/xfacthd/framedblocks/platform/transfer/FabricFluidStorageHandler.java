package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.Iterator;

/**
 * Consumes a Fabric {@code Storage<FluidVariant>} (a bucket, a bottle, a tank of another mod, ...) through the
 * {@link ResourceHandler} interface. The wrapper is stateless and has no snapshots of its own: all changes go to the
 * wrapped storage, within the transaction passed to the call.
 * <p>
 * Unit rules: millibuckets are converted to droplets exactly ({@link FluidType#DROPLETS_PER_MB}). The Fabric storage
 * decides how many droplets it moves; every operation is run in a nested transaction which is aborted (the call
 * returns 0) if the moved amount is not a whole multiple of {@link FluidType#DROPLETS_PER_MB}, so a fraction of a
 * millibucket is never created or destroyed. A water bottle (27000 droplets, 333.33 mB) can thus never be drained
 * into a millibucket handler.
 * <p>
 * Shape rules: Fabric storages are not necessarily slotted. The wrapper exposes the views of the storage as tanks, but
 * at least one tank (which then is empty), {@link #isValid(int, FluidResource)} is always true (the storage decides when
 * inserting), blank variants are never exposed ({@link FluidResource#EMPTY} instead) and the index-less
 * {@code insert()}/{@code extract()} go directly to the storage. An indexed insert is forwarded to the storage as is
 * because Fabric has no per-slot insertion
 * <p>
 * Owner: N-C3
 */
public final class FabricFluidStorageHandler implements ResourceHandler<FluidResource>
{
    private final Storage<FluidVariant> storage;

    public FabricFluidStorageHandler(Storage<FluidVariant> storage)
    {
        this.storage = storage;
    }

    /**
     * {@return the wrapped Fabric storage}
     */
    public Storage<FluidVariant> storage()
    {
        return storage;
    }

    @Nullable
    private StorageView<FluidVariant> view(int index)
    {
        if (index >= 0)
        {
            int i = 0;
            for (Iterator<StorageView<FluidVariant>> it = storage.iterator(); it.hasNext(); i++)
            {
                StorageView<FluidVariant> view = it.next();
                if (i == index)
                {
                    return view;
                }
            }
        }
        return null;
    }

    @Override
    public int size()
    {
        int count = 0;
        for (Iterator<StorageView<FluidVariant>> it = storage.iterator(); it.hasNext(); it.next())
        {
            count++;
        }
        return Math.max(1, count);
    }

    @Override
    public FluidResource getResource(int index)
    {
        StorageView<FluidVariant> view = view(index);
        if (view == null || view.isResourceBlank() || view.getAmount() < FluidType.DROPLETS_PER_MB)
        {
            return FluidResource.EMPTY;
        }
        return FluidResource.of(view.getResource());
    }

    @Override
    public long getAmountAsLong(int index)
    {
        StorageView<FluidVariant> view = view(index);
        if (view == null || view.isResourceBlank())
        {
            return 0;
        }
        return view.getAmount() / FluidType.DROPLETS_PER_MB;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource)
    {
        StorageView<FluidVariant> view = view(index);
        if (view == null)
        {
            return 0;
        }
        return view.getCapacity() / FluidType.DROPLETS_PER_MB;
    }

    @Override
    public boolean isValid(int index, FluidResource resource)
    {
        return true;
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        return insert(resource, amount, transaction);
    }

    @Override
    public int insert(FluidResource resource, int amount, TransactionContext transaction)
    {
        if (resource.isEmpty() || amount <= 0)
        {
            return 0;
        }
        try (Transaction nested = transaction.fabric().openNested())
        {
            long inserted = storage.insert(resource.toVariant(), FluidType.toDroplets(amount), nested);
            if (inserted <= 0 || inserted % FluidType.DROPLETS_PER_MB != 0)
            {
                return 0;
            }
            nested.commit();
            return FluidType.toMillibuckets(inserted);
        }
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction)
    {
        if (resource.isEmpty() || amount <= 0)
        {
            return 0;
        }
        StorageView<FluidVariant> view = view(index);
        if (view == null)
        {
            return index == 0 ? extract(resource, amount, transaction) : 0;
        }
        try (Transaction nested = transaction.fabric().openNested())
        {
            long extracted = view.extract(resource.toVariant(), FluidType.toDroplets(amount), nested);
            if (extracted <= 0 || extracted % FluidType.DROPLETS_PER_MB != 0)
            {
                return 0;
            }
            nested.commit();
            return FluidType.toMillibuckets(extracted);
        }
    }

    @Override
    public int extract(FluidResource resource, int amount, TransactionContext transaction)
    {
        if (resource.isEmpty() || amount <= 0)
        {
            return 0;
        }
        try (Transaction nested = transaction.fabric().openNested())
        {
            long extracted = storage.extract(resource.toVariant(), FluidType.toDroplets(amount), nested);
            if (extracted <= 0 || extracted % FluidType.DROPLETS_PER_MB != 0)
            {
                return 0;
            }
            nested.commit();
            return FluidType.toMillibuckets(extracted);
        }
    }

    @Override
    public String toString()
    {
        return "FabricFluidStorageHandler[" + storage + "]";
    }
}
