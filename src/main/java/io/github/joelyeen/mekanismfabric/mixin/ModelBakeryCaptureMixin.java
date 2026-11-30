package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.model.standalone.StandaloneModelLoader;
import net.minecraft.client.resources.model.ModelBakery;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers the bakery of the current reload so {@code ModelEvent.BakingCompleted#getModelBakery()} can expose its resolved models. */
@Mixin(ModelBakery.class)
public abstract class ModelBakeryCaptureMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mekanism$capture(CallbackInfo ci) {
        StandaloneModelLoader.captureBakery((ModelBakery) (Object) this);
    }
}
