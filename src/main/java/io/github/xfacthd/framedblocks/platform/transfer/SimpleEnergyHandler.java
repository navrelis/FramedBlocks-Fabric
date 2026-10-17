package io.github.xfacthd.framedblocks.platform.transfer;

import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Stand-in for NeoForge's {@code SimpleEnergyHandler}
 * <p>
 * Owner: N-C3 (transactional {@code insert()}/{@code extract()} are not implemented yet and transfer nothing)
 */
public class SimpleEnergyHandler implements EnergyHandler, ValueIOSerializable
{
    protected int energy;
    protected int capacity;
    protected int maxInsert;
    protected int maxExtract;

    public SimpleEnergyHandler(int capacity, int maxInsert, int maxExtract)
    {
        this.capacity = capacity;
        this.maxInsert = maxInsert;
        this.maxExtract = maxExtract;
    }

    @Override
    public long getAmountAsLong()
    {
        return energy;
    }

    @Override
    public long getCapacityAsLong()
    {
        return capacity;
    }

    @Override
    public int insert(int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }

    @Override
    public int extract(int amount, TransactionContext transaction)
    {
        // TODO N-C3
        return 0;
    }

    protected void onEnergyChanged(int previousEnergy) { }

    @Override
    public void serialize(ValueOutput output)
    {
        output.putInt("energy", energy);
    }

    @Override
    public void deserialize(ValueInput input)
    {
        energy = Math.min(capacity, input.getIntOr("energy", 0));
    }
}
