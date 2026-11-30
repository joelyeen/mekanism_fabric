package io.github.joelyeen.mekanismfabric.compat.datamaps;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;

/** Posted after data maps have been (re)loaded. */
public class DataMapsUpdatedEvent extends Event {

    public enum UpdateCause {
        SERVER_REGISTRY_REBUILT,
        CLIENT_SYNC
    }

    private final RegistryAccess registryAccess;
    private final UpdateCause cause;

    public DataMapsUpdatedEvent(RegistryAccess registryAccess, UpdateCause cause) {
        this.registryAccess = registryAccess;
        this.cause = cause;
    }

    public RegistryAccess getRegistries() {
        return registryAccess;
    }

    public UpdateCause getCause() {
        return cause;
    }

    public <T> void ifRegistry(ResourceKey<? extends Registry<T>> key, Consumer<Registry<T>> action) {
        registryAccess.lookup(key).ifPresent(action);
    }
}
