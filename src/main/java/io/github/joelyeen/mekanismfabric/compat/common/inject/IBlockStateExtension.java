package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.common.ItemAbility;
import io.github.joelyeen.mekanismfabric.compat.common.util.BlockRelocability;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jspecify.annotations.Nullable;

/** Injected into {@code BlockBehaviour.BlockStateBase}. Forwards to the block's extension methods. */
public interface IBlockStateExtension {

    private BlockState self() {
        return (BlockState) (BlockBehaviour.BlockStateBase) this;
    }

    default BlockRelocability getRelocability(LevelReader level, BlockPos pos) {
        return self().getBlock().getRelocability(level, pos, self());
    }

    default int getLightEmission(BlockGetter level, BlockPos pos) {
        return self().getBlock().getLightEmission(self(), level, pos);
    }

    default float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion) {
        return self().getBlock().getExplosionResistance(self(), level, pos, explosion);
    }

    default boolean onDestroyedByPlayer(Level level, BlockPos pos, Player player, ItemStack tool, boolean willHarvest, FluidState fluid) {
        return self().getBlock().onDestroyedByPlayer(self(), level, pos, player, tool, willHarvest, fluid);
    }

    default boolean isFlammable(BlockGetter level, BlockPos pos, Direction face) {
        return self().getBlock().isFlammable(self(), level, pos, face);
    }

    default void onCaughtFire(Level level, BlockPos pos, @Nullable Direction face, @Nullable LivingEntity igniter, ItemStack stack) {
        self().getBlock().onCaughtFire(self(), level, pos, face, igniter, stack);
    }

    default void onNeighborChange(LevelReader level, BlockPos pos, BlockPos neighbor) {
        self().getBlock().onNeighborChange(self(), level, pos, neighbor);
    }

    default boolean getWeakChanges(LevelReader level, BlockPos pos) {
        return self().getBlock().getWeakChanges(self(), level, pos);
    }

    @Nullable
    default BlockState getToolModifiedState(UseOnContext context, ItemAbility ability, boolean simulate) {
        return self().getBlock().getToolModifiedState(self(), context, ability, simulate);
    }

    default ItemStack getCloneItemStack(BlockPos pos, LevelReader level, boolean includeData, Player player) {
        return self().getBlock().getCloneItemStack(level, pos, self(), includeData, player);
    }

    default SoundType getSoundType(LevelReader level, BlockPos pos, @Nullable Entity entity) {
        return self().getBlock().getSoundType(self(), level, pos, entity);
    }
}
