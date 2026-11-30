package io.github.joelyeen.mekanismfabric.compat.common.inject;

import net.minecraft.world.item.crafting.RecipeAccess;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;

/** Injected into {@code RecipeAccess}. */
public interface IRecipeAccessExtension {

    default RecipeMap recipeMap() {
        return this instanceof RecipeManager manager ? manager.recipes : RecipeMap.EMPTY;
    }
}
