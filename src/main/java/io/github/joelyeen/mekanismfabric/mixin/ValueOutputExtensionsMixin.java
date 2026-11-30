package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IValueOutputExtension;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ValueOutput really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(ValueOutput.class)
public interface ValueOutputExtensionsMixin extends IValueOutputExtension {
}
