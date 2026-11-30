package io.github.joelyeen.mekanismfabric.compat.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Client to server sending. Only load on the client. */
public final class ClientPacketDistributor {

    private ClientPacketDistributor() {
    }

    public static void sendToServer(CustomPacketPayload payload, CustomPacketPayload... extra) {
        ClientPlayNetworking.send(payload);
        for (CustomPacketPayload other : extra) {
            ClientPlayNetworking.send(other);
        }
    }
}
