package io.github.xfacthd.framedblocks.platform.transfer;

import java.util.function.Supplier;

/**
 * Stand-in for NeoForge's {@code DelegatingResourceHandler}: forwards all <em>indexed</em> calls to the delegate.
 * The index-less {@code insert()}/{@code extract()} methods are deliberately NOT forwarded: they are inherited from
 * {@link ResourceHandler} and loop over the indexed calls of this class, so subclasses which restrict a slot by
 * overriding the indexed methods (i.e. {@code canExtract()}) cannot be bypassed through the index-less variants
 * <p>
 * Owner: N-C3
 */
public class DelegatingResourceHandler<T extends Resource> implements ResourceHandler<T>
{
    protected final Supplier<ResourceHandler<T>> delegate;

    public DelegatingResourceHandler(ResourceHandler<T> delegate)
    {
        this(() -> delegate);
    }

    public DelegatingResourceHandler(Supplier<ResourceHandler<T>> delegate)
    {
        this.delegate = delegate;
    }

    @Override
    public int size()
    {
        return delegate.get().size();
    }

    @Override
    public T getResource(int index)
    {
        return delegate.get().getResource(index);
    }

    @Override
    public long getAmountAsLong(int index)
    {
        return delegate.get().getAmountAsLong(index);
    }

    @Override
    public long getCapacityAsLong(int index, T resource)
    {
        return delegate.get().getCapacityAsLong(index, resource);
    }

    @Override
    public boolean isValid(int index, T resource)
    {
        return delegate.get().isValid(index, resource);
    }

    @Override
    public int insert(int index, T resource, int amount, TransactionContext transaction)
    {
        return delegate.get().insert(index, resource, amount, transaction);
    }

    @Override
    public int extract(int index, T resource, int amount, TransactionContext transaction)
    {
        return delegate.get().extract(index, resource, amount, transaction);
    }
}
