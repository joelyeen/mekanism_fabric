package io.github.joelyeen.mekanismfabric.compat.registry;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/** Remembers the {@link RegistryBuilder} options (default key, bake callback) given to datapack registries. */
public final class DatapackRegistryOptions {

    private static final Map<ResourceKey<?>, RegistryBuilder<?>> OPTIONS = new HashMap<>();

    private DatapackRegistryOptions() {
    }

    static void record(ResourceKey<?> key, RegistryBuilder<?> options) {
        OPTIONS.put(key, options);
    }

    @SuppressWarnings("unchecked")
    public static <T> @Nullable RegistryBuilder<T> get(ResourceKey<? extends Registry<T>> key) {
        return (RegistryBuilder<T>) OPTIONS.get(key);
    }
}
