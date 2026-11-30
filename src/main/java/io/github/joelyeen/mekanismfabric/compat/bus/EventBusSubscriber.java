package io.github.joelyeen.mekanismfabric.compat.bus;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Marks a class whose static {@link SubscribeEvent} methods should be registered on the game bus. Fabric has no annotation
 * scanning, so classes carrying this are listed in {@link AutoSubscribers}.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface EventBusSubscriber {

    String modid() default "";

    /** Sides the subscriber is active on; empty means both. */
    io.github.joelyeen.mekanismfabric.compat.fml.Dist[] value() default {};
}
