package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IDataComponentPatchExtension;
import net.minecraft.core.component.DataComponentPatch;
import org.spongepowered.asm.mixin.Mixin;

/** Makes DataComponentPatch really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(DataComponentPatch.class)
public abstract class DataComponentPatchExtensionsMixin implements IDataComponentPatchExtension {
}
