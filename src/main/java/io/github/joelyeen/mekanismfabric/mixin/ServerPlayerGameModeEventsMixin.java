package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.BreakBlockEvent;
import io.github.joelyeen.mekanismfabric.compat.events.InteractionBridge;
import io.github.joelyeen.mekanismfabric.compat.events.PlayerInteractEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fires {@link BreakBlockEvent} and {@link PlayerInteractEvent.RightClickBlock} for real players. */
@Mixin(ServerPlayerGameMode.class)
public abstract class ServerPlayerGameModeEventsMixin {

    @Shadow
    @Final
    protected ServerPlayer player;

    @Inject(method = "destroyBlock", at = @At("HEAD"), cancellable = true)
    private void mekanism$breakBlock(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        Level level = player.level();
        BreakBlockEvent event = new BreakBlockEvent(level, pos, level.getBlockState(pos), player);
        if (NeoForge.EVENT_BUS.post(event).isCanceled()) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void mekanism$rightClickBlock(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit,
          CallbackInfoReturnable<InteractionResult> cir) {
        if (player.isSpectator()) {
            return;
        }
        InteractionResult result = InteractionBridge.rightClickBlock(player, level, stack, hand, hit);
        if (result != null) {
            cir.setReturnValue(result);
        }
    }
}
