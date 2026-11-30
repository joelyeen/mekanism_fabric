package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.server.MinecraftServer;

public class ServerStoppedEvent extends Event {

    private final MinecraftServer server;

    public ServerStoppedEvent(MinecraftServer server) {
        this.server = server;
    }

    public MinecraftServer getServer() {
        return server;
    }
}
