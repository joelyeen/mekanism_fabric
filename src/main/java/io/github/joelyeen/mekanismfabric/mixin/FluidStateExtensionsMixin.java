package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IFluidStateExtension;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;

/** Makes FluidState really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(FluidState.class)
public abstract class FluidStateExtensionsMixin implements IFluidStateExtension {
}
