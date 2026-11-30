package io.github.joelyeen.mekanismfabric.compat.bus;

/**
 * Base class for events posted on a compat {@link IEventBus}. Mirrors the NeoForge {@code Event} base class.
 * Cancellation state lives here, but is only exposed through {@link ICancellableEvent}.
 */
public abstract class Event {

    boolean canceled;
}
