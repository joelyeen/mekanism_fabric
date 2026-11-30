package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;

/** Injected into {@code HolderLookup.Provider}. */
public interface IHolderLookupProviderExtension {

    default <T> Optional<Holder.Reference<T>> holder(ResourceKey<T> key) {
        return ((HolderLookup.Provider) this).lookup(key.registryKey()).flatMap(lookup -> lookup.get(key));
    }

    default <T> Holder.Reference<T> holderOrThrow(ResourceKey<T> key) {
        return ((HolderLookup.Provider) this).<T>holder(key).orElseThrow(() -> new IllegalStateException("Missing registry entry: " + key));
    }
}
