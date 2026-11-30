package io.github.joelyeen.mekanismfabric.compat.network;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;

/** Fired on the mod bus when payload types and handlers should be registered. */
public class RegisterPayloadHandlersEvent extends Event {

    public PayloadRegistrar registrar(String version) {
        return new PayloadRegistrar(version);
    }
}
