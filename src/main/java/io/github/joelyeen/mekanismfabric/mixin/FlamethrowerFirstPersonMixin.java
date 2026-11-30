package io.github.joelyeen.mekanismfabric.mixin;

import mekanism.common.item.gear.ItemFlamethrower;
import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the first person flamethrower static while it is fired. Upstream gets this from the item having no use animation (use animation NONE is a plain
 * held pose), no swing (the item returns CONSUME) and from its attached chemicals component being {@code ignoreSwapAnimation}. On the Fabric port the held
 * stack is still replaced every tick while the fuel drains (server sync + client prediction), which restarts the re-equip animation and the
 * "item used" dip, so both are suppressed for the flamethrower here.
 */
@Mixin(FirstPersonHandsAndItems.class)
public abstract class FlamethrowerFirstPersonMixin {

    @Shadow
    private ItemStack mainHandItem;
    @Shadow
    private ItemStack offHandItem;

    /** A different flamethrower stack of the same item (fuel/mode changed) replaces the visible one instantly, without the swap animation. */
    @Inject(method = "shouldInstantlyReplaceVisibleItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/client/player/LocalPlayer;)Z",
          at = @At("HEAD"), cancellable = true)
    private void mekanism$flamethrowerNoSwap(ItemStack from, ItemStack to, LocalPlayer player, CallbackInfoReturnable<Boolean> cir) {
        if (to.getItem() instanceof ItemFlamethrower && from.is(to.getItem())) {
            cir.setReturnValue(true);
        }
    }

    /** No hand dip when the flamethrower starts being used. */
    @Inject(method = "itemUsed(Lnet/minecraft/world/InteractionHand;)V", at = @At("HEAD"), cancellable = true)
    private void mekanism$flamethrowerNoDip(InteractionHand hand, CallbackInfo ci) {
        ItemStack stack = hand == InteractionHand.MAIN_HAND ? mainHandItem : offHandItem;
        if (stack.getItem() instanceof ItemFlamethrower) {
            ci.cancel();
        }
    }
}
