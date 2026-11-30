package io.github.joelyeen.mekanismfabric.compat.fluids.display;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStackTemplate;
import java.util.stream.Stream;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.DisplayContentsFactory;
import net.minecraft.world.item.crafting.display.SlotDisplay;

/** Slot display for a fluid. The type is registered by {@link FluidSlotDisplays}. */
public record FluidStackSlotDisplay(FluidStackTemplate stack) implements SlotDisplay {

    @Override
    public Type<FluidStackSlotDisplay> type() {
        return FluidSlotDisplays.FLUID_STACK.get();
    }

    @Override
    public <T> Stream<T> resolve(ContextMap context, DisplayContentsFactory<T> factory) {
        return factory instanceof ForFluidStacks<T> fluids ? Stream.of(fluids.forStack(stack.create())) : Stream.empty();
    }
}
