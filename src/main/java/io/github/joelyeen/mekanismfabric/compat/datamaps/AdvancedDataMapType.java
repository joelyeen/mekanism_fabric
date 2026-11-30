package io.github.joelyeen.mekanismfabric.compat.datamaps;

import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** A data map that supports merging values from several data packs and removing values. */
public class AdvancedDataMapType<R, T, VR extends DataMapValueRemover<R, T>> extends DataMapType<R, T> {

    private final DataMapValueMerger<R, T> merger;
    private final Codec<VR> removerCodec;

    private AdvancedDataMapType(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec, boolean mandatory,
          DataMapValueMerger<R, T> merger, Codec<VR> removerCodec) {
        super(id, registryKey, codec, networkCodec, mandatory);
        this.merger = merger;
        this.removerCodec = removerCodec;
    }

    public static <T, R> Builder<T, R, DataMapValueRemover.Default<T, R>> builder(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec) {
        return new Builder<>(id, registryKey, codec, null, false, null, null);
    }

    public DataMapValueMerger<R, T> merger() {
        return merger;
    }

    public Codec<VR> removerCodec() {
        return removerCodec;
    }

    public static class Builder<T, R, VR extends DataMapValueRemover<R, T>> extends DataMapType.Builder<T, R> {

        @Nullable
        private DataMapValueMerger<R, T> merger;
        @Nullable
        private Codec<VR> removerCodec;

        private Builder(Identifier id, ResourceKey<? extends Registry<R>> registryKey, Codec<T> codec, @Nullable Codec<T> networkCodec, boolean mandatory,
              @Nullable DataMapValueMerger<R, T> merger, @Nullable Codec<VR> removerCodec) {
            super(id, registryKey, codec);
            this.networkCodec = networkCodec;
            this.mandatorySync = mandatory;
            this.merger = merger;
            this.removerCodec = removerCodec;
        }

        @Override
        public Builder<T, R, VR> synced(Codec<T> networkCodec, boolean mandatory) {
            this.networkCodec = networkCodec;
            this.mandatorySync = mandatory;
            return this;
        }

        public Builder<T, R, VR> merger(DataMapValueMerger<R, T> merger) {
            this.merger = merger;
            return this;
        }

        public <NVR extends DataMapValueRemover<R, T>> Builder<T, R, NVR> remover(Codec<NVR> removerCodec) {
            return new Builder<>(id, registryKey, codec, networkCodec, mandatorySync, merger, removerCodec);
        }

        @Override
        @SuppressWarnings("unchecked")
        public AdvancedDataMapType<R, T, VR> build() {
            DataMapValueMerger<R, T> usedMerger = merger != null ? merger : (registry, first, firstValue, second, secondValue) -> secondValue;
            Codec<VR> usedRemover = removerCodec != null ? removerCodec : (Codec<VR>) (Codec<?>) DataMapValueRemover.Default.CODEC;
            return new AdvancedDataMapType<>(id, registryKey, codec, networkCodec, mandatorySync, usedMerger, usedRemover);
        }
    }
}
