package io.github.joelyeen.mekanismfabric.compat.registry;

import io.github.joelyeen.mekanismfabric.compat.bus.EventPriority;
import io.github.joelyeen.mekanismfabric.compat.bus.IEventBus;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Replacement for NeoForge's {@code DeferredRegister}. Entries are queued with {@code register(name, ...)} and are
 * created and added to the real registry when the matching {@link RegisterEvent} fires.
 */
public class DeferredRegister<T> {

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        return new DeferredRegister<>(registryKey, namespace);
    }

    /** Creates a register for a registry that already exists, such as one from {@code BuiltInRegistries}. */
    public static <T> DeferredRegister<T> create(Registry<T> registry, String namespace) {
        return new DeferredRegister<>(registry.key(), namespace);
    }

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String namespace;
    private final Map<DeferredHolder<T, ? extends T>, Function<Identifier, ? extends T>> entries = new LinkedHashMap<>();
    private boolean registered;

    public DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
        this.registryKey = Objects.requireNonNull(registryKey);
        this.namespace = Objects.requireNonNull(namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Function<Identifier, ? extends I> func) {
        if (registered) {
            throw new IllegalStateException("Cannot register new entries to a DeferredRegister after its registry was populated");
        }
        Objects.requireNonNull(name);
        Objects.requireNonNull(func);
        Identifier id = Identifier.fromNamespaceAndPath(namespace, name);
        DeferredHolder<T, I> holder = createHolder(registryKey, id);
        if (entries.putIfAbsent(holder, func) != null) {
            throw new IllegalArgumentException("Duplicate registration " + id);
        }
        return holder;
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> supplier) {
        Objects.requireNonNull(supplier);
        return register(name, (Function<Identifier, ? extends I>) id -> supplier.get());
    }

    protected <I extends T> DeferredHolder<T, I> createHolder(ResourceKey<? extends Registry<T>> registryKey, Identifier key) {
        return new DeferredHolder<>(ResourceKey.create(registryKey, key));
    }

    public Collection<DeferredHolder<T, ? extends T>> getEntries() {
        return Collections.unmodifiableCollection(entries.keySet());
    }

    public String getNamespace() {
        return namespace;
    }

    public ResourceKey<? extends Registry<T>> getRegistryKey() {
        return registryKey;
    }

    /**
     * Hooks this register up to the bus so its entries are registered when its registry's {@link RegisterEvent} fires.
     */
    public void register(IEventBus bus) {
        bus.addListener(EventPriority.NORMAL, RegisterEvent.class, this::addEntries);
    }

    private void addEntries(RegisterEvent event) {
        if (!event.getRegistryKey().equals(registryKey)) {
            return;
        }
        registered = true;
        for (Map.Entry<DeferredHolder<T, ? extends T>, Function<Identifier, ? extends T>> entry : entries.entrySet()) {
            DeferredHolder<T, ? extends T> holder = entry.getKey();
            Identifier id = holder.getId();
            T value = entry.getValue().apply(id);
            event.register(registryKey, id, () -> value);
            holder.bind(value);
        }
    }
}
