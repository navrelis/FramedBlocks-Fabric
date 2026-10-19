package io.github.xfacthd.framedblocks.platform.transfer;

/**
 * Stand-in for NeoForge's {@code ResourceHandler}: an indexed container of resources whose contents are modified
 * through {@link TransactionContext}s. Fabric counterpart: {@code Storage<ItemVariant>}/{@code Storage<FluidVariant>}
 * <p>
 * Owner: N-C3
 */
public interface ResourceHandler<T extends Resource>
{
    int size();

    T getResource(int index);

    long getAmountAsLong(int index);

    default int getAmountAsInt(int index)
    {
        return (int) Math.min(Integer.MAX_VALUE, getAmountAsLong(index));
    }

    long getCapacityAsLong(int index, T resource);

    default int getCapacityAsInt(int index, T resource)
    {
        return (int) Math.min(Integer.MAX_VALUE, getCapacityAsLong(index, resource));
    }

    boolean isValid(int index, T resource);

    /**
     * Inserts the given resource into the given slot
     * @return the amount that was actually inserted
     */
    int insert(int index, T resource, int amount, TransactionContext transaction);

    /**
     * Extracts the given resource from the given slot
     * @return the amount that was actually extracted
     */
    int extract(int index, T resource, int amount, TransactionContext transaction);

    /**
     * Inserts the given resource into any slot, in slot order (as NeoForge does). All insertion goes through the indexed
     * {@link #insert(int, Resource, int, TransactionContext)}, so restrictions applied by implementations or delegating
     * handlers on a slot are honored
     * @return the amount that was actually inserted
     * @throws IllegalArgumentException if the resource is empty or the amount is negative
     */
    default int insert(T resource, int amount, TransactionContext transaction)
    {
        checkNonEmptyNonNegative(resource, amount);
        int size = size();
        int inserted = 0;
        for (int i = 0; i < size && inserted < amount; i++)
        {
            inserted += insert(i, resource, amount - inserted, transaction);
        }
        return inserted;
    }

    /**
     * Extracts the given resource from any slot, in slot order. All extraction goes through the indexed
     * {@link #extract(int, Resource, int, TransactionContext)}, so restrictions applied by implementations or delegating
     * handlers on a slot are honored
     * @return the amount that was actually extracted
     * @throws IllegalArgumentException if the resource is empty or the amount is negative
     */
    default int extract(T resource, int amount, TransactionContext transaction)
    {
        checkNonEmptyNonNegative(resource, amount);
        int size = size();
        int extracted = 0;
        for (int i = 0; i < size && extracted < amount; i++)
        {
            extracted += extract(i, resource, amount - extracted, transaction);
        }
        return extracted;
    }

    private static void checkNonEmptyNonNegative(Resource resource, int amount)
    {
        if (resource.isEmpty())
        {
            throw new IllegalArgumentException("Resource must not be empty");
        }
        if (amount < 0)
        {
            throw new IllegalArgumentException("Amount must not be negative: " + amount);
        }
    }
}
