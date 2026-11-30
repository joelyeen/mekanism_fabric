package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Registers picture-in-picture renderers for GUI states. Not wired yet. */
public class RegisterPictureInPictureRenderersEvent extends Event implements IModBusEvent {

    public record Entry(Class<?> stateType, Supplier<?> factory) {
    }

    private final List<Entry> entries = new ArrayList<>();

    public void register(Class<?> stateType, Supplier<?> factory) {
        entries.add(new Entry(stateType, factory));
    }

    public List<Entry> entries() {
        return entries;
    }
}
