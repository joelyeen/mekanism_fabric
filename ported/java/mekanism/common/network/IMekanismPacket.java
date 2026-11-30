package mekanism.common.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import io.github.joelyeen.mekanismfabric.compat.network.IPayloadContext;

public interface IMekanismPacket extends CustomPacketPayload {

    void handle(IPayloadContext context);
}