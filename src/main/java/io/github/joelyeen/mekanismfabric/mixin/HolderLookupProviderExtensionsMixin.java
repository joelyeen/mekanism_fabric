package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IHolderLookupProviderExtension;
import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.Mixin;

/** Makes HolderLookup.Provider really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(HolderLookup.Provider.class)
public interface HolderLookupProviderExtensionsMixin extends IHolderLookupProviderExtension {
}
