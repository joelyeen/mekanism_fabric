package io.github.joelyeen.mekanismfabric.compat;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.energy.EnergyHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;

/** Rate limited [mekanism-diag] logging for the chargepad (called from a patch in TileEntityChargepad). */
public final class ChargepadDiag {

    private ChargepadDiag() {
    }

    public static void entities(BlockPos pos, List<? extends LivingEntity> entities, int energyPerTick) {
        if (!entities.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (LivingEntity entity : entities) {
                names.append(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType())).append(' ');
            }
            Diag.log("chargepad-entities", "chargepad at {} found {} charge target(s): {} energyPerTick={}", pos, entities.size(), names, energyPerTick);
        }
    }

    public static void noItemHandler(LivingEntity entity) {
        Diag.log("chargepad-no-item-handler", "chargepad: no item handler capability for {} (cannot charge its items)", entity);
    }

    public static void stack(int slot, ItemResource resource, EnergyHandler handler, int inserted) {
        if (resource.isEmpty()) {
            return;
        }
        String item = String.valueOf(BuiltInRegistries.ITEM.getKey(resource.getItem()));
        if (handler == null) {
            Diag.log("chargepad-stack-null:" + item, "chargepad: slot {} {} has no energy handler", slot, item);
        } else {
            Diag.log("chargepad-stack:" + item + (inserted > 0), "chargepad: slot {} {} energy handler {} amount {}/{} inserted {}", slot, item,
                  handler.getClass().getSimpleName(), handler.getAmountAsLong(), handler.getCapacityAsLong(), inserted);
        }
    }

    public static void robit(LivingEntity entity, EnergyHandler handler, int inserted) {
        Diag.log("chargepad-robit:" + (handler != null) + (inserted > 0), "chargepad: {} energy handler {} inserted {}", entity, handler == null ? "null" : handler.getClass().getSimpleName(), inserted);
    }
}
