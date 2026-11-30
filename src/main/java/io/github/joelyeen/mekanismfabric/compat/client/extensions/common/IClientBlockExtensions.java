package io.github.joelyeen.mekanismfabric.compat.client.extensions.common;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Client-side block hooks. The particle hooks are not called yet. */
public interface IClientBlockExtensions {

    default boolean addHitEffects(BlockState state, Level level, BlockPos pos, Direction side, ParticleEngine engine) {
        return false;
    }

    default boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine engine) {
        return false;
    }
}
