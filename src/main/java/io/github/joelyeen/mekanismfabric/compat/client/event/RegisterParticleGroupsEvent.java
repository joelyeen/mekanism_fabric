package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers custom particle groups. Not wired yet. */
public class RegisterParticleGroupsEvent extends Event implements IModBusEvent {

    public record Entry(Object type, java.util.function.Function<net.minecraft.client.particle.ParticleEngine, ?> factory) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(Object type, java.util.function.Function<net.minecraft.client.particle.ParticleEngine, ?> factory) {
        entries.add(new Entry(type, factory));
    }

    public List<Entry> entries() {
        return entries;
    }
}
