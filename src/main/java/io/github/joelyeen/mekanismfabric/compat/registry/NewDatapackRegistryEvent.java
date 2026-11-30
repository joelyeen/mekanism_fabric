package io.github.joelyeen.mekanismfabric.compat.registry;

import com.mojang.serialization.Codec;
import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/**
 * Forwards datapack registry registrations to Fabric's {@code DynamicRegistries}.
 */
public class NewDatapackRegistryEvent extends Event {

    @Deprecated
    public record Entry<T>(ResourceKey<? extends Registry<T>> key, Codec<T> codec, Codec<T> networkCodec) {
    }

    public <T> void worldRegistry(ResourceKey<? extends Registry<T>> key, Codec<T> codec, Codec<T> networkCodec) {
        net.fabricmc.fabric.api.event.registry.DynamicRegistries.registerSynced(key, codec, networkCodec);
    }

    /** Builder form used by {@code DatapackDeferredRegister}. The configurator is applied to a throwaway builder, see {@link RegistryBuilder}. */
    public static final class WorldRegistryBuilder<T> {
        private ResourceKey<? extends Registry<T>> key;
        private Codec<T> codec;
        private Codec<T> networkCodec;
        private java.util.function.Consumer<RegistryBuilder<T>> configurator = builder -> {
        };

        public WorldRegistryBuilder<T> key(ResourceKey<? extends Registry<T>> key) {
            this.key = key;
            return this;
        }

        public WorldRegistryBuilder<T> codec(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public WorldRegistryBuilder<T> networkCodec(Codec<T> networkCodec) {
            this.networkCodec = networkCodec;
            return this;
        }

        public WorldRegistryBuilder<T> configurator(java.util.function.Consumer<RegistryBuilder<T>> configurator) {
            this.configurator = configurator;
            return this;
        }
    }

    public <T> void worldRegistry(java.util.function.Consumer<WorldRegistryBuilder<T>> consumer) {
        WorldRegistryBuilder<T> builder = new WorldRegistryBuilder<>();
        consumer.accept(builder);
        RegistryBuilder<T> options = new RegistryBuilder<>(builder.key);
        builder.configurator.accept(options);
        DatapackRegistryOptions.record(builder.key, options);
        if (builder.networkCodec == null) {
            dataPackRegistry(builder.key, builder.codec);
        } else {
            worldRegistry(builder.key, builder.codec, builder.networkCodec);
        }
    }

    public <T> void dataPackRegistry(ResourceKey<? extends Registry<T>> key, Codec<T> codec) {
        net.fabricmc.fabric.api.event.registry.DynamicRegistries.register(key, codec);
    }

    public <T> void dataPackRegistry(ResourceKey<? extends Registry<T>> key, Codec<T> codec, Codec<T> networkCodec) {
        net.fabricmc.fabric.api.event.registry.DynamicRegistries.registerSynced(key, codec, networkCodec);
    }
}
