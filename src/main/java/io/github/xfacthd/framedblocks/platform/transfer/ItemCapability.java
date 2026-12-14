package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.resources.ResourceLocation;

/**
 * Stand-in for NeoForge's {@code ItemCapability}: a key identifying a type of handler which can be queried from item stacks.
 * Fabric counterpart: {@code ItemApiLookup}
 * <p>
 * Owner: N-C3
 */
public final class ItemCapability<T, C>
{
    private final ResourceLocation id;
    private final Class<T> type;
    private final Class<C> contextType;

    private ItemCapability(ResourceLocation id, Class<T> type, Class<C> contextType)
    {
        this.id = id;
        this.type = type;
        this.contextType = contextType;
    }

    public ResourceLocation id()
    {
        return id;
    }

    public Class<T> type()
    {
        return type;
    }

    public Class<C> contextType()
    {
        return contextType;
    }

    @Override
    public String toString()
    {
        return "ItemCapability{" + id + "}";
    }

    /**
     * Creates a capability which is queried without context
     */
    public static <T> ItemCapability<T, Void> createVoid(ResourceLocation id, Class<T> type)
    {
        return new ItemCapability<>(id, type, Void.class);
    }

    /**
     * Creates a capability which is queried with the given context type
     */
    public static <T, C> ItemCapability<T, C> create(ResourceLocation id, Class<T> type, Class<C> contextType)
    {
        return new ItemCapability<>(id, type, contextType);
    }
}
