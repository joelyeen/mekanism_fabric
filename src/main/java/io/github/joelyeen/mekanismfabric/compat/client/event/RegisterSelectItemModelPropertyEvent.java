package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers select item model properties by id. Not wired yet. */
public class RegisterSelectItemModelPropertyEvent extends Event implements IModBusEvent {

    public record Entry(net.minecraft.resources.Identifier id, Object type) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(net.minecraft.resources.Identifier id, Object type) {
        entries.add(new Entry(id, type));
    }

    public List<Entry> entries() {
        return entries;
    }
}
