package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IRecipeAccessExtension;
import net.minecraft.world.item.crafting.RecipeAccess;
import org.spongepowered.asm.mixin.Mixin;

/** Makes RecipeAccess really implement the injected interface; Loom only injects it at compile time. */
@Mixin(RecipeAccess.class)
public interface RecipeAccessExtensionsMixin extends IRecipeAccessExtension {
}
