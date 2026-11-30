package io.github.joelyeen.mekanismfabric.compat.network;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Registers payload types and handlers. Server handlers are registered right away. Client handlers touch client-only classes,
 * so they are queued and registered by {@link ClientPayloads#registerAll()} from the client entrypoint.
 */
public final class PayloadRegistrar {

    static final List<Runnable> CLIENT_RECEIVERS = new ArrayList<>();

    private final String version;

    public PayloadRegistrar(String version) {
        this.version = version;
    }

    public String version() {
        return version;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToServer(CustomPacketPayload.Type<T> type,
          StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadTypeRegistry.serverboundPlay().register(type, codec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> handler.handle(payload, new ServerPayloadContext(context)));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar playToClient(CustomPacketPayload.Type<T> type,
          StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        CLIENT_RECEIVERS.add(() -> ClientPayloads.registerPlay(type, handler));
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(CustomPacketPayload.Type<T> type,
          StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadTypeRegistry.serverboundConfiguration().register(type, codec);
        //TODO: server side configuration receivers (no packets of this kind exist in Mekanism yet)
        return this;
    }

    public <T extends CustomPacketPayload> PayloadRegistrar configurationToClient(CustomPacketPayload.Type<T> type,
          StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler) {
        PayloadTypeRegistry.clientboundConfiguration().register(type, codec);
        CLIENT_RECEIVERS.add(() -> ClientPayloads.registerConfiguration(type, handler));
        return this;
    }
}
