package io.github.joelyeen.mekanismfabric.compat.data;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

/**
 * Data generation hook. Never fired at runtime: the generated data is shipped as resources instead, so the registered
 * bootstraps are simply ignored.
 */
public class GatherDataRegistryEntriesEvent extends Event implements IModBusEvent {

    public <T> GatherDataRegistryEntriesEvent add(ResourceKey<? extends Registry<T>> key, Consumer<BootstrapContext<T>> bootstrap) {
        return this;
    }
}
