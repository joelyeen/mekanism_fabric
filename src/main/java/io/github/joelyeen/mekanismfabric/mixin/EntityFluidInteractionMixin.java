package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidPhysics;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityFluidInteraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla 26.3 decides swimming, drowning, buoyancy, extinguishing and currents purely by fluid tags. Modded (BaseFlowingFluid) fluids count
 * as {@code minecraft:water} here, which gives them NeoForge's default {@code FluidType} behaviour (canSwim/canDrown/...), without changing the real tag.
 */
@Mixin(EntityFluidInteraction.class)
public abstract class EntityFluidInteractionMixin {

    @Redirect(method = "getFluidHeight", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean mek$isHeight(Holder<?> holder, TagKey<?> tag) {
        return FluidPhysics.matches(holder, tag);
    }

    @Redirect(method = "isEyeInFluid", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean mek$isEye(Holder<?> holder, TagKey<?> tag) {
        return FluidPhysics.matches(holder, tag);
    }

    @Redirect(method = "getCurrentAccumulatorFor", at = @At(value = "INVOKE", target = "Lnet/minecraft/core/Holder;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean mek$isCurrent(Holder<?> holder, TagKey<?> tag) {
        return FluidPhysics.matches(holder, tag);
    }
}
