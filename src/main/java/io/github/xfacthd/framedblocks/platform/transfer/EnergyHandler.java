package io.github.xfacthd.framedblocks.platform.transfer;

/**
 * Stand-in for NeoForge's {@code EnergyHandler}. Fabric counterpart: Team Reborn Energy's {@code EnergyStorage}
 * <p>
 * Owner: N-C3
 */
public interface EnergyHandler
{
    long getAmountAsLong();

    default int getAmountAsInt()
    {
        return (int) Math.min(Integer.MAX_VALUE, getAmountAsLong());
    }

    long getCapacityAsLong();

    default int getCapacityAsInt()
    {
        return (int) Math.min(Integer.MAX_VALUE, getCapacityAsLong());
    }

    /**
     * Inserts the given amount of energy
     * @return the amount that was actually inserted
     */
    int insert(int amount, TransactionContext transaction);

    /**
     * Extracts the given amount of energy
     * @return the amount that was actually extracted
     */
    int extract(int amount, TransactionContext transaction);
}
