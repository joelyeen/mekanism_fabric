package io.github.joelyeen.mekanismfabric.compat.client;

import java.util.Map;
import net.minecraft.world.item.crafting.RecipeBookCategory;

public final class RecipeBookManager {

    private RecipeBookManager() {
    }

    /** NeoForge's extra search categories; there are none here. */
    public static Map<RecipeBookCategory, java.util.List<RecipeBookCategory>> getSearchCategories() {
        return Map.of();
    }
}
