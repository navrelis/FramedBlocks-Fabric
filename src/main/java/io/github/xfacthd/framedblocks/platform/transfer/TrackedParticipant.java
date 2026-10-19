package io.github.xfacthd.framedblocks.platform.transfer;

import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import org.jspecify.annotations.Nullable;

/**
 * Snapshot participant of a leaf handler (one slot / tank / energy buffer). Remembers the state the participant had
 * before the first modification within the outermost transaction and reports the change exactly once when that
 * transaction is committed ({@link #onFinalCommit()}). Aborted transactions restore the snapshots silently and never
 * notify. Each leaf handler owns its participants, the adapters to the Fabric API are stateless
 * <p>
 * Owner: N-C3
 */
abstract class TrackedParticipant<S> extends SnapshotParticipant<S>
{
    private boolean touched = false;
    @Nullable
    private S original = null;

    /**
     * {@return an independent copy of the current state}
     */
    abstract S copyState();

    /**
     * Silently (without notification) restores the given state
     */
    abstract void restoreState(S state);

    abstract boolean isSameState(S first, S second);

    /**
     * Called once when the outermost transaction which modified the state was committed
     * @param previous the state before the first modification of that transaction
     */
    abstract void onStateChanged(S previous);

    /**
     * Must be called before every modification made within the given transaction
     */
    final void touch(TransactionContext transaction)
    {
        if (!touched)
        {
            touched = true;
            original = copyState();
            // Also resets for a fully aborted transaction, in which case onFinalCommit() is never called
            transaction.addOuterCloseCallback(result -> touched = false);
        }
        updateSnapshots(transaction);
    }

    @Override
    protected final S createSnapshot()
    {
        return copyState();
    }

    @Override
    protected final void readSnapshot(S snapshot)
    {
        restoreState(snapshot);
    }

    @Override
    protected final void onFinalCommit()
    {
        S previous = original;
        original = null;
        touched = false;
        if (previous != null && !isSameState(previous, copyState()))
        {
            onStateChanged(previous);
        }
    }
}
