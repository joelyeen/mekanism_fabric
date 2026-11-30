package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.util.ValueIOSerializable;
import net.minecraft.world.level.storage.ValueOutput;

/** Injected into {@code ValueOutput}. */
public interface IValueOutputExtension {

    /** Saves the serializable into a new child with the given key. */
    default void putChild(String key, ValueIOSerializable serializable) {
        serializable.serialize(((ValueOutput) this).child(key));
    }
}
