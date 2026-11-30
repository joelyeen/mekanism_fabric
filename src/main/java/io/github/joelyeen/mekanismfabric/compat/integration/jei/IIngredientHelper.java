package io.github.joelyeen.mekanismfabric.compat.integration.jei;

/** Stand-in for JEI's helper so Mekanism's integration API compiles without JEI. */
public interface IIngredientHelper<T> {

    IIngredientType<T> getIngredientType();
}
