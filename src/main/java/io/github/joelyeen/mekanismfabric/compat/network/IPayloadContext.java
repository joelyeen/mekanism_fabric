package io.github.joelyeen.mekanismfabric.compat.network;

import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

/** What a payload handler gets to know about the connection a payload arrived on. */
public interface IPayloadContext {

    /** {@return the player that sent the payload (on the server) or the local player (on the client)} */
    Player player();

    /** Sends a payload back to the sender. */
    void reply(CustomPacketPayload payload);

    /** Disconnects the sender with the given message. */
    void disconnect(Component reason);
}
