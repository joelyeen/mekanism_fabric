package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;

/** See {@link ItemAccess#oneByOne()}. */
final class OneByOneItemAccess implements ItemAccess {

    private final ItemAccess delegate;

    OneByOneItemAccess(ItemAccess delegate) {
        this.delegate = delegate;
    }

    @Override
    public ItemResource getResource() {
        return delegate.getResource();
    }

    @Override
    public int getAmount() {
        return Math.min(1, delegate.getAmount());
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        return delegate.insert(resource, amount, transaction);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        return delegate.extract(resource, amount, transaction);
    }

    @Override
    public int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
        return delegate.exchange(newResource, Math.min(1, amount), transaction);
    }

    @Override
    public ItemAccess oneByOne() {
        return this;
    }
}
