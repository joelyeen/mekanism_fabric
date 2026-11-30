package io.github.joelyeen.mekanismfabric.compat.network;

import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jspecify.annotations.Nullable;

/**
 * Vanilla's open screen packet carries no extra data, which NeoForge adds for menus (tile position and so on). This sends the data in
 * a separate payload just before the open screen packet, and {@link IContainerFactory} picks it up by container id.
 */
public record MenuDataPayload(int containerId, byte[] data) implements CustomPacketPayload {

    public static final Type<MenuDataPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath("mekanism", "menu_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MenuDataPayload> CODEC = StreamCodec.composite(
          ByteBufCodecs.VAR_INT, MenuDataPayload::containerId,
          ByteBufCodecs.BYTE_ARRAY, MenuDataPayload::data,
          MenuDataPayload::new);

    @Override
    public Type<MenuDataPayload> type() {
        return TYPE;
    }

    /** Client side: data received for menus that are about to be opened. */
    private static final Map<Integer, byte[]> PENDING = new HashMap<>();

    public static void register() {
        PayloadTypeRegistry.clientboundPlay().register(TYPE, CODEC);
    }

    /** Server side. Call after the menu has been created and before the open screen packet is sent. */
    public static void send(ServerPlayer player, MenuProvider provider, AbstractContainerMenu menu) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        provider.writeClientSideData(player, menu, buf);
        byte[] bytes = new byte[buf.readableBytes()];
        buf.readBytes(bytes);
        net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(player, new MenuDataPayload(menu.containerId, bytes));
    }

    /** Client side receiver. */
    public static void handle(MenuDataPayload payload) {
        PENDING.put(payload.containerId(), payload.data());
    }

    /** Client side: the buffer for the menu being created, or null when none was sent. */
    static @Nullable RegistryFriendlyByteBuf take(int containerId, Inventory inventory) {
        byte[] bytes = PENDING.remove(containerId);
        return bytes == null ? null : new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), inventory.player.registryAccess());
    }
}
