package io.github.xfacthd.framedblocks.common.capability.energy;

import io.github.xfacthd.framedblocks.platform.transfer.SimpleEnergyHandler;

public class EntityAwareEnergyHandler extends SimpleEnergyHandler
{
    private final Runnable changeNotifier;

    public EntityAwareEnergyHandler(int capacity, int maxReceive, int maxExtract, Runnable changeNotifier)
    {
        super(capacity, maxReceive, maxExtract);
        this.changeNotifier = changeNotifier;
    }

    /**
     * Consumes energy for the work of the block entity itself. Bypasses the transaction machinery and the extraction
     * limit, notifies immediately. Must not be called while a transfer transaction is open
     */
    public void extractEnergyInternal(int maxExtract)
    {
        int prevEnergy = energy;
        energy = Math.max(0, energy - maxExtract);
        if (energy != prevEnergy)
        {
            onEnergyChanged(prevEnergy);
        }
    }

    @Override
    protected void onEnergyChanged(int previousEnergy)
    {
        changeNotifier.run();
    }

    /**
     * Sets the stored energy without notifying, for tests and for restoring state outside of transactions
     */
    public void setEnergySilently(int energy)
    {
        this.energy = Math.max(0, Math.min(capacity, energy));
    }

    public int getMaxReceive()
    {
        return maxInsert;
    }

    public int getCapacity()
    {
        return capacity;
    }
}
