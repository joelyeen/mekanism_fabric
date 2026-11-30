package io.github.joelyeen.mekanismfabric.compat.transfer.resource;

import net.minecraft.core.Holder;
import net.minecraft.core.TypedInstance;

/**
 * A {@link Resource} backed by a registry entry (for example a chemical, item or fluid type). The {@code is(...)}
 * overloads and {@code tags()} come from vanilla's {@link TypedInstance}.
 *
 * @param <T> the registered type
 */
public interface RegisteredResource<T> extends Resource, TypedInstance<T> {

    /**
     * {@return the registered value of this resource's type}
     */
    default T value() {
        Holder<T> holder = typeHolder();
        return holder.value();
    }
}
