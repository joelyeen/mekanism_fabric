package io.github.joelyeen.mekanismfabric.compat.attachment;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import io.github.joelyeen.mekanismfabric.compat.network.ServerLifecycleHooks;
import io.github.joelyeen.mekanismfabric.compat.util.ValueIOSerializable;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.resources.Identifier;
import java.util.function.BiPredicate;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.jspecify.annotations.Nullable;

/**
 * Description of a piece of data attached to a level, chunk or entity. Storage and persistence on the holders is
 * a separate step (built on Fabric's attachment API) and not wired up yet.
 */
public final class AttachmentType<T> {

    @FunctionalInterface
    public interface CopyHandler<T> {

        @Nullable
        T copy(T value, Object holder, Object registries);
    }

    private final Supplier<T> defaultSupplier;
    @Nullable
    private final MapCodec<T> codec;
    @Nullable
    private final Predicate<T> shouldSerialize;
    @Nullable
    private final CopyHandler<T> copyHandler;
    @Nullable
    private final BiPredicate<Object, Object> syncPredicate;
    @Nullable
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> syncCodec;

    private AttachmentType(Builder<T> b) {
        this.defaultSupplier = b.defaultSupplier;
        this.codec = b.codec;
        this.shouldSerialize = b.shouldSerialize;
        this.copyHandler = b.copyHandler;
        this.syncPredicate = b.syncPredicate;
        this.syncCodec = b.syncCodec;
    }

    public static <T> Builder<T> builder(Supplier<T> defaultSupplier) {
        return new Builder<>(defaultSupplier);
    }

    /** For types that persist themselves; the value type is expected to carry its own (de)serialization. */
    public static <T> Builder<T> serializable(Supplier<T> defaultSupplier) {
        Builder<T> builder = new Builder<>(defaultSupplier);
        builder.selfSerializing = true;
        return builder;
    }

    private net.fabricmc.fabric.api.attachment.v1.AttachmentType<T> fabricType;

    /**
     * Creates the matching Fabric attachment once this type's registry name is known. Called by
     * {@code CompatBootstrap} after registration, before any world is loaded. Sync and the serialize predicate are not mapped yet.
     */
    public synchronized void bind(Identifier id) {
        if (fabricType != null) {
            return;
        }
        AttachmentRegistry.Builder<T> builder = AttachmentRegistry.builder();
        builder.initializer(defaultSupplier);
        if (codec != null) {
            builder.persistent(codec.codec());
        } else if (selfSerializingFlag) {
            //Types that save themselves (radiation sources, meltdowns, multiblock caches) go through a ValueOutput/ValueInput backed codec
            builder.persistent(selfSerializingCodec());
        }
        //Note: NeoForge's copyHandler is not the same as copy on death (Mekanism explicitly does not copy radiation on death), so only an explicit request maps
        if (copyOnDeath) {
            builder.copyOnDeath();
        }
        if (syncCodec != null) {
            BiPredicate<Object, Object> predicate = syncPredicate;
            builder.syncWith(syncCodec, predicate == null ? AttachmentSyncPredicate.all() : (target, player) -> predicate.test(target, player));
        }
        fabricType = builder.buildAndRegister(id);
    }

    /** Codec for a {@link ValueIOSerializable} value: a compound tag written/read through {@link TagValueOutput}/{@link TagValueInput}. */
    private Codec<T> selfSerializingCodec() {
        return new Codec<>() {
            @Override
            public <U> DataResult<Pair<T, U>> decode(DynamicOps<U> ops, U input) {
                return CompoundTag.CODEC.decode(ops, input).flatMap(pair -> {
                    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                    if (server == null) {
                        return DataResult.error(() -> "No server to provide registries for self serializing attachment");
                    }
                    try {
                        T value = defaultSupplier.get();
                        if (!(value instanceof ValueIOSerializable serializable)) {
                            return DataResult.error(() -> "Attachment value is not ValueIOSerializable");
                        }
                        serializable.deserialize(TagValueInput.create(ProblemReporter.DISCARDING, server.registryAccess(), pair.getFirst()));
                        return DataResult.success(Pair.of(value, pair.getSecond()));
                    } catch (RuntimeException e) {
                        return DataResult.error(() -> "Failed to read self serializing attachment: " + e);
                    }
                });
            }

            @Override
            public <U> DataResult<U> encode(T value, DynamicOps<U> ops, U prefix) {
                MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                if (server == null) {
                    return DataResult.error(() -> "No server to provide registries for self serializing attachment");
                }
                if (!(value instanceof ValueIOSerializable serializable)) {
                    return DataResult.error(() -> "Attachment value is not ValueIOSerializable");
                }
                try {
                    TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, server.registryAccess());
                    serializable.serialize(output);
                    return CompoundTag.CODEC.encode(output.buildResult(), ops, prefix);
                } catch (RuntimeException e) {
                    return DataResult.error(() -> "Failed to write self serializing attachment: " + e);
                }
            }
        };
    }

    public net.fabricmc.fabric.api.attachment.v1.AttachmentType<T> fabric() {
        if (fabricType == null) {
            throw new IllegalStateException("Attachment type used before registration finished");
        }
        return fabricType;
    }

    public T createDefault() {
        return defaultSupplier.get();
    }

    @Nullable
    public MapCodec<T> codec() {
        return codec;
    }

    public boolean isSelfSerializing() {
        return codec == null && shouldSerialize == null && selfSerializingFlag;
    }

    private boolean selfSerializingFlag;
    private boolean copyOnDeath;

    public boolean shouldSerialize(T value) {
        return shouldSerialize == null || shouldSerialize.test(value);
    }

    @Nullable
    public CopyHandler<T> copyHandler() {
        return copyHandler;
    }

    @Nullable
    public BiPredicate<Object, Object> syncPredicate() {
        return syncPredicate;
    }

    @Nullable
    public StreamCodec<? super RegistryFriendlyByteBuf, T> syncCodec() {
        return syncCodec;
    }

    public static final class Builder<T> {

        private final Supplier<T> defaultSupplier;
        private MapCodec<T> codec;
        private Predicate<T> shouldSerialize;
        private CopyHandler<T> copyHandler;
        private BiPredicate<Object, Object> syncPredicate;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> syncCodec;
        private boolean selfSerializing;
        private boolean copyOnDeath;

        private Builder(Supplier<T> defaultSupplier) {
            this.defaultSupplier = defaultSupplier;
        }

        public Builder<T> serialize(MapCodec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> serialize(MapCodec<T> codec, Predicate<T> shouldSerialize) {
            this.codec = codec;
            this.shouldSerialize = shouldSerialize;
            return this;
        }

        public Builder<T> copyHandler(CopyHandler<T> copyHandler) {
            this.copyHandler = copyHandler;
            return this;
        }

        public Builder<T> copyOnDeath() {
            this.copyHandler = (value, _, _) -> value;
            this.copyOnDeath = true;
            return this;
        }

        @SuppressWarnings("unchecked")
        public <H> Builder<T> sync(BiPredicate<H, ?> predicate, StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            this.syncPredicate = (BiPredicate<Object, Object>) (BiPredicate<?, ?>) predicate;
            this.syncCodec = codec;
            return this;
        }

        public Builder<T> sync(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            this.syncCodec = codec;
            return this;
        }

        public AttachmentType<T> build() {
            AttachmentType<T> type = new AttachmentType<>(this);
            type.selfSerializingFlag = selfSerializing;
            type.copyOnDeath = copyOnDeath;
            return type;
        }
    }
}
