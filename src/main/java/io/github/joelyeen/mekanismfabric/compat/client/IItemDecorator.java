package io.github.joelyeen.mekanismfabric.compat.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

/** Draws extra decoration on top of an item in a slot or hotbar. Not called yet, see {@code RegisterItemDecorationsEvent}. */
public interface IItemDecorator {

    /** @return true if something was drawn. */
    boolean render(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int xOffset, int yOffset);
}
