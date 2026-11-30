package io.github.joelyeen.mekanismfabric.compat.fml;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marker for the mod's main class. The Fabric entrypoint calls it explicitly, so this carries no behavior. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface Mod {

    String value();

    Dist[] dist() default {};
}
