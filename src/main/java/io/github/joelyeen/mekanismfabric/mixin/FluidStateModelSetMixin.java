package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.FluidModelFactory;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.block.FluidStateModelSet;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Serves baked models for Mekanism fluids (registered through the compat {@code RegisterFluidModelsEvent}) from vanilla's fluid model set. */
@Mixin(FluidStateModelSet.class)
public abstract class FluidStateModelSetMixin {

    @Inject(method = "get(Lnet/minecraft/world/level/material/FluidState;)Lnet/minecraft/client/renderer/block/FluidModel;", at = @At("HEAD"), cancellable = true)
    private void mekanism$getCompatFluidModel(FluidState state, CallbackInfoReturnable<FluidModel> cir) {
        FluidModel model = FluidModelFactory.get(state.getType());
        if (model != null) {
            cir.setReturnValue(model);
        }
    }
}
