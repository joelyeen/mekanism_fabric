package io.github.joelyeen.mekanismfabric.compat.network;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Context for a payload received by the server from a player. */
record ServerPayloadContext(ServerPlayNetworking.Context context) implements IPayloadContext {

    @Override
    public Player player() {
        return context.player();
    }

    @Override
    public void reply(CustomPacketPayload payload) {
        ServerPlayNetworking.send(context.player(), payload);
    }

    @Override
    public void disconnect(Component reason) {
        ServerPlayer player = context.player();
        player.connection.disconnect(reason);
    }
}
