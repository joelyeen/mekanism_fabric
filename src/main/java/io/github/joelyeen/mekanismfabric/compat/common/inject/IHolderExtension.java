package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapStore;
import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapType;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Injected into {@code Holder}. */
public interface IHolderExtension<T> {

    /** {@return the key of the holder; throws for a holder that is not registered under one} */
    default ResourceKey<T> key() {
        return ((Holder<T>) this).unwrapKey().orElseThrow(() -> new IllegalStateException("Holder has no key: " + this));
    }

    /** {@return the key of the holder, or null for a holder that is not registered under one} */
    default @Nullable ResourceKey<T> keyOrNull() {
        return ((Holder<T>) this).unwrapKey().orElse(null);
    }

    /** {@return the data map value attached to this holder's entry, or null} */
    default <A> @Nullable A getData(DataMapType<T, A> type) {
        ResourceKey<T> key = keyOrNull();
        return key == null ? null : DataMapStore.get(type, key);
    }
}
