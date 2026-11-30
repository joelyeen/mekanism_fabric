package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.effects.ClientEffects;
import java.util.List;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Serves mod particle groups (LaserParticleGroup). Verified against the 26.3 merged jar (javap -p -c):
 * <ul>
 *   <li>{@code private ParticleGroup<?> createParticleGroup(ParticleRenderType)}: only knows ITEM_PICKUP, ELDER_GUARDIANS, NO_RENDER and otherwise
 *       builds a {@code QuadParticleGroup} for any type, so a mod type needs the HEAD override.</li>
 *   <li>{@code extract(ParticlesRenderState, Frustum, Camera, float)} iterates the immutable {@code static final List RENDER_ORDER}
 *       (SINGLE_QUADS, ITEM_PICKUP, ELDER_GUARDIANS) and looks each type up in {@code particles}; the mod type must be part of that list or
 *       the group is ticked but never extracted. The static read is redirected to a list that also holds the mod types.</li>
 * </ul>
 */
@Mixin(ParticleEngine.class)
public abstract class ParticleEngineGroupsMixin {

    @Shadow
    private static List<ParticleRenderType> RENDER_ORDER;

    @Inject(method = "createParticleGroup(Lnet/minecraft/client/particle/ParticleRenderType;)Lnet/minecraft/client/particle/ParticleGroup;",
          at = @At("HEAD"), cancellable = true)
    private void mekanism$createGroup(ParticleRenderType type, CallbackInfoReturnable<ParticleGroup<?>> cir) {
        ParticleGroup<?> group = ClientEffects.createParticleGroup(type, (ParticleEngine) (Object) this);
        if (group != null) {
            cir.setReturnValue(group);
        }
    }

    //opcode 178 = GETSTATIC
    @Redirect(method = "extract(Lnet/minecraft/client/renderer/state/level/ParticlesRenderState;Lnet/minecraft/client/renderer/culling/Frustum;Lnet/minecraft/client/Camera;F)V",
          at = @At(value = "FIELD", target = "Lnet/minecraft/client/particle/ParticleEngine;RENDER_ORDER:Ljava/util/List;", opcode = 178))
    private List<ParticleRenderType> mekanism$renderOrder() {
        return ClientEffects.particleRenderOrder(RENDER_ORDER);
    }
}
