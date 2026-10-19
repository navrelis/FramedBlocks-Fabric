package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Exposes a {@link ResourceHandler} of fluids (amounts in millibuckets) to the Fabric Transfer API (amounts in
 * droplets, {@link FluidType#DROPLETS_PER_MB} per millibucket). The adapter is stateless, snapshots and change
 * notifications are the business of the leaf handler. Amounts are floored to whole millibuckets on the way in, so the
 * adapter never accepts or hands out a fraction of a millibucket and the returned droplet amounts are always whole
 * multiples of {@link FluidType#DROPLETS_PER_MB}
 * <p>
 * Owner: N-C3
 */
public final class FluidResourceHandlerStorage implements Storage<FluidVariant>
{
    private final ResourceHandler<FluidResource> handler;

    private FluidResourceHandlerStorage(ResourceHandler<FluidResource> handler)
    {
        this.handler = handler;
    }

    /**
     * {@return the Fabric storage for the given handler}. Wrappers of Fabric storages are unwrapped
     */
    @Nullable
    public static Storage<FluidVariant> of(@Nullable ResourceHandler<FluidResource> handler)
    {
        if (handler == null)
        {
            return null;
        }
        if (handler instanceof FabricFluidStorageHandler wrapper)
        {
            return wrapper.storage();
        }
        return new FluidResourceHandlerStorage(handler);
    }

    private static io.github.xfacthd.framedblocks.platform.transfer.TransactionContext wrap(TransactionContext transaction)
    {
        return io.github.xfacthd.framedblocks.platform.transfer.TransactionContext.of(transaction);
    }

    @Override
    public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = FluidType.toMillibuckets(maxAmount);
        if (amount <= 0)
        {
            return 0;
        }
        return FluidType.toDroplets(handler.insert(FluidResource.of(resource), amount, wrap(transaction)));
    }

    @Override
    public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notBlankNotNegative(resource, maxAmount);
        int amount = FluidType.toMillibuckets(maxAmount);
        if (amount <= 0)
        {
            return 0;
        }
        return FluidType.toDroplets(handler.extract(FluidResource.of(resource), amount, wrap(transaction)));
    }

    @Override
    public Iterator<StorageView<FluidVariant>> iterator()
    {
        int size = handler.size();
        List<StorageView<FluidVariant>> views = new ArrayList<>(size);
        for (int i = 0; i < size; i++)
        {
            views.add(new TankView(i));
        }
        return views.iterator();
    }

    @Override
    public String toString()
    {
        return "FluidResourceHandlerStorage[" + handler + "]";
    }

    private final class TankView implements StorageView<FluidVariant>
    {
        private final int tank;

        private TankView(int tank)
        {
            this.tank = tank;
        }

        @Override
        public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction)
        {
            StoragePreconditions.notBlankNotNegative(resource, maxAmount);
            int amount = FluidType.toMillibuckets(maxAmount);
            if (amount <= 0)
            {
                return 0;
            }
            return FluidType.toDroplets(handler.extract(tank, FluidResource.of(resource), amount, wrap(transaction)));
        }

        @Override
        public boolean isResourceBlank()
        {
            return handler.getAmountAsLong(tank) <= 0 || handler.getResource(tank).isEmpty();
        }

        @Override
        public FluidVariant getResource()
        {
            return isResourceBlank() ? FluidVariant.blank() : handler.getResource(tank).toVariant();
        }

        @Override
        public long getAmount()
        {
            return isResourceBlank() ? 0 : FluidType.toDroplets((int) Math.min(Integer.MAX_VALUE, handler.getAmountAsLong(tank)));
        }

        @Override
        public long getCapacity()
        {
            long capacity = handler.getCapacityAsLong(tank, handler.getResource(tank));
            return FluidType.toDroplets((int) Math.min(Integer.MAX_VALUE, capacity));
        }
    }
}
