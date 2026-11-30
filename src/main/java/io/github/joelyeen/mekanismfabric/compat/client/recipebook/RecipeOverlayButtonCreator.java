package io.github.joelyeen.mekanismfabric.compat.client.recipebook;

/** Creates the overlay buttons of a recipe book. The shape follows how Mekanism calls it: (parent, x, y, id, recipe, context, craftable). */
@FunctionalInterface
public interface RecipeOverlayButtonCreator {

    Object create(Object parent, int x, int y, Object id, Object recipe, Object context, boolean craftable);
}
