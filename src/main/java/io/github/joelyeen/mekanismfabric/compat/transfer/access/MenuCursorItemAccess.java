package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/** An access to the stack carried by the cursor in a menu. */
final class MenuCursorItemAccess extends SlotItemAccess {

    private final AbstractContainerMenu menu;

    MenuCursorItemAccess(AbstractContainerMenu menu) {
        this.menu = menu;
    }

    @Override
    protected ItemStack stack() {
        return menu.getCarried();
    }

    @Override
    protected void set(ItemStack stack) {
        menu.setCarried(stack);
    }
}
