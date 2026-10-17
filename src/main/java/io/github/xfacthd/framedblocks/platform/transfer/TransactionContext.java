package io.github.xfacthd.framedblocks.platform.transfer;

/**
 * Stand-in for NeoForge's {@code TransactionContext}, a view of an open transaction which can be nested into.
 * Backed by Fabric's {@link net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext}
 * <p>
 * Owner: N-C3
 */
public interface TransactionContext
{
    /**
     * {@return the Fabric transaction context backing this context}
     */
    net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext fabric();
}
