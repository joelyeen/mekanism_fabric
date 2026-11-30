package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.fluids.inject.IFluidExtension;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Fluid really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Fluid.class)
public abstract class FluidExtensionsMixin implements IFluidExtension {
}
