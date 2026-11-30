package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.FluidModel;

public class RegisterFluidModelsEvent extends Event implements IModBusEvent {

    public record Entry(FluidModel.Unbaked model, Object[] fluids) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(FluidModel.Unbaked model, Object... fluids) {
        entries.add(new Entry(model, fluids));
    }

    public List<Entry> entries() {
        return entries;
    }
}
