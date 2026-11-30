package io.github.joelyeen.mekanismfabric.compat.common.world.chunk;

import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;

/** Lets a validation callback inspect and remove saved tickets. Nothing persists tickets yet, so this is empty. */
public class TicketHelper {

    public Map<BlockPos, TicketSet> getBlockTickets() {
        return Collections.emptyMap();
    }

    public Map<UUID, TicketSet> getEntityTickets() {
        return Collections.emptyMap();
    }

    public void removeAllTickets(BlockPos owner) {
    }

    public void removeAllTickets(UUID owner) {
    }

    public void removeTicket(BlockPos owner, long chunk, boolean ticking) {
    }

    public void removeTicket(UUID owner, long chunk, boolean ticking) {
    }
}
