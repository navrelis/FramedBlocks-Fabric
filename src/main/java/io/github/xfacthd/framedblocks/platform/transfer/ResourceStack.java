package io.github.xfacthd.framedblocks.platform.transfer;

/**
 * Stand-in for NeoForge's {@code ResourceStack}
 * <p>
 * Owner: N-C3
 */
public record ResourceStack<T extends Resource>(T resource, int amount)
{
    public boolean isEmpty()
    {
        return amount <= 0 || resource.isEmpty();
    }
}
