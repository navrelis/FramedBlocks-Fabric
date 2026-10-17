package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.util.Mth;

/**
 * Stand-in for NeoForge's {@code ResourceHandlerUtil}
 * <p>
 * Owner: N-C3
 */
public final class ResourceHandlerUtil
{
    /**
     * Computes the comparator signal strength of the given handler in the same way vanilla does for containers
     */
    public static int getRedstoneSignalFromResourceHandler(ResourceHandler<?> handler)
    {
        return getRedstoneSignal(handler);
    }

    private static <T extends Resource> int getRedstoneSignal(ResourceHandler<T> handler)
    {
        int size = handler.size();
        if (size <= 0)
        {
            return 0;
        }

        float fullness = 0F;
        boolean nonEmpty = false;
        for (int i = 0; i < size; i++)
        {
            long amount = handler.getAmountAsLong(i);
            if (amount > 0)
            {
                T resource = handler.getResource(i);
                long capacity = handler.getCapacityAsLong(i, resource);
                if (capacity > 0)
                {
                    fullness += (float) amount / (float) capacity;
                    nonEmpty = true;
                }
            }
        }
        fullness /= size;
        return Mth.lerpDiscrete(fullness, nonEmpty ? 1 : 0, 15);
    }

    private ResourceHandlerUtil() { }
}
