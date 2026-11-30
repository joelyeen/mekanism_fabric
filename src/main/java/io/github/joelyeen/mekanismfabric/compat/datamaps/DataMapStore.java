package io.github.joelyeen.mekanismfabric.compat.datamaps;

import java.util.Collections;
import java.util.concurrent.ConcurrentHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Holds registered data map types and their loaded values. Values are filled in by the data pack loader
 * (see DataMapLoader); read from server and client threads, so the maps are concurrent.
 */
public final class DataMapStore {

    private static final Map<Identifier, DataMapType<?, ?>> TYPES = java.util.Collections.synchronizedMap(new LinkedHashMap<>());
    private static final Map<Identifier, Map<ResourceKey<?>, Object>> VALUES = new ConcurrentHashMap<>();

    private DataMapStore() {
    }

    public static void registerType(DataMapType<?, ?> type) {
        TYPES.put(type.id(), type);
    }

    public static Map<Identifier, DataMapType<?, ?>> types() {
        return Collections.unmodifiableMap(TYPES);
    }

    /** Replaces the values of a type. */
    public static void setValues(DataMapType<?, ?> type, Map<ResourceKey<?>, Object> values) {
        VALUES.put(type.id(), values);
    }

    public static void clear() {
        VALUES.clear();
    }

    @Nullable
    @SuppressWarnings("unchecked")
    public static <R, T> T get(DataMapType<R, T> type, ResourceKey<R> key) {
        Map<ResourceKey<?>, Object> values = VALUES.get(type.id());
        return values == null ? null : (T) values.get(key);
    }

    @SuppressWarnings("unchecked")
    public static <R, T> Map<ResourceKey<R>, T> getAll(DataMapType<R, T> type) {
        Map<ResourceKey<?>, Object> values = VALUES.get(type.id());
        return values == null ? Map.of() : (Map<ResourceKey<R>, T>) (Map<?, ?>) Collections.unmodifiableMap(values);
    }
}
