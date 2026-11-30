package io.github.joelyeen.mekanismfabric.compat.capabilities.inject;

import io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityInvalidation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Injected into {@link BlockEntity} to provide the capability methods NeoForge patches into it.
 */
public interface ICapabilityBlockEntity {

    /**
     * Notifies capability caches at this block entity's position that its capabilities may have changed.
     */
    default void invalidateCapabilities() {
        BlockEntity self = (BlockEntity) this;
        Level level = self.getLevel();
        if (level != null) {
            CapabilityInvalidation.invalidate(level, self.getBlockPos());
        }
    }
}
