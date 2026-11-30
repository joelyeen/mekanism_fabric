package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers conditional item model properties by id. Not wired yet. */
public class RegisterConditionalItemModelPropertyEvent extends Event implements IModBusEvent {

    public record Entry(net.minecraft.resources.Identifier id, com.mojang.serialization.MapCodec<?> codec) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(net.minecraft.resources.Identifier id, com.mojang.serialization.MapCodec<?> codec) {
        entries.add(new Entry(id, codec));
    }

    public List<Entry> entries() {
        return entries;
    }
}
