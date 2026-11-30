package io.github.joelyeen.mekanismfabric.compat.model.data;

import java.util.IdentityHashMap;
import java.util.Map;
import org.jspecify.annotations.Nullable;

/** Extra render data supplied by a block entity. Nothing consumes it on Fabric yet (client work is still open). */
public final class ModelData {

    public static final ModelData EMPTY = new ModelData(Map.of());

    private final Map<ModelProperty<?>, Object> properties;

    private ModelData(Map<ModelProperty<?>, Object> properties) {
        this.properties = properties;
    }

    public static <T> ModelData of(ModelProperty<T> property, @Nullable T value) {
        return builder().with(property, value).build();
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean has(ModelProperty<?> property) {
        return properties.containsKey(property);
    }

    @SuppressWarnings("unchecked")
    @Nullable
    public <T> T get(ModelProperty<T> property) {
        return (T) properties.get(property);
    }

    public Builder derive() {
        Builder builder = new Builder();
        builder.properties.putAll(properties);
        return builder;
    }

    public static final class Builder {

        private final Map<ModelProperty<?>, Object> properties = new IdentityHashMap<>();

        public <T> Builder with(ModelProperty<T> property, @Nullable T value) {
            properties.put(property, value);
            return this;
        }

        public ModelData build() {
            return new ModelData(new IdentityHashMap<>(properties));
        }
    }
}
