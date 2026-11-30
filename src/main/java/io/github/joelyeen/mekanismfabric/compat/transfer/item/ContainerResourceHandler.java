package io.github.joelyeen.mekanismfabric.compat.transfer.item;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A {@link ResourceHandler} view over a vanilla {@link Container}. If the container is a {@link WorldlyContainer} and a side is given, only the
 * slots of that face are exposed and the face checks are respected. Every instance keeps its own snapshot of the exposed slots, which is correct
 * even when several views of the same container are used in one transaction, as close callbacks run in reverse order.
 */
public class ContainerResourceHandler extends SnapshotJournal<ItemStack[]> implements ResourceHandler<ItemResource> {

    private final Container container;
    @Nullable
    private final WorldlyContainer worldly;
    @Nullable
    private final Direction side;
    private final int[] slots;

    public ContainerResourceHandler(Container container, @Nullable Direction side) {
        this.container = container;
        if (container instanceof WorldlyContainer worldlyContainer && side != null) {
            this.worldly = worldlyContainer;
            this.side = side;
            this.slots = worldlyContainer.getSlotsForFace(side);
        } else {
            this.worldly = null;
            this.side = null;
            int size = container.getContainerSize();
            this.slots = new int[size];
            for (int i = 0; i < size; i++) {
                slots[i] = i;
            }
        }
    }

    public Container getContainer() {
        return container;
    }

    private ItemStack stackAt(int index) {
        return container.getItem(slots[index]);
    }

    @Override
    public int size() {
        return slots.length;
    }

    @Override
    public ItemResource getResource(int index) {
        ItemStack stack = stackAt(index);
        return stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack);
    }

    @Override
    public long getAmountAsLong(int index) {
        return stackAt(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        int containerMax = container.getMaxStackSize();
        return resource.isEmpty() ? containerMax : Math.min(containerMax, resource.getMaxStackSize());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return resource.isEmpty() || canPlace(slots[index], resource.toStack(1));
    }

    private boolean canPlace(int slot, ItemStack stack) {
        if (!container.canPlaceItem(slot, stack)) {
            return false;
        }
        return worldly == null || worldly.canPlaceItemThroughFace(slot, stack, side);
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        int slot = slots[index];
        ItemStack current = container.getItem(slot);
        int limit = (int) getCapacityAsLong(index, resource);
        int inserted;
        if (current.isEmpty()) {
            inserted = Math.min(amount, limit);
        } else if (resource.matches(current)) {
            inserted = Math.min(amount, limit - current.getCount());
        } else {
            return 0;
        }
        if (inserted <= 0 || !canPlace(slot, resource.toStack(1))) {
            return 0;
        }
        updateSnapshots(transaction);
        container.setItem(slot, current.isEmpty() ? resource.toStack(inserted) : current.copyWithCount(current.getCount() + inserted));
        if (transaction == null) {
            container.setChanged();
        }
        return inserted;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        int slot = slots[index];
        ItemStack current = container.getItem(slot);
        if (current.isEmpty() || amount <= 0 || !resource.matches(current)) {
            return 0;
        }
        if (!container.canTakeItem(container, slot, current) || (worldly != null && !worldly.canTakeItemThroughFace(slot, current, side))) {
            return 0;
        }
        int extracted = Math.min(amount, current.getCount());
        updateSnapshots(transaction);
        container.setItem(slot, current.getCount() == extracted ? ItemStack.EMPTY : current.copyWithCount(current.getCount() - extracted));
        if (transaction == null) {
            container.setChanged();
        }
        return extracted;
    }

    @Override
    protected ItemStack[] createSnapshot() {
        ItemStack[] copy = new ItemStack[slots.length];
        for (int i = 0; i < slots.length; i++) {
            copy[i] = container.getItem(slots[i]).copy();
        }
        return copy;
    }

    @Override
    protected void revertToSnapshot(ItemStack[] snapshot) {
        for (int i = 0; i < slots.length; i++) {
            container.setItem(slots[i], snapshot[i]);
        }
    }

    @Override
    protected void onRootCommit(ItemStack[] originalState) {
        container.setChanged();
    }
}
