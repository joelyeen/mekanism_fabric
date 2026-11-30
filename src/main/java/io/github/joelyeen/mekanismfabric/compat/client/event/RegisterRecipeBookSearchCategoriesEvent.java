package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import java.util.ArrayList;
import java.util.List;

/** Registers recipe book categories. Not wired yet. */
public class RegisterRecipeBookSearchCategoriesEvent extends Event implements IModBusEvent {

    private final java.util.Map<Object, net.minecraft.world.item.crafting.RecipeBookCategory[]> categories = new java.util.LinkedHashMap<>();
    private final List<Object> indexers = new ArrayList<>();

    public void register(Object type, net.minecraft.world.item.crafting.RecipeBookCategory... children) {
        categories.put(type, children);
    }

    public void registerResultIndexer(Object... extractors) {
        indexers.addAll(java.util.Arrays.asList(extractors));
    }

    public java.util.Map<Object, net.minecraft.world.item.crafting.RecipeBookCategory[]> categories() {
        return categories;
    }
}
