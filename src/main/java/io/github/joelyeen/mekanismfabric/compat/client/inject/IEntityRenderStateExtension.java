package io.github.joelyeen.mekanismfabric.compat.client.inject;

import net.minecraft.util.context.ContextKey;
import org.jspecify.annotations.Nullable;

/** Mimics NeoForge's per-render-state data storage and model part visibility overrides. */
public interface IEntityRenderStateExtension {

    <T> void setRenderData(ContextKey<T> key, @Nullable T value);

    <T> @Nullable T getRenderData(ContextKey<T> key);

    default <T> T getRenderDataOrDefault(ContextKey<T> key, T fallback) {
        T value = getRenderData(key);
        return value == null ? fallback : value;
    }

    /** Records that a named model part should be hidden/shown; applied by ModelPartVisibilityMixin when the model is drawn. */
    void overrideModelPartVisibility(String part, boolean visible);

    default java.util.Map<String, Boolean> getModelPartVisibilityOverrides() {
        return java.util.Map.of();
    }
}
