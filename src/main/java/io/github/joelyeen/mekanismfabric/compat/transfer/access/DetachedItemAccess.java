package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.TransferPreconditions;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.resource.ResourceStack;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;

/** An access to an in-memory item and amount that is not stored anywhere. */
final class DetachedItemAccess extends SnapshotJournal<ResourceStack<ItemResource>> implements ItemAccess {

    private ItemResource resource;
    private int amount;

    DetachedItemAccess(ItemResource resource, int amount) {
        this.resource = resource;
        this.amount = resource.isEmpty() ? 0 : amount;
    }

    @Override
    public ItemResource getResource() {
        return resource;
    }

    @Override
    public int getAmount() {
        return amount;
    }

    @Override
    public int insert(ItemResource toInsert, int toInsertAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(toInsert, toInsertAmount);
        if (toInsertAmount == 0 || !resource.isEmpty() && !resource.equals(toInsert)) {
            return 0;
        }
        updateSnapshots(transaction);
        resource = toInsert;
        amount += toInsertAmount;
        return toInsertAmount;
    }

    @Override
    public int extract(ItemResource toExtract, int toExtractAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(toExtract, toExtractAmount);
        if (toExtractAmount == 0 || !toExtract.equals(resource) || amount == 0) {
            return 0;
        }
        int removed = Math.min(toExtractAmount, amount);
        updateSnapshots(transaction);
        amount -= removed;
        if (amount == 0) {
            resource = ItemResource.EMPTY;
        }
        return removed;
    }

    @Override
    protected ResourceStack<ItemResource> createSnapshot() {
        return new ResourceStack<>(resource, amount);
    }

    @Override
    protected void revertToSnapshot(ResourceStack<ItemResource> snapshot) {
        resource = snapshot.resource();
        amount = snapshot.amount();
    }
}
