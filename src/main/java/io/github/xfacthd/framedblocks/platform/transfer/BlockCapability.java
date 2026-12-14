package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.resources.ResourceLocation;

/**
 * Stand-in for NeoForge's {@code BlockCapability}: a key identifying a type of handler which can be queried from
 * block entities. Fabric counterpart: {@code BlockApiLookup}
 * <p>
 * Owner: N-C3
 */
public final class BlockCapability<T, C>
{
    private final ResourceLocation id;

    private BlockCapability(ResourceLocation id)
    {
        this.id = id;
    }

    public ResourceLocation id()
    {
        return id;
    }

    @Override
    public String toString()
    {
        return "BlockCapability{" + id + "}";
    }

    public static <T, C> BlockCapability<T, C> create(ResourceLocation id)
    {
        return new BlockCapability<>(id);
    }
}
