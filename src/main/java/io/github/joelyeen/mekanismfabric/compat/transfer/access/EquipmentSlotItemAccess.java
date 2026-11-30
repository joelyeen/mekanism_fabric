package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** An access to one equipment slot of a living entity. */
final class EquipmentSlotItemAccess extends SlotItemAccess {

    private final LivingEntity entity;
    private final EquipmentSlot slot;

    EquipmentSlotItemAccess(LivingEntity entity, EquipmentSlot slot) {
        this.entity = entity;
        this.slot = slot;
    }

    @Override
    protected ItemStack stack() {
        return entity.getItemBySlot(slot);
    }

    @Override
    protected void set(ItemStack stack) {
        entity.setItemSlot(slot, stack);
    }
}
