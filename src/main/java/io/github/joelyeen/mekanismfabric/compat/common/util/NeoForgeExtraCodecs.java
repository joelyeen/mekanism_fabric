package io.github.joelyeen.mekanismfabric.compat.common.util;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import java.util.function.Function;

public final class NeoForgeExtraCodecs {

    private NeoForgeExtraCodecs() {
    }

    /** Decodes with {@code primary} and falls back to {@code alternative}; always encodes with {@code primary}. */
    public static <T> MapCodec<T> withAlternative(MapCodec<T> primary, MapCodec<? extends T> alternative) {
        return withAlternativeImpl(primary, alternative);
    }

    private static <T, S extends T> MapCodec<T> withAlternativeImpl(MapCodec<T> primary, MapCodec<S> alternative) {
        return Codec.mapEither(primary, alternative).xmap(either -> either.<T>map(Function.identity(), Function.identity()), Either::left);
    }

    /** A field that can be read under any of the given names, and is written under the first one. */
    public static <A> MapCodec<A> aliasedFieldOf(Codec<A> codec, String name, String... aliases) {
        MapCodec<A> result = codec.fieldOf(name);
        for (String alias : aliases) {
            result = withAlternative(result, codec.fieldOf(alias));
        }
        return result;
    }

    /** An optional field that falls back to the default when missing, but is always written out. */
    public static <A> MapCodec<A> optionalFieldAlwaysWrite(Codec<A> codec, String name, A defaultValue) {
        return codec.optionalFieldOf(name).xmap(value -> value.orElse(defaultValue), Optional::of);
    }
}
