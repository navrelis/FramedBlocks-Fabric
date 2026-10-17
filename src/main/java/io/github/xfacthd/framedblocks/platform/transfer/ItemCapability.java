package io.github.xfacthd.framedblocks.platform.transfer;

import net.minecraft.resources.Identifier;

/**
 * Stand-in for NeoForge's {@code ItemCapability}: a key identifying a type of handler which can be queried from item stacks.
 * Fabric counterpart: {@code ItemApiLookup}
 * <p>
 * Owner: N-C3
 */
public final class ItemCapability<T, C>
{
    private final Identifier id;
    private final Class<T> type;
    private final Class<C> contextType;

    private ItemCapability(Identifier id, Class<T> type, Class<C> contextType)
    {
        this.id = id;
        this.type = type;
        this.contextType = contextType;
    }

    public Identifier id()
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
    public static <T> ItemCapability<T, Void> createVoid(Identifier id, Class<T> type)
    {
        return new ItemCapability<>(id, type, Void.class);
    }

    /**
     * Creates a capability which is queried with the given context type
     */
    public static <T, C> ItemCapability<T, C> create(Identifier id, Class<T> type, Class<C> contextType)
    {
        return new ItemCapability<>(id, type, contextType);
    }
}
