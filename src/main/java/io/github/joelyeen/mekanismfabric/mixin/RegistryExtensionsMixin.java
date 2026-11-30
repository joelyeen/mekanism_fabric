package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IRegistryExtension;
import net.minecraft.core.Registry;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Registry really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Registry.class)
public interface RegistryExtensionsMixin<T> extends IRegistryExtension<T> {
}
