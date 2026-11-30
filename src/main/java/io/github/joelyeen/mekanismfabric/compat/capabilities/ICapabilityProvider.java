package io.github.joelyeen.mekanismfabric.compat.capabilities;

/**
 * Provides a capability for an object (block entity, item stack, entity) and a context. Returns {@code null} if the
 * capability is not available.
 */
@FunctionalInterface
public interface ICapabilityProvider<T, C, CAP> {

    CAP getCapability(T object, C context);
}
