package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers block state model types by id. Not wired yet. */
public class RegisterBlockStateModels extends Event implements IModBusEvent {

    public record Entry(net.minecraft.resources.Identifier id, com.mojang.serialization.MapCodec<?> codec) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void registerModel(net.minecraft.resources.Identifier id, com.mojang.serialization.MapCodec<?> codec) {
        entries.add(new Entry(id, codec));
    }

    public List<Entry> entries() {
        return entries;
    }
}
