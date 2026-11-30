package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.inject.IGuiGraphicsExtractorExtension;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorExtensionsMixin implements IGuiGraphicsExtractorExtension {

    @Shadow
    @org.spongepowered.asm.mixin.Final
    private GuiGraphicsExtractor.ScissorStack scissorStack;
    @Shadow
    @org.spongepowered.asm.mixin.Final
    private GuiRenderState guiRenderState;

    @Override
    public ScreenRectangle peekScissorStack() {
        return scissorStack.peek();
    }

    @Override
    public void submitGuiElementRenderState(GuiElementRenderState state) {
        guiRenderState.addGuiElement(state);
    }

    @Override
    public void submitPictureInPictureRenderState(PictureInPictureRenderState state) {
        guiRenderState.addPicturesInPictureState(state);
    }
}
