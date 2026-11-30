package io.github.joelyeen.mekanismfabric.compat.fluids.inject;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidTypes;
import net.minecraft.world.level.material.Fluid;

/** Injected into {@link Fluid} so {@code fluid.getFluidType()} works as it does on NeoForge. */
public interface IFluidExtension {

    default FluidType getFluidType() {
        return FluidTypes.of((Fluid) this);
    }
}
