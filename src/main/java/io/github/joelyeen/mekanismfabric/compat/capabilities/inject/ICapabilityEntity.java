package io.github.joelyeen.mekanismfabric.compat.capabilities.inject;

import io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityRegistry;
import io.github.joelyeen.mekanismfabric.compat.capabilities.EntityCapability;
import net.minecraft.world.entity.Entity;

/**
 * Injected into {@link Entity} to provide the capability methods NeoForge patches into it.
 */
public interface ICapabilityEntity {

    default <T, C> T getCapability(EntityCapability<T, C> capability, C context) {
        return CapabilityRegistry.queryEntity((Entity) this, capability, context);
    }

    default <T> T getCapability(EntityCapability<T, Void> capability) {
        return getCapability(capability, null);
    }
}
