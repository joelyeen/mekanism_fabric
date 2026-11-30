package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapStore;
import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapType;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Injected into {@code Registry}. */
public interface IRegistryExtension<T> extends IRegistryLookupExtension<T> {

    @Nullable
    default Identifier getKeyOrNull(T value) {
        return ((net.minecraft.core.Registry<T>) this).getKey(value);
    }
}
