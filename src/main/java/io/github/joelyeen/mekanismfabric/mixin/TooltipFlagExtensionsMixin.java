package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.ITooltipFlagExtension;
import net.minecraft.world.item.TooltipFlag;
import org.spongepowered.asm.mixin.Mixin;

/** Makes TooltipFlag really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(TooltipFlag.class)
public interface TooltipFlagExtensionsMixin extends ITooltipFlagExtension {
}
