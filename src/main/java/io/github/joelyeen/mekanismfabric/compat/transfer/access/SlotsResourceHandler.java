package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.List;

/** An item handler where every index is backed by an {@link ItemAccess}-like slot. */
class SlotsResourceHandler implements ResourceHandler<ItemResource> {

    private final List<? extends SlotItemAccess> slots;

    SlotsResourceHandler(List<? extends SlotItemAccess> slots) {
        this.slots = slots;
    }

    @Override
    public int size() {
        return slots.size();
    }

    @Override
    public ItemResource getResource(int index) {
        return slots.get(index).getResource();
    }

    @Override
    public long getAmountAsLong(int index) {
        return slots.get(index).getAmount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return resource.isEmpty() ? 99 : resource.toStack(1).getMaxStackSize();
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return true;
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return slots.get(index).insert(resource, amount, transaction);
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        return slots.get(index).extract(resource, amount, transaction);
    }
}
