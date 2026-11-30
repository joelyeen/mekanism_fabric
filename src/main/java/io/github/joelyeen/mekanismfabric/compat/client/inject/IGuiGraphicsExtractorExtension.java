package io.github.joelyeen.mekanismfabric.compat.client.inject;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** Mimics the NeoForge additions to the GUI graphics object. */
public interface IGuiGraphicsExtractorExtension {

    @Nullable
    ScreenRectangle peekScissorStack();

    void submitGuiElementRenderState(GuiElementRenderState state);

    void submitPictureInPictureRenderState(PictureInPictureRenderState state);

    default void setTooltipForNextFrame(Font font, List<Component> lines, Optional<TooltipComponent> image, ItemStack stack, int x, int y) {
        ((GuiGraphicsExtractor) this).setTooltipForNextFrame(font, lines, image, x, y, stack.get(DataComponents.TOOLTIP_STYLE));
    }

    default void setComponentTooltipForNextFrame(Font font, List<Component> lines, int x, int y, ItemStack stack, @Nullable Identifier style) {
        ((GuiGraphicsExtractor) this).setComponentTooltipForNextFrame(font, lines, x, y, style);
    }
}
