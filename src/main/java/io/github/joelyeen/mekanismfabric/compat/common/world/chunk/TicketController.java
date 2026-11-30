package io.github.joelyeen.mekanismfabric.compat.common.world.chunk;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import org.jspecify.annotations.Nullable;

/**
 * Forces chunks for an owner. This version uses vanilla forced chunks, which are shared between owners and persist on their own, so
 * a chunk forced by two owners is released as soon as either releases it, and the validation callback is never run.
 */
public class TicketController {

    private final Identifier id;
    @Nullable
    private final LoadingValidationCallback callback;

    public TicketController(Identifier id) {
        this(id, null);
    }

    public TicketController(Identifier id, @Nullable LoadingValidationCallback callback) {
        this.id = id;
        this.callback = callback;
    }

    public Identifier id() {
        return id;
    }

    @Nullable
    public LoadingValidationCallback callback() {
        return callback;
    }

    public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
        return level.setChunkForced(chunkX, chunkZ, add);
    }
}
