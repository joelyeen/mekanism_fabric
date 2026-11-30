package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IValueInputExtension;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ValueInput really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(ValueInput.class)
public interface ValueInputExtensionsMixin extends IValueInputExtension {
}
