package io.github.joelyeen.mekanismfabric.compat.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/**
 * Client side payload receivers. Only load this class on the client: call {@link #registerAll()} from the client entrypoint
 * after the common entrypoint has registered payloads.
 */
public final class ClientPayloads {

    private ClientPayloads() {
    }

    public static void registerAll() {
        ClientPlayNetworking.registerGlobalReceiver(MenuDataPayload.TYPE, (payload, _) -> MenuDataPayload.handle(payload));
        ClientPlayNetworking.registerGlobalReceiver(io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapSyncPayload.TYPE, (payload, context) ->
              io.github.joelyeen.mekanismfabric.compat.datamaps.DataMapLoader.handleClient(payload, context.client().getConnection().registryAccess(), context.client().hasSingleplayerServer()));
        PayloadRegistrar.CLIENT_RECEIVERS.forEach(Runnable::run);
        PayloadRegistrar.CLIENT_RECEIVERS.clear();
    }

    static <T extends CustomPacketPayload> void registerPlay(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new IPayloadContext() {
            @Override
            public Player player() {
                return context.player();
            }

            @Override
            public void reply(CustomPacketPayload reply) {
                ClientPlayNetworking.send(reply);
            }

            @Override
            public void disconnect(Component reason) {
                context.client().getConnection().getConnection().disconnect(reason);
            }
        }));
    }

    static <T extends CustomPacketPayload> void registerConfiguration(CustomPacketPayload.Type<T> type, IPayloadHandler<T> handler) {
        ClientConfigurationNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new IPayloadContext() {
            @Override
            public Player player() {
                throw new UnsupportedOperationException("There is no player during the configuration phase");
            }

            @Override
            public void reply(CustomPacketPayload reply) {
                ClientConfigurationNetworking.send(reply);
            }

            @Override
            public void disconnect(Component reason) {
                context.responseSender().disconnect(reason);
            }
        }));
    }
}
