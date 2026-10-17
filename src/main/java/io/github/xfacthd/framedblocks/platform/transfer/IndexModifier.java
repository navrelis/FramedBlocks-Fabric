package io.github.xfacthd.framedblocks.platform.transfer;

/**
 * Stand-in for NeoForge's {@code IndexModifier}: sets the content of a slot of a {@link ResourceHandler} directly,
 * bypassing validation and transactions
 * <p>
 * Owner: N-C3
 */
@FunctionalInterface
public interface IndexModifier<T extends Resource>
{
    void set(int index, T resource, int amount);
}
