package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IItemStackExtension;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ItemStack really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(ItemStack.class)
public abstract class ItemStackExtensionsMixin implements IItemStackExtension {
}
