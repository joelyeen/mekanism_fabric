package io.github.joelyeen.mekanismfabric.compat.bus;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Simple synchronous {@link IEventBus}. Listeners run in priority order, and in registration order within a priority.
 */
public class SimpleEventBus implements IEventBus {

    private record Listener(EventPriority priority, Class<? extends Event> type, boolean receiveCanceled, Consumer<Event> consumer) {
    }

    private volatile List<Listener> listeners = List.of();

    @Override
    public <T extends Event> void addListener(Class<T> eventType, Consumer<T> listener) {
        addListener(EventPriority.NORMAL, eventType, listener);
    }

    @Override
    public <T extends Event> void addListener(EventPriority priority, Class<T> eventType, Consumer<T> listener) {
        Objects.requireNonNull(priority);
        Objects.requireNonNull(eventType);
        Objects.requireNonNull(listener);
        add(new Listener(priority, eventType, false, event -> listener.accept(eventType.cast(event))));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void register(Object target) {
        boolean staticOnly = target instanceof Class<?>;
        Class<?> cls = staticOnly ? (Class<?>) target : target.getClass();
        for (Method method : cls.getDeclaredMethods()) {
            SubscribeEvent annotation = method.getAnnotation(SubscribeEvent.class);
            if (annotation == null) {
                continue;
            }
            boolean isStatic = Modifier.isStatic(method.getModifiers());
            if (isStatic != staticOnly) {
                continue;
            }
            Class<?>[] params = method.getParameterTypes();
            if (params.length != 1 || !Event.class.isAssignableFrom(params[0])) {
                throw new IllegalArgumentException("@SubscribeEvent method must take exactly one Event parameter: " + method);
            }
            method.setAccessible(true);
            Object instance = staticOnly ? null : target;
            add(new Listener(annotation.priority(), (Class<? extends Event>) params[0], annotation.receiveCanceled(), event -> {
                try {
                    method.invoke(instance, event);
                } catch (InvocationTargetException e) {
                    if (e.getCause() instanceof RuntimeException runtime) {
                        throw runtime;
                    } else if (e.getCause() instanceof Error error) {
                        throw error;
                    }
                    throw new RuntimeException(e.getCause());
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }));
        }
    }

    @Override
    public <T extends Event> T post(T event) {
        for (Listener listener : listeners) {
            if (listener.type().isInstance(event) && (!event.canceled || listener.receiveCanceled())) {
                listener.consumer().accept(event);
            }
        }
        return event;
    }

    private synchronized void add(Listener listener) {
        List<Listener> copy = new ArrayList<>(listeners);
        copy.add(listener);
        //List.sort is stable, so registration order is kept within a priority
        copy.sort(Comparator.comparing(Listener::priority));
        listeners = List.copyOf(copy);
    }
}
