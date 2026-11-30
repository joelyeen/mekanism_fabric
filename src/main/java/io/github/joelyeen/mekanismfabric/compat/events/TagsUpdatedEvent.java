package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.core.RegistryAccess;

public class TagsUpdatedEvent extends Event {

    public enum UpdateCause {
        SERVER_DATA_LOAD,
        CLIENT_PACKET_RECEIVED
    }

    private final RegistryAccess registries;
    private final UpdateCause cause;
    private final boolean integratedServer;

    public TagsUpdatedEvent(RegistryAccess registries, UpdateCause cause, boolean integratedServer) {
        this.registries = registries;
        this.cause = cause;
        this.integratedServer = integratedServer;
    }

    public RegistryAccess getRegistries() {
        return registries;
    }

    public UpdateCause getUpdateCause() {
        return cause;
    }

    public boolean shouldUpdateStaticData() {
        return cause == UpdateCause.SERVER_DATA_LOAD || !integratedServer;
    }

    /** Posted on the client when the tags arrive from the server. */
    public static class ClientPacketReceived extends TagsUpdatedEvent {

        public ClientPacketReceived(RegistryAccess registries, boolean integratedServer) {
            super(registries, UpdateCause.CLIENT_PACKET_RECEIVED, integratedServer);
        }
    }
}
