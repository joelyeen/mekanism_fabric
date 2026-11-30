package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/** Fabric lifecycle callbacks that become NeoForge style events: {@link OnDatapackSyncEvent}. Called from CompatBootstrap. */
public final class ServerEventBridge {

    private static boolean done;

    private ServerEventBridge() {
    }

    public static void init() {
        if (done) {
            return;
        }
        done = true;
        //NeoForge calls the chemical registry's onBake (EmptyChemicalResource#updateEmptyHolder) when the registry is built, nothing does that here, so the empty chemical's
        // holder was only ever set by the client receiving tags: ChemicalStack.EMPTY.typeHolder() threw on a server before that (and on dedicated servers always)
        ServerLifecycleEvents.SERVER_STARTING.register(ServerEventBridge::updateEmptyChemical);
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> updateEmptyChemical(server));
        //NeoForge: player != null when a player joins; player == null once per data pack reload. Fabric also syncs every player after a reload (joined=false), which is skipped here.
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            if (joined && player.level().getServer() != null) {
                NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(player.level().getServer().getPlayerList(), player));
            }
        });
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (success) {
                NeoForge.EVENT_BUS.post(new OnDatapackSyncEvent(server.getPlayerList(), null));
            }
        });
    }

    private static void updateEmptyChemical(net.minecraft.server.MinecraftServer server) {
        try {
            server.registryAccess().lookup(mekanism.api.MekanismRegistries.Keys.CHEMICAL).ifPresentOrElse(registry -> {
                ((mekanism.api.chemical.ChemicalResource.EmptyChemicalResource) mekanism.api.chemical.ChemicalResource.EMPTY).updateEmptyHolder(registry);
                io.github.joelyeen.mekanismfabric.compat.Diag.log("empty-chemical", "empty chemical holder set from the server registry ({} chemicals)", registry.size());
            }, () -> io.github.joelyeen.mekanismfabric.compat.Diag.log("empty-chemical-missing", "server has no chemical registry yet"));
        } catch (RuntimeException e) {
            io.github.joelyeen.mekanismfabric.compat.Diag.log("empty-chemical-error", "could not set the empty chemical holder: {}", e.toString());
        }
    }
}
