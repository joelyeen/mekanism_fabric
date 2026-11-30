package io.github.joelyeen.mekanismfabric.compat.bus;

/**
 * Marker for events that can be cancelled. Mirrors NeoForge's {@code ICancellableEvent}; the state is stored in {@link Event}.
 */
public interface ICancellableEvent {

    default boolean isCanceled() {
        return ((Event) this).canceled;
    }

    default void setCanceled(boolean canceled) {
        ((Event) this).canceled = canceled;
    }
}
