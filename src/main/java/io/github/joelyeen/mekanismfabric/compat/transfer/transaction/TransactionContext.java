package io.github.joelyeen.mekanismfabric.compat.transfer.transaction;

/**
 * A (possibly nested) transaction that can be passed to transfer operations. Semantics follow Fabric's Transfer API:
 * modifications are tracked through {@link CloseCallback}s, and are rolled back if the transaction is aborted.
 */
public interface TransactionContext {

    /**
     * Nesting depth of this transaction: 0 for a root transaction, 1 for a transaction nested in a root, and so on.
     */
    int depth();

    /**
     * The currently open transaction at the given depth in this transaction's chain.
     *
     * @param depth a depth in the range {@code 0..depth()}
     */
    TransactionContext getOpenContext(int depth);

    /**
     * Registers a callback that runs when this transaction closes, with the result of that close. Callbacks run in
     * the reverse order of their registration.
     */
    void addCloseCallback(CloseCallback callback);

    /**
     * Registers a callback that runs once the outermost transaction has closed. If this transaction (or one of its
     * parents) is aborted before then, the callback runs with {@link Result#ABORTED}.
     */
    void addOuterCloseCallback(OuterCloseCallback callback);

    enum Result {
        ABORTED,
        COMMITTED;

        public boolean wasAborted() {
            return this == ABORTED;
        }

        public boolean wasCommitted() {
            return this == COMMITTED;
        }
    }

    @FunctionalInterface
    interface CloseCallback {

        void onClose(TransactionContext transaction, Result result);
    }

    @FunctionalInterface
    interface OuterCloseCallback {

        void afterOuterClose(Result result);
    }
}
