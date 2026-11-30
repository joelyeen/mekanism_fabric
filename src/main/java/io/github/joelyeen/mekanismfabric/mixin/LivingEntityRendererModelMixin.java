package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.MainEntityModels;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Records each living renderer's own model so {@link ModelPartVisibilityMixin} does not touch armor models. */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererModelMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mekanism$registerModel(CallbackInfo ci) {
        MainEntityModels.register(((LivingEntityRenderer<?, ?, ?>) (Object) this).getModel());
    }
}
