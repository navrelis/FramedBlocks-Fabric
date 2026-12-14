package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import io.github.xfacthd.framedblocks.platform.util.ValueIOSerializable;

/**
 * Stand-in for NeoForge's {@code SimpleEnergyHandler}. This is a leaf handler: a private snapshot participant
 * restores the stored energy when a transaction is aborted and {@link #onEnergyChanged(int)} is called from the final
 * commit of the outermost transaction that changed the energy. Subclasses that modify {@link #energy} directly (outside
 * of transactions) have to call {@link #onEnergyChanged(int)} themselves
 * <p>
 * Owner: N-C3
 */
public class SimpleEnergyHandler implements EnergyHandler, ValueIOSerializable
{
    protected int energy;
    protected int capacity;
    protected int maxInsert;
    protected int maxExtract;
    private final EnergyParticipant participant = new EnergyParticipant();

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
        if (amount <= 0)
        {
            return 0;
        }
        int inserted = Math.min(amount, Math.min(maxInsert, capacity - energy));
        if (inserted <= 0)
        {
            return 0;
        }
        participant.touch(transaction.fabric());
        energy += inserted;
        return inserted;
    }

    @Override
    public int extract(int amount, TransactionContext transaction)
    {
        if (amount <= 0)
        {
            return 0;
        }
        int extracted = Math.min(amount, Math.min(maxExtract, energy));
        if (extracted <= 0)
        {
            return 0;
        }
        participant.touch(transaction.fabric());
        energy -= extracted;
        return extracted;
    }

    protected void onEnergyChanged(int previousEnergy) { }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider)
    {
        CompoundTag tag = new CompoundTag();
        tag.putInt("energy", energy);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag)
    {
        energy = Math.min(capacity, tag.getIntOr("energy", 0));
    }

    private final class EnergyParticipant extends TrackedParticipant<Integer>
    {
        @Override
        Integer copyState()
        {
            return energy;
        }

        @Override
        void restoreState(Integer state)
        {
            energy = state;
        }

        @Override
        boolean isSameState(Integer first, Integer second)
        {
            return first.intValue() == second.intValue();
        }

        @Override
        void onStateChanged(Integer previous)
        {
            onEnergyChanged(previous);
        }
    }
}
