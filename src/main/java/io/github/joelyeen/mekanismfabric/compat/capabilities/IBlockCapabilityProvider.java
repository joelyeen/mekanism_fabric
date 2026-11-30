package io.github.joelyeen.mekanismfabric.compat.capabilities;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Provides a capability for a block position. {@code blockEntity} is {@code null} if the block has none or it is not known.
 */
@FunctionalInterface
public interface IBlockCapabilityProvider<CAP, C> {

    CAP getCapability(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context);
}
