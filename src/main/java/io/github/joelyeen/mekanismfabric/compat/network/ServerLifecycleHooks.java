package io.github.joelyeen.mekanismfabric.compat.network;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.server.MinecraftServer;
import org.jspecify.annotations.Nullable;

/** Tracks the running server, like NeoForge's class of the same name. */
public final class ServerLifecycleHooks {

    private static volatile @Nullable MinecraftServer server;

    private ServerLifecycleHooks() {
    }

    /** Hooks the lifecycle events. Call once from the common entrypoint. */
    public static void init() {
        ServerLifecycleEvents.SERVER_STARTING.register(started -> server = started);
        ServerLifecycleEvents.SERVER_STOPPED.register(stopped -> server = null);
    }

    public static @Nullable MinecraftServer getCurrentServer() {
        return server;
    }

    public static MinecraftServer require() {
        MinecraftServer current = server;
        if (current == null) {
            throw new IllegalStateException("No server is running");
        }
        return current;
    }
}
