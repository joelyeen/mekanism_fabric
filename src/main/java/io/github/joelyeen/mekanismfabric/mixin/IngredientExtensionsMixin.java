package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IIngredientExtension;
import net.minecraft.world.item.crafting.Ingredient;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Ingredient really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Ingredient.class)
public abstract class IngredientExtensionsMixin implements IIngredientExtension {
}
