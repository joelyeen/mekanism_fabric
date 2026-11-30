package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.TransferPreconditions;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Changes a standalone stack in place. See {@link ItemAccess#forStack(ItemStack)}. */
final class StackItemAccess extends SnapshotJournal<ItemStack> implements ItemAccess {

    private final ItemStack stack;

    StackItemAccess(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public ItemResource getResource() {
        return ItemResource.of(stack);
    }

    @Override
    public int getAmount() {
        return stack.isEmpty() ? 0 : stack.getCount();
    }

    @Override
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        //An empty stack object cannot become a different item, so only existing items can be added to
        if (amount == 0 || stack.isEmpty() || !resource.matches(stack)) {
            return 0;
        }
        int room = stack.getOrDefault(DataComponents.MAX_STACK_SIZE, 64) - stack.getCount();
        int inserted = Math.min(amount, room);
        if (inserted > 0) {
            updateSnapshots(transaction);
            stack.grow(inserted);
        }
        return Math.max(inserted, 0);
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (amount == 0 || stack.isEmpty() || !resource.matches(stack)) {
            return 0;
        }
        int extracted = Math.min(amount, stack.getCount());
        updateSnapshots(transaction);
        stack.shrink(extracted);
        return extracted;
    }

    @Override
    public int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        if (amount == 0 || stack.isEmpty()) {
            return 0;
        } else if (newResource.isEmpty()) {
            return extract(getResource(), amount, transaction);
        } else if (newResource.getItem() != stack.getItem() || amount < stack.getCount()) {
            //The item of a stack cannot change in place, and neither can part of a stack get different components
            return 0;
        } else if (newResource.matches(stack)) {
            return stack.getCount();
        }
        updateSnapshots(transaction);
        StackComponents.assign(stack, newResource.toStack(stack.getCount()));
        return stack.getCount();
    }

    @Override
    protected ItemStack createSnapshot() {
        return stack.copy();
    }

    @Override
    protected void revertToSnapshot(ItemStack snapshot) {
        stack.setCount(snapshot.getCount());
        if (!snapshot.isEmpty()) {
            StackComponents.assign(stack, snapshot);
        }
    }
}
