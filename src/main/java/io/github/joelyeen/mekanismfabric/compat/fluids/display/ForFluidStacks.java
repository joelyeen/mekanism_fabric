package io.github.joelyeen.mekanismfabric.compat.fluids.display;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;

/** Creates display contents from fluid stacks. */
public interface ForFluidStacks<T> extends DisplayContentsFactory<T> {

    T forStack(FluidStack stack);
}
