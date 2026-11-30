package io.github.joelyeen.mekanismfabric.compat.util;

import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import net.minecraft.world.item.crafting.Ingredient;

public final class IngredientHelper {

    private IngredientHelper() {
    }

    /** NeoForge's {@code Ingredient#isCustom}: whether matching depends on more than the item (a Fabric custom ingredient). */
    public static boolean isCustom(Ingredient ingredient) {
        return ((FabricIngredient) (Object) ingredient).getCustomIngredient() != null;
    }
}
