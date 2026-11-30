package io.github.joelyeen.mekanismfabric.compat.client.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;

/** Client connection events, posted from Fabric's client play connection events. */
public abstract class ClientPlayerNetworkEvent extends Event {

    public static class LoggingIn extends ClientPlayerNetworkEvent {

        private final Connection connection;

        public LoggingIn(Connection connection) {
            this.connection = connection;
        }

        public Connection getConnection() {
            return connection;
        }
    }

    public static class LoggingOut extends ClientPlayerNetworkEvent {

        private final Connection connection;

        public LoggingOut(Connection connection) {
            this.connection = connection;
        }

        public Connection getConnection() {
            return connection;
        }
    }

    /** Fired when the local player is replaced (respawn, dimension change). Not posted yet. */
    public static class Clone extends ClientPlayerNetworkEvent {

        private final LocalPlayer oldPlayer;
        private final LocalPlayer newPlayer;

        public Clone(LocalPlayer oldPlayer, LocalPlayer newPlayer) {
            this.oldPlayer = oldPlayer;
            this.newPlayer = newPlayer;
        }

        public LocalPlayer getOldPlayer() {
            return oldPlayer;
        }

        public LocalPlayer getNewPlayer() {
            return newPlayer;
        }
    }
}
