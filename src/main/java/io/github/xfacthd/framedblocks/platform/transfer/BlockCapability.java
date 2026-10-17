package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.resources.Identifier;

/**
 * Stand-in for NeoForge's {@code BlockCapability}: a key identifying a type of handler which can be queried from
 * block entities. Fabric counterpart: {@code BlockApiLookup}
 * <p>
 * Owner: N-C3
 */
public final class BlockCapability<T, C>
{
    private final Identifier id;

    private BlockCapability(Identifier id)
    {
        this.id = id;
    }

    public Identifier id()
    {
        return id;
    }

    @Override
    public String toString()
    {
        return "BlockCapability{" + id + "}";
    }

    public static <T, C> BlockCapability<T, C> create(Identifier id)
    {
        return new BlockCapability<>(id);
    }
}
