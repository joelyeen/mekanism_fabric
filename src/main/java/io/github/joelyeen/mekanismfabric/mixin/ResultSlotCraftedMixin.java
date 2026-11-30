package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.PlayerEvent;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link PlayerEvent.ItemCraftedEvent} right after vanilla's achievement checks, before the inputs are consumed (bin insert recipe). */
@Mixin(ResultSlot.class)
public abstract class ResultSlotCraftedMixin {

    @Shadow
    @Final
    private CraftingContainer craftSlots;

    @Inject(method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
          at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultSlot;checkTakeAchievements(Lnet/minecraft/world/item/ItemStack;)V", shift = At.Shift.AFTER))
    private void mekanism$crafted(Player player, ItemStack stack, CallbackInfo ci) {
        NeoForge.EVENT_BUS.post(new PlayerEvent.ItemCraftedEvent(player, stack, craftSlots));
    }
}
