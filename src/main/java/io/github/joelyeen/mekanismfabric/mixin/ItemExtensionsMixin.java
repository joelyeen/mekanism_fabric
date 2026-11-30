package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IItemExtension;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Item really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Item.class)
public abstract class ItemExtensionsMixin implements IItemExtension {
}
