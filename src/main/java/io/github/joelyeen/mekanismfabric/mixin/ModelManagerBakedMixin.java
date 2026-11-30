package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.model.standalone.StandaloneModelLoader;
import net.minecraft.client.resources.model.ModelManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Posts the compat {@code ModelEvent.BakingCompleted} once vanilla (and Fabric) have applied the freshly baked models. */
@Mixin(value = ModelManager.class, priority = 1500)
public abstract class ModelManagerBakedMixin {

    @Inject(method = "apply(Lnet/minecraft/client/resources/model/ModelManager$ReloadState;)V", at = @At("TAIL"))
    private void mekanism$afterApply(CallbackInfo ci) {
        StandaloneModelLoader.afterBake((ModelManager) (Object) this);
    }
}
