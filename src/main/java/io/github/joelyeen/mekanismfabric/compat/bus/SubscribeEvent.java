package io.github.joelyeen.mekanismfabric.compat.bus;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a method as an event listener for {@link IEventBus#register(Object)}.
 * The method must take exactly one parameter, a subclass of {@link Event}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface SubscribeEvent {
    EventPriority priority() default EventPriority.NORMAL;

    /** If true the listener is still called for events that were already cancelled by an earlier listener. */
    boolean receiveCanceled() default false;
}
