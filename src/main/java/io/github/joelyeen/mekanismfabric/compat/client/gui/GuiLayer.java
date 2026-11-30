package io.github.joelyeen.mekanismfabric.compat.client.gui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A HUD layer, mirroring NeoForge's {@code GuiLayer}. */
@FunctionalInterface
public interface GuiLayer {

    void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker);
}
