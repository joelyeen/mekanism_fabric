package io.github.joelyeen.mekanismfabric.compat.common;

import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Things that can be sheared by a tool such as the Meka-Tool. */
public interface IShearable {

    default boolean isShearable(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        return false;
    }

    default void spawnShearedDrop(net.minecraft.server.level.ServerLevel level, BlockPos pos, ItemStack drop) {
        net.minecraft.world.level.block.Block.popResource(level, pos, drop);
    }

    default List<ItemStack> onSheared(@Nullable Player player, ItemStack item, Level level, BlockPos pos) {
        return Collections.emptyList();
    }
}
