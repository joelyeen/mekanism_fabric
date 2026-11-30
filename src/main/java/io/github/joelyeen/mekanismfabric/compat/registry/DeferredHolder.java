package io.github.joelyeen.mekanismfabric.compat.registry;

import com.mojang.datafixers.util.Either;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

/**
 * Lazy reference to a registry entry that is registered later. Mirrors NeoForge's {@code DeferredHolder}.
 * <p>
 * Vanilla's {@link Holder} is sealed; {@code mekanism.accesswidener} marks it {@code extendable}, which lifts that, so this class
 * can be used wherever a {@code Holder} is expected. {@link #holder()} gives the registry's real holder once registered.
 */
public class DeferredHolder<R, T extends R> implements Supplier<T>, Holder<R> {

    /** Creates a holder for the entry with the given id in the given registry. */
    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<? extends Registry<R>> registryKey, Identifier id) {
        return new DeferredHolder<>(ResourceKey.create(registryKey, id));
    }

    /** Creates a holder for the entry with the given key. */
    public static <R, T extends R> DeferredHolder<R, T> create(ResourceKey<R> key) {
        return new DeferredHolder<>(key);
    }

    private final ResourceKey<R> key;
    private T value;

    public DeferredHolder(ResourceKey<R> key) {
        this.key = key;
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public ResourceKey<R> key() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }

    @Override
    public T get() {
        T cached = value;
        return cached == null ? resolve() : cached;
    }

    @Override
    public T value() {
        return get();
    }

    @Override
    public boolean isBound() {
        if (value != null) {
            return true;
        }
        Registry<R> registry = registry();
        return registry != null && registry.getValue(key) != null;
    }

    @Override
    public boolean is(Identifier id) {
        return key.identifier().equals(id);
    }

    @Override
    public boolean is(ResourceKey<R> other) {
        return key.equals(other);
    }

    @Override
    public boolean is(Predicate<ResourceKey<R>> predicate) {
        return predicate.test(key);
    }

    @Override
    public boolean is(TagKey<R> tag) {
        return isBound() && holder().is(tag);
    }

    @Override
    public boolean is(Holder<R> other) {
        return other.is(key);
    }

    @Override
    public Stream<TagKey<R>> tags() {
        return isBound() ? holder().tags() : Stream.empty();
    }

    @Override
    public boolean areComponentsBound() {
        return isBound() && holder().areComponentsBound();
    }

    @Override
    public DataComponentMap components() {
        return holder().components();
    }

    @Override
    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(key);
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(key);
    }

    @Override
    public Holder.Kind kind() {
        return holder().kind();
    }

    @Override
    public boolean canSerializeIn(HolderOwner<R> owner) {
        return holder().canSerializeIn(owner);
    }

    /** {@return the registry's own holder for this entry} */
    public Holder<R> holder() {
        Registry<R> registry = registry();
        if (registry == null) {
            throw new IllegalStateException("Registry not found for " + key);
        }
        return registry.get(key).orElseThrow(() -> new IllegalStateException("Trying to access unbound holder: " + key));
    }

    /**
     * Called by {@link DeferredRegister} once the value has actually been registered.
     */
    @SuppressWarnings("unchecked")
    void bind(R registered) {
        this.value = (T) registered;
    }

    @SuppressWarnings("unchecked")
    private Registry<R> registry() {
        return (Registry<R>) BuiltInRegistries.REGISTRY.getValue(key.registry());
    }

    @SuppressWarnings("unchecked")
    private T resolve() {
        Registry<R> registry = registry();
        if (registry == null) {
            throw new IllegalStateException("Registry not found for " + key);
        }
        R registered = registry.getValue(key);
        if (registered == null) {
            throw new NullPointerException("Trying to access unbound value: " + key);
        }
        value = (T) registered;
        return value;
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof DeferredHolder<?, ?> other && key.equals(other.key);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + key + "}";
    }
}
