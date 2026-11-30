package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidPhysics;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lets {@link FluidType#move} drive the movement of living entities inside modded fluids, as NeoForge does. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityFluidMixin {

    @Shadow
    protected abstract double getEffectiveGravity();

    @Inject(method = "travelInFluid", at = @At("HEAD"), cancellable = true)
    private void mek$travelInModdedFluid(Vec3 input, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        FluidType type = FluidPhysics.getModdedFluidType(self);
        if (type != null && type.move(self, input, getEffectiveGravity())) {
            ci.cancel();
        }
    }
}
