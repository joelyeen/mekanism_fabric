package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Injected into {@code Slot}. */
public interface ISlotExtension {

    default int getMaxStackSize(ItemStack stack) {
        return ((Slot) this).getMaxStackSize();
    }

    /** NeoForge's check for slots that are backed by the same inventory. */
    default boolean isSameInventory(Slot other) {
        return ((Slot) this).container == other.container;
    }

    /** Sets the icon shown while the slot is empty. Stored by the runtime mixin. */
    default void setBackground(Identifier icon) {
        throw new UnsupportedOperationException("SlotExtensionsMixin is not applied");
    }
}
