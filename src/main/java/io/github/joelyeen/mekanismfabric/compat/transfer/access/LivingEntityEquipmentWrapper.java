package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;

/** Entry points for treating a living entity's equipment as item handlers. */
public final class LivingEntityEquipmentWrapper {

    private LivingEntityEquipmentWrapper() {
    }

    /** {@return a handler with one index per slot of the given type, in {@link EquipmentSlot} order} */
    public static ResourceHandler<ItemResource> of(LivingEntity entity, EquipmentSlot.Type type) {
        List<EquipmentSlotItemAccess> slots = new ArrayList<>();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot.getType() == type) {
                slots.add(new EquipmentSlotItemAccess(entity, slot));
            }
        }
        return new SlotsResourceHandler(slots);
    }

    /** {@return a single index handler for the given slot} */
    public static ResourceHandler<ItemResource> of(LivingEntity entity, EquipmentSlot slot) {
        return new SlotsResourceHandler(List.of(new EquipmentSlotItemAccess(entity, slot)));
    }
}
