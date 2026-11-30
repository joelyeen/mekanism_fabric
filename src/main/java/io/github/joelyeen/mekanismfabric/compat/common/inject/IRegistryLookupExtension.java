package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapStore;
import io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapType;
import java.util.Map;
import net.minecraft.resources.ResourceKey;

/** Data map access on registry lookups, as NeoForge provides. */
public interface IRegistryLookupExtension<T> {

    default <A> Map<ResourceKey<T>, A> getDataMap(DataMapType<T, A> type) {
        return DataMapStore.getAll(type);
    }
}
