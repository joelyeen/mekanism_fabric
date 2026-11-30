package io.github.joelyeen.mekanismfabric.compat.util;

import net.minecraft.resources.Identifier;

public final class IdentifierUtil {

    private IdentifierUtil() {
    }

    /** NeoForge's {@code Identifier#compareNamespaced}: namespace first, then path. */
    public static int compareNamespaced(Identifier first, Identifier second) {
        int result = first.getNamespace().compareTo(second.getNamespace());
        return result != 0 ? result : first.getPath().compareTo(second.getPath());
    }
}
