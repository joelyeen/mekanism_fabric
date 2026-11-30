package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.effects.ClientEffects;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * RegisterRenderStateModifiersEvent: runs after the whole entity state (incl. subclass equipment fields) is extracted.
 * Verified (26.3 javap): {@code public <E extends Entity> EntityRenderState extractEntity(E, float)} on EntityRenderDispatcher, erased to the
 * descriptor below; it is the only caller of {@code EntityRenderer.createRenderState} and is used by LevelExtractor.extractEntity and the GUI entity renderer.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityStateModifiersMixin {

    @Inject(method = "extractEntity(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;",
          at = @At("RETURN"))
    private void mekanism$modifyState(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
        ClientEffects.applyStateModifiers(entity, cir.getReturnValue());
    }
}
