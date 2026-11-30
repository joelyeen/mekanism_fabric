package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;

/** Injected into {@code DataComponentPatch.Builder}. */
public interface IDataComponentPatchBuilderExtension {

    default <T> DataComponentPatch.Builder set(Supplier<? extends DataComponentType<T>> type, T value) {
        return ((DataComponentPatch.Builder) this).set(type.get(), value);
    }
}
