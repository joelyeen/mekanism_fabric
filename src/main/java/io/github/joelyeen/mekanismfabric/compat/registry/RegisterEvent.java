package io.github.joelyeen.mekanismfabric.compat.registry;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Fired once per registry, in a defined order, by {@link CompatBootstrap#fireRegistration()}.
 * Mirrors the parts of NeoForge's {@code RegisterEvent} that Mekanism uses.
 */
public class RegisterEvent extends Event {

    private final ResourceKey<? extends Registry<?>> registryKey;
    private final Registry<?> registry;

    public RegisterEvent(ResourceKey<? extends Registry<?>> registryKey, Registry<?> registry) {
        this.registryKey = registryKey;
        this.registry = registry;
    }

    public ResourceKey<? extends Registry<?>> getRegistryKey() {
        return registryKey;
    }

    public Registry<?> getRegistry() {
        return registry;
    }

    /**
     * Registers the value if (and only if) this event is for the given registry.
     */
    @SuppressWarnings("unchecked")
    public <V> void register(ResourceKey<? extends Registry<V>> key, Identifier name, Supplier<V> valueSupplier) {
        if (!registryKey.equals(key)) {
            return;
        }
        Registry.register((Registry<V>) registry, ResourceKey.create(key, name), valueSupplier.get());
    }
}
