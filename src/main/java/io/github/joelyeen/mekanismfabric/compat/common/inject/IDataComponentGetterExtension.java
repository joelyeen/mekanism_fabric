package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentType;

/** Injected into {@code DataComponentGetter} so deferred holders of component types can be used directly. */
public interface IDataComponentGetterExtension {

    default <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return ((DataComponentGetter) this).get(type.get());
    }

    default <T> T getOrDefault(Supplier<? extends DataComponentType<? extends T>> type, T defaultValue) {
        return ((DataComponentGetter) this).getOrDefault(type.get(), defaultValue);
    }

    default boolean has(Supplier<? extends DataComponentType<?>> type) {
        return ((DataComponentGetter) this).get(type.get()) != null;
    }
}
