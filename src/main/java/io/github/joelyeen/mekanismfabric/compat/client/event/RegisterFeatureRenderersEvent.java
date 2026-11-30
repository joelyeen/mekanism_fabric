package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers custom feature renderers of the 26.x level renderer. Wired by ClientEffects through Fabric FeatureRendererRegistry. */
public class RegisterFeatureRenderersEvent extends Event implements IModBusEvent {

    public record Entry(Object type, Object renderer) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(Object type, Object renderer) {
        entries.add(new Entry(type, renderer));
    }

    public List<Entry> entries() {
        return entries;
    }
}
