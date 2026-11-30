package io.github.joelyeen.mekanismfabric.compat.registry;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.core.Registry;

/** Registries are added to the root registry when built by {@link RegistryBuilder#create()}, so this is a no-op hook. */
public class NewRegistryEvent extends Event {

    public <T> Registry<T> register(Registry<T> registry) {
        return registry;
    }
}
