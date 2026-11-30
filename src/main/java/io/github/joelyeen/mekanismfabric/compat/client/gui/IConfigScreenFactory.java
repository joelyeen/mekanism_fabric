package io.github.joelyeen.mekanismfabric.compat.client.gui;

import net.minecraft.client.gui.screens.Screen;

public interface IConfigScreenFactory {

    Screen createScreen(io.github.joelyeen.mekanismfabric.compat.config.ModContainer container, Screen parent);
}
