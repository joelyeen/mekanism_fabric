package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.tooltip.TooltipAppenders;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Applies the appenders registered through {@code RegisterTooltipAppendersEvent}. */
@Mixin(ItemStack.class)
public abstract class ItemStackTooltipMixin {

    @Inject(method = "addDetailsToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V",
          at = @At("HEAD"))
    private void mekanism$appendFirst(Item.TooltipContext context, TooltipDisplay display, Player player, TooltipFlag flag, Consumer<Component> builder, CallbackInfo ci) {
        TooltipAppenders.appendFirst((ItemStack) (Object) this, context, display, player, flag, builder);
    }

    @Inject(method = "addDetailsToTooltip(Lnet/minecraft/world/item/Item$TooltipContext;Lnet/minecraft/world/item/component/TooltipDisplay;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/TooltipFlag;Ljava/util/function/Consumer;)V",
          at = @At("TAIL"))
    private void mekanism$appendLast(Item.TooltipContext context, TooltipDisplay display, Player player, TooltipFlag flag, Consumer<Component> builder, CallbackInfo ci) {
        TooltipAppenders.appendLast((ItemStack) (Object) this, context, display, player, flag, builder);
    }
}
