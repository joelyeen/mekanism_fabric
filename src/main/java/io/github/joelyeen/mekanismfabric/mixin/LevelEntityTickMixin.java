package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.EntityTickEvent;
import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link EntityTickEvent.Post} (server side only; the only subscriber ignores the client) after an entity was ticked through the level. */
@Mixin(Level.class)
public abstract class LevelEntityTickMixin {

    @Inject(method = "guardEntityTick", at = @At("TAIL"))
    private void mekanism$entityTickPost(Consumer<?> consumer, Entity entity, CallbackInfo ci) {
        if (!((Level) (Object) this).isClientSide()) {
            NeoForge.EVENT_BUS.post(new EntityTickEvent.Post(entity));
        }
    }
}
