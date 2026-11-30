package io.github.joelyeen.mekanismfabric.compat.util;

import net.minecraft.network.chat.Component;

/** An enum that knows its display name. */
public interface TranslatableEnum {

    Component getTranslatedName();
}
