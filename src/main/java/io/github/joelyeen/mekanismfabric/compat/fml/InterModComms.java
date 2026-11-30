package io.github.joelyeen.mekanismfabric.compat.fml;

import java.util.function.Supplier;

/** Mod-to-mod messages. There is no receiver on Fabric, so messages are dropped. */
public final class InterModComms {

    private InterModComms() {
    }

    public static boolean sendTo(String modId, String method, Supplier<?> thing) {
        return false;
    }
}
