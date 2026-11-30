package io.github.joelyeen.mekanismfabric.compat.network;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ConfigurationTask;

/** A configuration phase task that only sends custom payloads. */
public interface ICustomConfigurationTask extends ConfigurationTask {

    void run(Consumer<CustomPacketPayload> sender);

    @Override
    default void start(Consumer<Packet<?>> sender) {
        run(payload -> sender.accept(new ClientboundCustomPayloadPacket(payload)));
    }
}
