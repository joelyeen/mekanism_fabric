package io.github.joelyeen.mekanismfabric.compat.fml;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.bus.Event;

/** Posts events to every mod. There is one bus here. */
public final class ModLoader {

    private ModLoader() {
    }

    public static <T extends Event> void postEvent(T event) {
        NeoForge.EVENT_BUS.post(event);
    }
}
