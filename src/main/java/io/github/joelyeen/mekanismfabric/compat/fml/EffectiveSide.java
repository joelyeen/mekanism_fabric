package io.github.joelyeen.mekanismfabric.compat.fml;

import io.github.joelyeen.mekanismfabric.compat.network.ServerLifecycleHooks;
import net.minecraft.server.MinecraftServer;

/** Tells which logical side the calling thread is working for. */
public final class EffectiveSide {

    private EffectiveSide() {
    }

    public static LogicalSide get() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        return server != null && server.isSameThread() ? LogicalSide.SERVER : LogicalSide.CLIENT;
    }
}
