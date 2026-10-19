package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;

/**
 * {@link ItemAccess} backed by a Fabric {@link ContainerItemContext}. Stateless: the context (and the inventory slot
 * behind it) owns the snapshot participants
 * <p>
 * Owner: N-C3
 */
final class ContextItemAccess implements ItemAccess
{
    private final ContainerItemContext context;

    ContextItemAccess(ContainerItemContext context)
    {
        this.context = context;
    }

    ContainerItemContext context()
    {
        return context;
    }

    @Override
    public ItemResource getResource()
    {
        return ItemResource.of(context.getItemVariant());
    }

    @Override
    public int getAmount()
    {
        if (context.getItemVariant().isBlank())
        {
            return 0;
        }
        return (int) Math.min(Integer.MAX_VALUE, context.getAmount());
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction)
    {
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        return (int) context.insert(resource.toVariant(), amount, transaction.fabric());
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction)
    {
        if (amount <= 0 || resource.isEmpty())
        {
            return 0;
        }
        return (int) context.extract(resource.toVariant(), amount, transaction.fabric());
    }
}
