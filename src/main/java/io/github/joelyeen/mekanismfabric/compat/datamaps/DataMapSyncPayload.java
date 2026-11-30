package io.github.joelyeen.mekanismfabric.compat.datamaps;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

/** Server to client: the values of all synced data maps, as UTF-8 JSON (see {@link DataMapLoader}). */
public record DataMapSyncPayload(byte[] json) implements CustomPacketPayload {

    public static final Type<DataMapSyncPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("mekanism", "data_maps"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DataMapSyncPayload> CODEC = StreamCodec.composite(
          ByteBufCodecs.BYTE_ARRAY, DataMapSyncPayload::json,
          DataMapSyncPayload::new);

    @Override
    public Type<DataMapSyncPayload> type() {
        return TYPE;
    }
}
