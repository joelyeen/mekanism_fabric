package io.github.joelyeen.mekanismfabric.compat.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** The state of a block at one moment, so it can be put back. Block entity data is not captured. */
public final class BlockSnapshot {

    private final ResourceKey<Level> dimension;
    private final LevelAccessor level;
    private final BlockPos pos;
    private final BlockState state;
    private final int flags;

    private BlockSnapshot(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos, BlockState state, int flags) {
        this.dimension = dimension;
        this.level = level;
        this.pos = pos.immutable();
        this.state = state;
        this.flags = flags;
    }

    public static BlockSnapshot create(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos) {
        return create(dimension, level, pos, Block.UPDATE_ALL);
    }

    public static BlockSnapshot create(ResourceKey<Level> dimension, LevelAccessor level, BlockPos pos, int flags) {
        return new BlockSnapshot(dimension, level, pos, level.getBlockState(pos), flags);
    }

    public ResourceKey<Level> getDimension() {
        return dimension;
    }

    public LevelAccessor getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }

    public BlockState getState() {
        return state;
    }

    public int getFlags() {
        return flags;
    }

    public boolean restore() {
        return restore(flags);
    }

    public boolean restore(int flags) {
        return level.setBlock(pos, state, flags);
    }
}
