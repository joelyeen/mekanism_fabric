package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.inject.IEntityRenderStateExtension;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.util.context.ContextKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(EntityRenderState.class)
public abstract class EntityRenderStateExtensionsMixin implements IEntityRenderStateExtension {

    @Unique
    private final Map<ContextKey<?>, Object> mekanism$renderData = new HashMap<>();
    @Unique
    private final Map<String, Boolean> mekanism$partVisibility = new HashMap<>();

    @Override
    public <T> void setRenderData(ContextKey<T> key, T value) {
        if (value == null) {
            mekanism$renderData.remove(key);
        } else {
            mekanism$renderData.put(key, value);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getRenderData(ContextKey<T> key) {
        return (T) mekanism$renderData.get(key);
    }

    @Override
    public void overrideModelPartVisibility(String part, boolean visible) {
        mekanism$partVisibility.put(part, visible);
    }

    @Override
    public Map<String, Boolean> getModelPartVisibilityOverrides() {
        return mekanism$partVisibility;
    }
}
