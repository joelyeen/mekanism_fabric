package io.github.joelyeen.mekanismfabric.compat.registry;

import com.mojang.serialization.Lifecycle;
import java.util.function.BiConsumer;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

/**
 * Stand-in for NeoForge's {@code RegistryBuilder}. {@link #create()} builds a vanilla {@link MappedRegistry} and adds it
 * to the root registry immediately, so it exists before {@link CompatBootstrap} fires registration events.
 * Network sync is recorded but not implemented yet.
 */
public class RegistryBuilder<T> {

    private final ResourceKey<? extends Registry<T>> key;
    private boolean sync;
    private ResourceKey<T> defaultKey;
    private java.util.function.Consumer<Registry<T>> onBake;

    public RegistryBuilder(ResourceKey<? extends Registry<T>> key) {
        this.key = key;
    }

    public RegistryBuilder<T> sync(boolean sync) {
        this.sync = sync;
        return this;
    }

    public RegistryBuilder<T> defaultKey(net.minecraft.resources.Identifier key) {
        return this;
    }

    public RegistryBuilder<T> defaultKey(ResourceKey<T> key) {
        this.defaultKey = key;
        return this;
    }

    /** Runs once the registry's contents are final. Datapack registries call it from the loader hook once that exists. */
    public RegistryBuilder<T> onBake(java.util.function.Consumer<Registry<T>> onBake) {
        this.onBake = onBake;
        return this;
    }

    public RegistryBuilder<T> maxId(int maxId) {
        return this;
    }

    public RegistryBuilder<T> disableSaving() {
        return this;
    }

    public RegistryBuilder<T> disableRegistrationCheck() {
        return this;
    }

    public RegistryBuilder<T> callback(BiConsumer<Registry<T>, ?> callback) {
        return this;
    }

    public ResourceKey<T> defaultKey() {
        return defaultKey;
    }

    public java.util.function.Consumer<Registry<T>> onBake() {
        return onBake;
    }

    public boolean isSynced() {
        return sync;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Registry<T> create() {
        MappedRegistry<T> registry = new MappedRegistry<>(key, Lifecycle.stable());
        Registry.register((Registry) BuiltInRegistries.REGISTRY, key.identifier(), registry);
        return registry;
    }
}
