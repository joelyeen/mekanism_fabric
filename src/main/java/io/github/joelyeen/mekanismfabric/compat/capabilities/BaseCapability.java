package io.github.joelyeen.mekanismfabric.compat.capabilities;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.Identifier;

/**
 * A named capability: a handler type {@code T} that can be queried with a context {@code C}. Capabilities are
 * unique by name within their kind (block, item, entity), so creating the same one twice returns the same instance.
 */
public abstract class BaseCapability<T, C> {

    private final Identifier name;
    private final Class<T> typeClass;
    private final Class<C> contextClass;

    protected BaseCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        this.name = Objects.requireNonNull(name);
        this.typeClass = Objects.requireNonNull(typeClass);
        this.contextClass = Objects.requireNonNull(contextClass);
    }

    public Identifier name() {
        return name;
    }

    public Class<T> typeClass() {
        return typeClass;
    }

    public Class<C> contextClass() {
        return contextClass;
    }

    @SuppressWarnings("unchecked")
    static <CAP extends BaseCapability<T, C>, T, C> CAP intern(Map<Identifier, BaseCapability<?, ?>> registry, Identifier name, Class<T> typeClass,
          Class<C> contextClass, CapabilityFactory<CAP, T, C> factory) {
        BaseCapability<?, ?> existing = registry.computeIfAbsent(name, key -> factory.create(key, typeClass, contextClass));
        if (existing.typeClass != typeClass || existing.contextClass != contextClass) {
            throw new IllegalStateException("Capability " + name + " already exists with type " + existing.typeClass.getName() + " and context "
                                            + existing.contextClass.getName());
        }
        return (CAP) existing;
    }

    static Map<Identifier, BaseCapability<?, ?>> newRegistry() {
        return new ConcurrentHashMap<>();
    }

    @FunctionalInterface
    interface CapabilityFactory<CAP, T, C> {

        CAP create(Identifier name, Class<T> typeClass, Class<C> contextClass);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" + name + "}";
    }
}
