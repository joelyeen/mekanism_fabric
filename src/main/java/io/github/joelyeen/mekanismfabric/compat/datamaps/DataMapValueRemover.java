package io.github.joelyeen.mekanismfabric.compat.datamaps;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

public interface DataMapValueRemover<R, T> {

    Optional<T> remove(T value, Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> source, R object);

    /** Removes the whole value. */
    final class Default<T, R> implements DataMapValueRemover<R, T> {

        public static final Codec<Default<?, ?>> CODEC = MapCodec.<Default<?, ?>>unit(() -> new Default<Object, Object>()).codec();

        @Override
        public Optional<T> remove(T value, Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> source, R object) {
            return Optional.empty();
        }
    }
}
