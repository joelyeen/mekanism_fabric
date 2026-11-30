package mekanism.client.gui.recipe_book;

import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.world.inventory.RecipeBookMenu;

/** Inert stand-in, see {@link VirtualRecipeBookComponent}. */
public class VirtualCraftingRecipeBookComponent extends VirtualRecipeBookComponent<RecipeBookMenu> {

    public VirtualCraftingRecipeBookComponent(RecipeBookMenu menu, Supplier<Font> fontSupplier) {
        super(menu, fontSupplier);
    }
}
