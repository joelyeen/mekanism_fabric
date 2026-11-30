package io.github.joelyeen.mekanismfabric.compat.fluids;

import net.minecraft.core.TypedInstance;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Common view of anything that is a fluid with an amount: a {@link FluidStack} or a {@link FluidStackTemplate}. */
public interface FluidInstance extends TypedInstance<Fluid> {

    int amount();

    DataComponentPatch getComponentsPatch();

    default Fluid getFluid() {
        return typeHolder().value();
    }

    default boolean isEmpty() {
        return amount() <= 0 || getFluid() == Fluids.EMPTY;
    }
}
