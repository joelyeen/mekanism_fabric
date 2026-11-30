package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.inject.IKeyMappingExtension;
import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;

/** Makes KeyMapping really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(KeyMapping.class)
public abstract class KeyMappingExtensionsMixin implements IKeyMappingExtension {
}
