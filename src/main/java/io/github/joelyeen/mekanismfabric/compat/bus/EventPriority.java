package io.github.joelyeen.mekanismfabric.compat.bus;

/**
 * Listener priority. Listeners with {@link #HIGHEST} run first.
 */
public enum EventPriority {
    HIGHEST,
    HIGH,
    NORMAL,
    LOW,
    LOWEST
}
