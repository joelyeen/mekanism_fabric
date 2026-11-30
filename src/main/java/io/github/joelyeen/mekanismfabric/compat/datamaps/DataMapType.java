package io.github.joelyeen.mekanismfabric.compat.datamaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Describes a data map: extra per-entry data attached to a registry and loaded from {@code data_maps} in data packs. */
public class DataMapType<R, T> {

    private final Identifier id;
    private final ResourceKey<? extends Registry<R>> registryKey;
    private final Codec<T> codec;
    @Nullable
    private final Codec<T> networkCodec;
    private final boolean mandatorySync;

    protected DataMapType(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec, boolean mandatorySync) {
        this.id = id;
        this.registryKey = registryKey;
        this.codec = codec;
        this.networkCodec = networkCodec;
        this.mandatorySync = mandatorySync;
    }

    public static <T, R> Builder<T, R> builder(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec) {
        return new Builder<>(id, registryKey, codec);
    }

    public Identifier id() {
        return id;
    }

    public ResourceKey<? extends Registry<R>> registryKey() {
        return registryKey;
    }

    public Codec<T> codec() {
        return codec;
    }

    @Nullable
    public Codec<T> networkCodec() {
        return networkCodec;
    }

    public boolean mandatorySync() {
        return mandatorySync;
    }

    public static class Builder<T, R> {

        protected final Identifier id;
        protected final ResourceKey<? extends Registry<R>> registryKey;
        protected final Codec<T> codec;
        @Nullable
        protected Codec<T> networkCodec;
        protected boolean mandatorySync;

        protected Builder(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec) {
            this.id = id;
            this.registryKey = registryKey;
            this.codec = codec;
        }

        public Builder<T, R> synced(Codec<T> networkCodec, boolean mandatory) {
            this.networkCodec = networkCodec;
            this.mandatorySync = mandatory;
            return this;
        }

        public DataMapType<R, T> build() {
            return new DataMapType<>(id, registryKey, codec, networkCodec, mandatorySync);
        }
    }
}
