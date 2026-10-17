package io.github.xfacthd.framedblocks.platform.transfer;

import org.jspecify.annotations.Nullable;

/**
 * Stand-in for NeoForge's {@code Transaction}, backed by Fabric's
 * {@link net.fabricmc.fabric.api.transfer.v1.transaction.Transaction}. As in NeoForge, a transaction which is closed
 * without being committed is rolled back
 * <p>
 * Owner: N-C3
 */
public final class Transaction implements TransactionContext, AutoCloseable
{
    private final net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric;

    private Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction fabric)
    {
        this.fabric = fabric;
    }

    /**
     * Opens a transaction nested into the given parent or a root transaction if the parent is null
     */
    public static Transaction open(@Nullable TransactionContext parent)
    {
        if (parent == null)
        {
            return openRoot();
        }
        return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openNested(parent.fabric()));
    }

    public static Transaction openRoot()
    {
        return new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
    }

    public void commit()
    {
        fabric.commit();
    }

    @Override
    public void close()
    {
        fabric.close();
    }

    @Override
    public net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric()
    {
        return fabric;
    }
}
