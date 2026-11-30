package io.github.joelyeen.mekanismfabric.compat.capabilities.inject;

import io.github.joelyeen.mekanismfabric.compat.capabilities.BlockCapability;
import io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityInvalidation;
import io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Injected into {@link Level} (see {@code fabric.mod.json}, {@code LevelCapabilityMixin}) to provide the capability
 * methods NeoForge patches into it.
 */
public interface ICapabilityLevel {

    default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
        return CapabilityRegistry.queryBlock((Level) this, capability, pos, state, blockEntity, context);
    }

    default <T, C> T getCapability(BlockCapability<T, C> capability, BlockPos pos, C context) {
        return getCapability(capability, pos, null, null, context);
    }

    default void invalidateCapabilities(BlockPos pos) {
        CapabilityInvalidation.invalidate((Level) this, pos);
    }
}
