package io.github.joelyeen.mekanismfabric.compat.common.world.chunk;

import net.minecraft.server.level.ServerLevel;

/** Called to let a ticket controller validate the tickets it owns. Not called automatically yet (docs/PORTING.md). */
@FunctionalInterface
public interface LoadingValidationCallback {

    void validateTickets(ServerLevel level, TicketHelper ticketHelper);
}
