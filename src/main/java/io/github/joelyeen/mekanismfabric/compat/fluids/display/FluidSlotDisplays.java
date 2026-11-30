package io.github.joelyeen.mekanismfabric.compat.fluids.display;

import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.joelyeen.mekanismfabric.compat.bus.IEventBus;
import io.github.joelyeen.mekanismfabric.compat.fluids.FluidStackTemplate;
import io.github.joelyeen.mekanismfabric.compat.registry.DeferredHolder;
import io.github.joelyeen.mekanismfabric.compat.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public final class FluidSlotDisplays {

    private static final DeferredRegister<SlotDisplay.Type<?>> TYPES = DeferredRegister.create(Registries.SLOT_DISPLAY, "neoforge");

    public static final DeferredHolder<SlotDisplay.Type<?>, SlotDisplay.Type<FluidStackSlotDisplay>> FLUID_STACK = TYPES.register("fluid_stack",
          () -> new SlotDisplay.Type<>(RecordCodecBuilder.mapCodec(instance -> instance.group(
                FluidStackTemplate.MAP_CODEC.fieldOf("fluid").forGetter(FluidStackSlotDisplay::stack)
          ).apply(instance, FluidStackSlotDisplay::new)), StreamCodec.composite(
                FluidStackTemplate.STREAM_CODEC, FluidStackSlotDisplay::stack,
                FluidStackSlotDisplay::new
          )));

    private FluidSlotDisplays() {
    }

    public static void register(IEventBus bus) {
        TYPES.register(bus);
    }
}
