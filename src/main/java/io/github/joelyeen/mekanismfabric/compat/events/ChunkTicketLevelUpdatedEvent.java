package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.server.level.ServerLevel;

/** Fired when a chunk's ticket level changes. Nothing posts it yet (docs/PORTING.md). */
public class ChunkTicketLevelUpdatedEvent extends Event {

    private final ServerLevel level;
    private final long chunkPos;
    private final int oldTicketLevel;
    private final int newTicketLevel;

    public ChunkTicketLevelUpdatedEvent(ServerLevel level, long chunkPos, int oldTicketLevel, int newTicketLevel) {
        this.level = level;
        this.chunkPos = chunkPos;
        this.oldTicketLevel = oldTicketLevel;
        this.newTicketLevel = newTicketLevel;
    }

    public ServerLevel getLevel() {
        return level;
    }

    public long getChunkPos() {
        return chunkPos;
    }

    public int getOldTicketLevel() {
        return oldTicketLevel;
    }

    public int getNewTicketLevel() {
        return newTicketLevel;
    }
}
