package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.events.EventBridge;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Posts player tick events, which Fabric has no callback for. */
@Mixin(Player.class)
public abstract class PlayerTickMixin {

    @Inject(method = "tick", at = @At("HEAD"))
    private void mekanism$preTick(CallbackInfo ci) {
        EventBridge.playerTick((Player) (Object) this, false);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mekanism$postTick(CallbackInfo ci) {
        EventBridge.playerTick((Player) (Object) this, true);
    }
}
