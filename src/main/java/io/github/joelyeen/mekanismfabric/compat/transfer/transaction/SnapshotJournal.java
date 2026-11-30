package io.github.joelyeen.mekanismfabric.compat.transfer.transaction;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks the state of some piece of data across transactions, so it can be rolled back if a transaction aborts.
 * Call {@link #updateSnapshots(TransactionContext)} <strong>before</strong> modifying the state.
 * <p>
 * Semantics follow Fabric's {@code SnapshotParticipant}: one snapshot is kept per nesting depth, a committed nested
 * transaction hands its snapshot to its parent, and the snapshot taken by the root is reported to
 * {@link #onRootCommit(Object)} if everything commits.
 */
public abstract class SnapshotJournal<T> implements TransactionContext.CloseCallback {

    /**
     * Marker for "no snapshot at this depth", which keeps {@code null} usable as a real snapshot value.
     */
    private static final Object ABSENT = new Object();

    private final List<Object> snapshots = new ArrayList<>();

    /**
     * Creates a snapshot of the current state.
     */
    protected abstract T createSnapshot();

    /**
     * Restores the state from a snapshot. Called when a transaction that modified this journal is aborted.
     */
    protected abstract void revertToSnapshot(T snapshot);

    /**
     * Called when the root transaction commits, with the state from before the first modification in that transaction.
     */
    protected void onRootCommit(T originalState) {
    }

    /**
     * Must be called before every modification of the journaled state.
     */
    public void updateSnapshots(TransactionContext transaction) {
        if (transaction == null) {
            //NeoForge treats a null transaction as an immediate, non-revertable change
            return;
        }
        int depth = transaction.depth();
        while (snapshots.size() <= depth) {
            snapshots.add(ABSENT);
        }
        if (snapshots.get(depth) == ABSENT) {
            snapshots.set(depth, createSnapshot());
            transaction.addCloseCallback(this);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public final void onClose(TransactionContext transaction, TransactionContext.Result result) {
        int depth = transaction.depth();
        T snapshot = (T) snapshots.set(depth, ABSENT);
        if (result.wasAborted()) {
            revertToSnapshot(snapshot);
        } else if (depth == 0) {
            onRootCommit(snapshot);
        } else if (snapshots.get(depth - 1) == ABSENT) {
            //Committed into a parent that has not snapshotted yet: the parent inherits our (older) snapshot
            snapshots.set(depth - 1, snapshot);
            transaction.getOpenContext(depth - 1).addCloseCallback(this);
        }
        //Otherwise the parent already has an older snapshot and ours can be dropped
        while (!snapshots.isEmpty() && snapshots.getLast() == ABSENT) {
            snapshots.removeLast();
        }
    }
}
