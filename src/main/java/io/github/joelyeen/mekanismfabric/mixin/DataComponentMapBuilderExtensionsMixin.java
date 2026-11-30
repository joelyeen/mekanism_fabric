package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IDataComponentMapBuilderExtension;
import net.minecraft.core.component.DataComponentMap;
import org.spongepowered.asm.mixin.Mixin;

/** Makes DataComponentMap.Builder really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(DataComponentMap.Builder.class)
public abstract class DataComponentMapBuilderExtensionsMixin implements IDataComponentMapBuilderExtension {
}
