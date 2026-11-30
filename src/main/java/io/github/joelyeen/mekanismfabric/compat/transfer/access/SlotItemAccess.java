package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.TransferPreconditions;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Base for accesses to a place that holds one stack and can have that stack replaced. */
abstract class SlotItemAccess extends SnapshotJournal<ItemStack> implements ItemAccess {

    protected abstract ItemStack stack();

    protected abstract void set(ItemStack stack);

    /** {@return the most items the place can hold} */
    protected int slotLimit() {
        return Integer.MAX_VALUE;
    }

    @Override
    public ItemResource getResource() {
        return ItemResource.of(stack());
    }

    @Override
    public int getAmount() {
        ItemStack stack = stack();
        return stack.isEmpty() ? 0 : stack.getCount();
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0) {
            return 0;
        }
        ItemStack current = stack();
        int max = Math.min(slotLimit(), resource.toStack(1).getOrDefault(DataComponents.MAX_STACK_SIZE, 64));
        if (current.isEmpty()) {
            int inserted = Math.min(amount, max);
            if (inserted > 0) {
                updateSnapshots(transaction);
                set(resource.toStack(inserted));
            }
            return Math.max(inserted, 0);
        } else if (resource.matches(current)) {
            int inserted = Math.min(amount, max - current.getCount());
            if (inserted > 0) {
                updateSnapshots(transaction);
                current.grow(inserted);
            }
            return Math.max(inserted, 0);
        }
        return 0;
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        ItemStack current = stack();
        if (amount == 0 || current.isEmpty() || !resource.matches(current)) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        updateSnapshots(transaction);
        current.shrink(extracted);
        if (current.isEmpty()) {
            set(ItemStack.EMPTY);
        }
        return extracted;
    }

    @Override
    protected ItemStack createSnapshot() {
        return stack().copy();
    }

    @Override
    protected void revertToSnapshot(ItemStack snapshot) {
        set(snapshot.copy());
    }
}
