package io.github.joelyeen.mekanismfabric.compat.util;

import net.minecraft.core.HolderSet;

public final class HolderSetHelper {

    private HolderSetHelper() {
    }

    /** NeoForge's {@code HolderSet#isImmediatelyResolvable}: direct sets and tags that are already bound. */
    public static boolean isImmediatelyResolvable(HolderSet<?> set) {
        if (set instanceof HolderSet.Named<?> named) {
            try {
                named.size();
                return true;
            } catch (IllegalStateException e) {
                return false;
            }
        }
        return true;
    }
}
