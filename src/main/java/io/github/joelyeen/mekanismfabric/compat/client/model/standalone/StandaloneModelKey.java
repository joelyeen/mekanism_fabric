package io.github.joelyeen.mekanismfabric.compat.client.model.standalone;

import net.minecraft.client.resources.model.ModelDebugName;

/** Identifies a standalone (non block state, non item) model, as in NeoForge. Standalone model baking is not wired to Fabric yet. */
public final class StandaloneModelKey<T> {

    private final ModelDebugName name;

    public StandaloneModelKey(ModelDebugName name) {
        this.name = name;
    }

    public ModelDebugName name() {
        return name;
    }

    @Override
    public String toString() {
        return "StandaloneModelKey[" + name.debugName() + "]";
    }
}
