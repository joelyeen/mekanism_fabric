package io.github.joelyeen.mekanismfabric.compat.network;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.minecraft.server.network.ServerConfigurationPacketListenerImpl;

/** Fired for every connection entering the configuration phase (see {@link ConfigurationTaskBridge}). */
public class RegisterConfigurationTasksEvent extends Event implements IModBusEvent {

    private final ServerConfigurationPacketListenerImpl listener;

    public RegisterConfigurationTasksEvent(ServerConfigurationPacketListenerImpl listener) {
        this.listener = listener;
    }

    public ServerConfigurationPacketListener getListener() {
        return listener;
    }

    public void register(ICustomConfigurationTask task) {
        listener.addTask(task);
    }
}
