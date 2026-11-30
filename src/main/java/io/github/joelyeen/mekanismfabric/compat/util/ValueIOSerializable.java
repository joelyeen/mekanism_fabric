package io.github.joelyeen.mekanismfabric.compat.util;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/** Something that can save its state to, and load it from, a value tree. */
public interface ValueIOSerializable {

    void serialize(ValueOutput output);

    void deserialize(ValueInput input);
}
