package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.ITooltipContextExtension;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Item.TooltipContext really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Item.TooltipContext.class)
public interface ItemTooltipContextExtensionsMixin extends ITooltipContextExtension {
}
