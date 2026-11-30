package io.github.joelyeen.mekanismfabric.compat.client.gui.modlist;

import net.minecraft.network.chat.Component;

/** Extra mod list information. Mod Menu reads fabric.mod.json instead, so this is not used. */
public interface ModDisplayInfo {

    Component displayName();

    ImageResource icon();
}
