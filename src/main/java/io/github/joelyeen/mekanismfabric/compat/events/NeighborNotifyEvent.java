package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

/** Mirrors NeoForge's {@code BlockEvent.NeighborNotifyEvent}: fired before a block notifies its neighbours of a change. Nothing posts it for vanilla updates, only {@link EventHooks#onNeighborNotify}. */
public class NeighborNotifyEvent extends Event implements ICancellableEvent {

    private final LevelAccessor level;
    private final BlockPos pos;
    private final BlockState state;
    private final EnumSet<Direction> notifiedSides;
    private final boolean forceRedstoneUpdate;

    public NeighborNotifyEvent(LevelAccessor level, BlockPos pos, BlockState state, EnumSet<Direction> notifiedSides, boolean forceRedstoneUpdate) {
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.notifiedSides = notifiedSides;
        this.forceRedstoneUpdate = forceRedstoneUpdate;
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

    public EnumSet<Direction> getNotifiedSides() {
        return notifiedSides;
    }

    public boolean getForceRedstoneUpdate() {
        return forceRedstoneUpdate;
    }
}
