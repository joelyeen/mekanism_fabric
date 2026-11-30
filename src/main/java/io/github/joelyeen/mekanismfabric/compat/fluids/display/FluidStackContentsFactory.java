package io.github.joelyeen.mekanismfabric.compat.fluids.display;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStack;

/** Resolves slot displays to the fluid stacks they show. */
public final class FluidStackContentsFactory implements ForFluidStacks<FluidStack> {

    public static final FluidStackContentsFactory INSTANCE = new FluidStackContentsFactory();

    private FluidStackContentsFactory() {
    }

    @Override
    public FluidStack forStack(FluidStack stack) {
        return stack;
    }
}
