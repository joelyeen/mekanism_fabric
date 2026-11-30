package io.github.joelyeen.mekanismfabric.compat.transfer.item;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/** A simple item handler backed by a list of stacks, with transaction rollback. */
public class ItemStacksResourceHandler extends SnapshotJournal<List<ItemStack>> implements ResourceHandler<ItemResource> {

    private final List<ItemStack> stacks;

    public ItemStacksResourceHandler(int size) {
        stacks = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            stacks.add(ItemStack.EMPTY);
        }
    }

    /** Sets the contents of a slot without a transaction. */
    public void set(int index, ItemResource resource, int amount) {
        stacks.set(index, resource.isEmpty() || amount <= 0 ? ItemStack.EMPTY : resource.toStack(amount));
    }

    @Override
    public int size() {
        return stacks.size();
    }

    @Override
    public ItemResource getResource(int index) {
        ItemStack stack = stacks.get(index);
        return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
    }

    @Override
    public long getAmountAsLong(int index) {
        return stacks.get(index).getCount();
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
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        ItemStack current = stacks.get(index);
        int max = resource.toStack(1).getMaxStackSize();
        int inserted;
        if (current.isEmpty()) {
            inserted = Math.min(amount, max);
        } else if (resource.matches(current)) {
            inserted = Math.min(amount, max - current.getCount());
        } else {
            return 0;
        }
        if (inserted <= 0) {
            return 0;
        }
        updateSnapshots(transaction);
        if (current.isEmpty()) {
            stacks.set(index, resource.toStack(inserted));
        } else {
            stacks.set(index, current.copyWithCount(current.getCount() + inserted));
        }
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        ItemStack current = stacks.get(index);
        if (current.isEmpty() || amount <= 0 || !resource.matches(current)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        updateSnapshots(transaction);
        stacks.set(index, current.getCount() == extracted ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
        return extracted;
    }

    @Override
    protected List<ItemStack> createSnapshot() {
        List<ItemStack> copy = new ArrayList<>(stacks.size());
        for (ItemStack stack : stacks) {
            copy.add(stack.copy());
        }
        return copy;
    }

    @Override
    protected void revertToSnapshot(List<ItemStack> snapshot) {
        stacks.clear();
        stacks.addAll(snapshot);
    }
}
