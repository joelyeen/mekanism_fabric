package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IDataComponentPatchBuilderExtension;
import net.minecraft.core.component.DataComponentPatch;
import org.spongepowered.asm.mixin.Mixin;

/** Makes DataComponentPatch.Builder really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(DataComponentPatch.Builder.class)
public abstract class DataComponentPatchBuilderExtensionsMixin implements IDataComponentPatchBuilderExtension {
}
