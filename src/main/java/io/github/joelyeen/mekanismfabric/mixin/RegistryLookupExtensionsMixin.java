package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IRegistryLookupExtension;
import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(HolderLookup.RegistryLookup.class)
public interface RegistryLookupExtensionsMixin<T> extends IRegistryLookupExtension<T> {
}
