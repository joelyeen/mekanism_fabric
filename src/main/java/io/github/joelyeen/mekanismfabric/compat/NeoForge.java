package io.github.joelyeen.mekanismfabric.compat;

import io.github.joelyeen.mekanismfabric.compat.bus.IEventBus;
import io.github.joelyeen.mekanismfabric.compat.bus.SimpleEventBus;

/**
 * Stand-in for {@code net.neoforged.neoforge.common.NeoForge}. Holds the global "game" event bus.
 * Fabric callbacks will be bridged onto this bus as the corresponding events are ported.
 */
public final class NeoForge {

    public static final IEventBus EVENT_BUS = new SimpleEventBus();

    private NeoForge() {
    }
}
