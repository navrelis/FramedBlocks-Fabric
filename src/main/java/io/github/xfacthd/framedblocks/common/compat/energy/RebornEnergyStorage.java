package io.github.xfacthd.framedblocks.common.compat.energy;

import io.github.xfacthd.framedblocks.platform.transfer.EnergyHandler;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import team.reborn.energy.api.EnergyStorage;

/**
 * Stateless Team Reborn Energy view of an {@link EnergyHandler}. The handler (a leaf handler) owns the snapshot
 * participant: an aborted transaction restores the energy, the change notification fires on the final commit. The saw
 * only consumes energy, so extraction through this view is never supported
 */
final class RebornEnergyStorage implements EnergyStorage
{
    private final EnergyHandler handler;

    RebornEnergyStorage(EnergyHandler handler)
    {
        this.handler = handler;
    }

    @Override
    public boolean supportsInsertion()
    {
        return true;
    }

    @Override
    public long insert(long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notNegative(maxAmount);
        int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE);
        return handler.insert(amount, io.github.xfacthd.framedblocks.platform.transfer.TransactionContext.of(transaction));
    }

    @Override
    public boolean supportsExtraction()
    {
        return false;
    }

    @Override
    public long extract(long maxAmount, TransactionContext transaction)
    {
        StoragePreconditions.notNegative(maxAmount);
        return 0;
    }

    @Override
    public long getAmount()
    {
        return handler.getAmountAsLong();
    }

    @Override
    public long getCapacity()
    {
        return handler.getCapacityAsLong();
    }
}
