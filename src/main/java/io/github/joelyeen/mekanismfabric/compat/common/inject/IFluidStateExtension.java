package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import net.minecraft.world.level.material.FluidState;

/** Injected into {@code FluidState}. */
public interface IFluidStateExtension {

    default FluidType getFluidType() {
        return ((FluidState) this).getType().getFluidType();
    }
}
