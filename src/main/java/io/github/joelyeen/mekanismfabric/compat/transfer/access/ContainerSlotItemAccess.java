package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

/** An access to one slot of a vanilla container. */
class ContainerSlotItemAccess extends SlotItemAccess {

    protected final Container container;
    protected final int slot;

    ContainerSlotItemAccess(Container container, int slot) {
        this.container = container;
        this.slot = slot;
    }

    @Override
    protected ItemStack stack() {
        return container.getItem(slot);
    }

    @Override
    protected void set(ItemStack stack) {
        container.setItem(slot, stack);
    }

    @Override
    protected int slotLimit() {
        return container.getMaxStackSize();
    }
}
