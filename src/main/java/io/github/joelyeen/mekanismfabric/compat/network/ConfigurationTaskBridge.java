package io.github.joelyeen.mekanismfabric.compat.network;

import io.github.joelyeen.mekanismfabric.compat.registry.CompatBootstrap;
import net.fabricmc.fabric.api.networking.v1.ServerConfigurationConnectionEvents;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

/** Posts {@link RegisterConfigurationTasksEvent} whenever a client starts the configuration phase. */
public final class ConfigurationTaskBridge {

    private ConfigurationTaskBridge() {
    }

    public static void init() {
        ServerConfigurationConnectionEvents.CONFIGURE.register((handler, server) ->
              CompatBootstrap.MOD_BUS.post(new RegisterConfigurationTasksEvent((ServerConfigurationPacketListenerImpl) handler)));
    }

    /** Ends the given task of a connection; vanilla keeps this private. */
    public static void finishCurrentTask(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener, net.minecraft.server.network.ConfigurationTask.Type type) {
        ((ServerConfigurationPacketListenerImpl) listener).finishCurrentTask(type);
    }
}
