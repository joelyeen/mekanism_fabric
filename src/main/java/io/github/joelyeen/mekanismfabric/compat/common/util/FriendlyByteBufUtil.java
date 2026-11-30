package io.github.joelyeen.mekanismfabric.compat.common.util;

import io.netty.buffer.Unpooled;
import java.util.function.Consumer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;

public final class FriendlyByteBufUtil {

    private FriendlyByteBufUtil() {
    }

    /** Writes custom data into a fresh registry-aware buffer and returns the bytes that were written. */
    public static byte[] writeCustomData(Consumer<RegistryFriendlyByteBuf> writer, RegistryAccess registryAccess) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), registryAccess);
        try {
            writer.accept(buffer);
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return bytes;
        } finally {
            buffer.release();
        }
    }
}
