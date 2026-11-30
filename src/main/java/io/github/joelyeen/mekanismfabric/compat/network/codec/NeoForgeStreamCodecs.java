package io.github.joelyeen.mekanismfabric.compat.network.codec;

import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public final class NeoForgeStreamCodecs {

    private NeoForgeStreamCodecs() {
    }

    /** A stream codec whose delegate is only created the first time it is used. */
    public static <B, V> StreamCodec<B, V> lazy(Supplier<? extends StreamCodec<B, V>> supplier) {
        return new StreamCodec<>() {
            private volatile StreamCodec<B, V> delegate;

            private StreamCodec<B, V> delegate() {
                StreamCodec<B, V> codec = delegate;
                if (codec == null) {
                    codec = supplier.get();
                    delegate = codec;
                }
                return codec;
            }

            @Override
            public V decode(B buf) {
                return delegate().decode(buf);
            }

            @Override
            public void encode(B buf, V value) {
                delegate().encode(buf, value);
            }
        };
    }

    /** Writes an enum as its ordinal. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static <B extends ByteBuf, E extends Enum<E>> StreamCodec<B, E> enumCodec(Class<E> enumClass) {
        return (StreamCodec) enumCodecInternal(enumClass);
    }

    private static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodecInternal(Class<E> enumClass) {
        E[] constants = enumClass.getEnumConstants();
        return new StreamCodec<>() {
            @Override
            public E decode(ByteBuf buf) {
                return constants[ByteBufCodecs.VAR_INT.decode(buf)];
            }

            @Override
            public void encode(ByteBuf buf, E value) {
                ByteBufCodecs.VAR_INT.encode(buf, value.ordinal());
            }
        };
    }
}
