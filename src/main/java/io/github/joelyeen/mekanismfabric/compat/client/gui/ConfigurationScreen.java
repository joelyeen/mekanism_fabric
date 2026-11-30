package io.github.joelyeen.mekanismfabric.compat.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Stand-in for NeoForge's generated config screen; a Mod Menu entry would need its own screen. */
public class ConfigurationScreen extends Screen {

    private final Screen parent;

    public ConfigurationScreen(io.github.joelyeen.mekanismfabric.compat.config.ModContainer container, Screen parent) {
        super(Component.literal("Mekanism"));
        this.parent = parent;
    }
}
