package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IDataComponentGetterExtension;
import net.minecraft.core.component.DataComponentGetter;
import org.spongepowered.asm.mixin.Mixin;

/** Makes DataComponentGetter really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(DataComponentGetter.class)
public interface DataComponentGetterExtensionsMixin extends IDataComponentGetterExtension {
}
