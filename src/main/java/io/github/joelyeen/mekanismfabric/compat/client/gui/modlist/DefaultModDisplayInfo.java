package io.github.joelyeen.mekanismfabric.compat.client.gui.modlist;

import io.github.joelyeen.mekanismfabric.compat.config.ModContainer;
import net.minecraft.network.chat.Component;

public class DefaultModDisplayInfo implements ModDisplayInfo {

    private final ModContainer container;

    public DefaultModDisplayInfo(ModContainer container) {
        this.container = container;
    }

    @Override
    public Component displayName() {
        return Component.literal(container.getModId());
    }

    @Override
    public ImageResource icon() {
        return null;
    }
}
