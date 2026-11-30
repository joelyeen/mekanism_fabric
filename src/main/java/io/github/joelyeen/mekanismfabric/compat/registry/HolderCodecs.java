package io.github.joelyeen.mekanismfabric.compat.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;

/**
 * Vanilla's {@code Registry.holderByNameCodec()} can only encode {@link Holder.Reference}s (it errors with "Unregistered holder"
 * for anything else). {@link DeferredHolder} is not a reference, so encoding goes through the registry's own reference holder.
 */
public final class HolderCodecs {

    private HolderCodecs() {
    }

    public static <T> Holder<T> normalize(Registry<T> registry, Holder<T> holder) {
        if (holder instanceof Holder.Reference<T> || holder == null) {
            return holder;
        }
        return holder.unwrapKey().flatMap(registry::get).<Holder<T>>map(h -> h).orElse(holder);
    }

    public static <T> Codec<Holder<T>> byName(Registry<T> registry) {
        Codec<Holder<T>> base = registry.holderByNameCodec();
        return new Codec<>() {
            @Override
            public <O> DataResult<Pair<Holder<T>, O>> decode(DynamicOps<O> ops, O input) {
                return base.decode(ops, input);
            }

            @Override
            public <O> DataResult<O> encode(Holder<T> input, DynamicOps<O> ops, O prefix) {
                return base.encode(normalize(registry, input), ops, prefix);
            }

            @Override
            public String toString() {
                return "HolderByName[" + registry + "]";
            }
        };
    }
}
