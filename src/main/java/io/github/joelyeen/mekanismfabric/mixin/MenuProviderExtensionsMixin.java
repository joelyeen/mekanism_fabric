package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IMenuProviderExtension;
import net.minecraft.world.MenuProvider;
import org.spongepowered.asm.mixin.Mixin;

/** Makes MenuProvider really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(MenuProvider.class)
public interface MenuProviderExtensionsMixin extends IMenuProviderExtension {
}
