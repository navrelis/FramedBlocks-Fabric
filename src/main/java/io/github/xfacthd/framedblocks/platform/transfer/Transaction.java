package io.github.xfacthd.framedblocks.platform.transfer;

import org.jspecify.annotations.Nullable;

/**
 * Stand-in for NeoForge's {@code Transaction}, backed by Fabric's
 * {@link net.fabricmc.fabric.api.transfer.v1.transaction.Transaction}. As in NeoForge, a transaction which is closed
 * without being committed is rolled back
 * <p>
 * Deviation from NeoForge: {@link #open(TransactionContext) open(null)} and {@link #openRoot()} open a root transaction
 * if none is active on the current thread but nest into the currently open Fabric transaction otherwise, because
 * Fabric's {@code Transaction.openOuter()} throws while any transaction is active. A "root" transaction opened inside a
 * running Fabric transaction therefore commits into (and is rolled back with) the enclosing transaction and its
 * change notifications fire when the enclosing transaction is committed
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
     * Opens a transaction nested into the given parent or a root transaction (see {@link #openRoot()}) if the parent is null
     */
    public static Transaction open(@Nullable TransactionContext parent)
    {
        if (parent == null)
        {
            return openRoot();
        }
        return new Transaction(parent.fabric().openNested());
    }

    /**
     * Opens a root transaction, or nests into the currently open Fabric transaction of this thread if there is one
     * @throws IllegalStateException if the current transaction is currently closing
     */
    @SuppressWarnings("deprecation")
    public static Transaction openRoot()
    {
        return switch (net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getLifecycle())
        {
            case NONE -> new Transaction(net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.openOuter());
            case OPEN ->
            {
                net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext current =
                        net.fabricmc.fabric.api.transfer.v1.transaction.Transaction.getCurrentUnsafe();
                if (current == null)
                {
                    throw new IllegalStateException("Transaction lifecycle is OPEN but there is no current transaction");
                }
                yield new Transaction(current.openNested());
            }
            case CLOSING, OUTER_CLOSING -> throw new IllegalStateException("Cannot open a transaction while another one is being closed");
        };
    }

    public void commit()
    {
        fabric.commit();
    }

    public void abort()
    {
        fabric.abort();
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
