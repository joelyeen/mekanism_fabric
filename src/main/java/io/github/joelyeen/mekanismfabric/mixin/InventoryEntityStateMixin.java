package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.effects.ClientEffects;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The inventory screen's mini character builds its render state through {@code EntityRenderer.createRenderState(entity, 1.0F)} directly (private static
 * {@code InventoryScreen.extractRenderState(LivingEntity)}), bypassing {@code EntityRenderDispatcher.extractEntity}, so the RegisterRenderStateModifiersEvent
 * modifiers (MekaSuit part hiding, armor render data) never ran for it. Verified against the 26.3 jar: the only non-renderer caller of createRenderState.
 */
@Mixin(InventoryScreen.class)
public abstract class InventoryEntityStateMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private static void mekanism$modifyState(LivingEntity entity, CallbackInfoReturnable<EntityRenderState> cir) {
        ClientEffects.applyStateModifiers(entity, cir.getReturnValue());
    }
}
