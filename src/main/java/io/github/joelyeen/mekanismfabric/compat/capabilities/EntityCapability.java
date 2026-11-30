package io.github.joelyeen.mekanismfabric.compat.capabilities;

import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;

/**
 * A capability that can be queried on a entity.
 */
public final class EntityCapability<T, C> extends BaseCapability<T, C> {

    private static final Map<Identifier, BaseCapability<?, ?>> REGISTRY = BaseCapability.newRegistry();

    /**
     * Creates (or returns the existing) capability with the given name, handler type and context type.
     */
    public static <T, C> EntityCapability<T, C> create(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        return BaseCapability.intern(REGISTRY, name, typeClass, contextClass, EntityCapability::new);
    }

    /** A capability queried with no context ({@code null}). */
    public static <T> EntityCapability<T, Void> createVoid(Identifier name, Class<T> typeClass) {
        return create(name, typeClass, Void.class);
    }

    private EntityCapability(Identifier name, Class<T> typeClass, Class<C> contextClass) {
        super(name, typeClass, contextClass);
    }
}
