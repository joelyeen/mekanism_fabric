package io.github.joelyeen.mekanismfabric.compat.client.inject;

import net.minecraft.core.BlockPos;
import java.util.List;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/** NeoForge lets block state models report material flags (e.g. translucency). Not implemented: always false. */
public interface IBlockStateModelExtension {

    default boolean hasMaterialFlag(BlockAndTintGetter level, BlockPos pos, BlockState state, int flag) {
        return false;
    }

    /** NeoForge's position-aware part collection; the default ignores the position and uses vanilla's. */
    default void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, List<BlockStateModelPart> parts) {
        ((BlockStateModel) this).collectParts(random, parts);
    }
}
