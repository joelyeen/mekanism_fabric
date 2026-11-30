package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;

public class AddClientReloadListenersEvent extends Event implements IModBusEvent {

    private final Map<Identifier, PreparableReloadListener> listeners = new LinkedHashMap<>();

    public void addListener(Identifier id, PreparableReloadListener listener) {
        listeners.put(id, listener);
    }

    public Map<Identifier, PreparableReloadListener> listeners() {
        return listeners;
    }
}
