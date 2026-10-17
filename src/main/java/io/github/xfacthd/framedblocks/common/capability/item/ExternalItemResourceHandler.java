package io.github.xfacthd.framedblocks.common.capability.item;

import io.github.xfacthd.framedblocks.platform.transfer.DelegatingResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.ItemResource;
import io.github.xfacthd.framedblocks.platform.transfer.ResourceHandler;
import io.github.xfacthd.framedblocks.platform.transfer.TransactionContext;

public abstract class ExternalItemResourceHandler extends DelegatingResourceHandler<ItemResource>
{
    public ExternalItemResourceHandler(ResourceHandler<ItemResource> delegate)
    {
        super(delegate);
    }

    @Override
    public final int extract(int slot, ItemResource resource, int amount, TransactionContext ctx)
    {
        if (!canExtract(slot))
        {
            return 0;
        }
        return delegate.get().extract(slot, resource, amount, ctx);
    }

    protected abstract boolean canExtract(int slot);
}
