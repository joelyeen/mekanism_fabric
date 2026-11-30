package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IHolderExtension;
import net.minecraft.core.Holder;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Holder really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Holder.class)
public interface HolderExtensionsMixin<T> extends IHolderExtension<T> {
}
