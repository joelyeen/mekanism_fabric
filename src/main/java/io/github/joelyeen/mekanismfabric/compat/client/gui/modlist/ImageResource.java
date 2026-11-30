package io.github.joelyeen.mekanismfabric.compat.client.gui.modlist;

import net.minecraft.resources.Identifier;

public record ImageResource(Identifier location) {

    public static ImageResource packAsset(Identifier location) {
        return new ImageResource(location);
    }
}
