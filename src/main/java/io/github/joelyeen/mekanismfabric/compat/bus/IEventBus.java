package io.github.joelyeen.mekanismfabric.compat.bus;

import java.util.function.Consumer;

/**
 * Minimal replacement for NeoForge's {@code IEventBus}.
 * <p>
 * Unlike NeoForge, listeners always need an explicit event class (there is no lambda type resolution).
 * Upstream Mekanism already registers its listeners this way.
 */
public interface IEventBus {

    <T extends Event> void addListener(Class<T> eventType, Consumer<T> listener);

    <T extends Event> void addListener(EventPriority priority, Class<T> eventType, Consumer<T> listener);

    /**
     * Registers all {@link SubscribeEvent} methods on the target. Pass a {@link Class} to register static methods,
     * or an instance to register its instance methods.
     */
    void register(Object target);

    <T extends Event> T post(T event);
}
