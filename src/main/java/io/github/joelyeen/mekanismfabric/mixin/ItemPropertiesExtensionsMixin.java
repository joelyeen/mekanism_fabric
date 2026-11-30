package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IItemPropertiesExtension;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Item.Properties really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Item.Properties.class)
public abstract class ItemPropertiesExtensionsMixin implements IItemPropertiesExtension {
}
