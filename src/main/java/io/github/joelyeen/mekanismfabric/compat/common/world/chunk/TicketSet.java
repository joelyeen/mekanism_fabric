package io.github.joelyeen.mekanismfabric.compat.common.world.chunk;

import it.unimi.dsi.fastutil.longs.LongSet;

/** The chunks a ticket owner has forced, split by whether they also do natural spawning. */
public record TicketSet(LongSet normal, LongSet naturalSpawning) {
}
