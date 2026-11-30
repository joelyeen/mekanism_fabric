package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.util.ValueIOSerializable;
import net.minecraft.world.level.storage.ValueInput;

/** Injected into {@code ValueInput}. */
public interface IValueInputExtension {

    /** Loads the serializable from the child with the given key, if that child exists. */
    default void readChild(String key, ValueIOSerializable serializable) {
        ((ValueInput) this).child(key).ifPresent(serializable::deserialize);
    }
}
