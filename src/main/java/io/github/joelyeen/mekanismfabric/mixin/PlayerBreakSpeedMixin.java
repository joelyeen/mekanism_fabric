package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.BreakSpeedContext;
import io.github.joelyeen.mekanismfabric.compat.events.PlayerEvent;
import java.util.Optional;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fires {@link PlayerEvent.BreakSpeed}. */
@Mixin(Player.class)
public abstract class PlayerBreakSpeedMixin {

    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    private void mekanism$breakSpeed(BlockState state, CallbackInfoReturnable<Float> cir) {
        PlayerEvent.BreakSpeed event = NeoForge.EVENT_BUS.post(new PlayerEvent.BreakSpeed((Player) (Object) this, state, cir.getReturnValueF(),
              Optional.ofNullable(BreakSpeedContext.get())));
        cir.setReturnValue(event.isCanceled() ? -1F : event.getNewSpeed());
    }
}
