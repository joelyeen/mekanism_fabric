package io.github.joelyeen.mekanismfabric.compat.events;

import net.minecraft.core.BlockPos;
import org.jspecify.annotations.Nullable;

/** Thread local holder for the block a break speed is currently being calculated for. Written by a mixin. */
public final class BreakSpeedContext {

    private static final ThreadLocal<BlockPos> POS = new ThreadLocal<>();

    private BreakSpeedContext() {
    }

    public static @Nullable BlockPos get() {
        return POS.get();
    }

    public static void set(@Nullable BlockPos pos) {
        if (pos == null) {
            POS.remove();
        } else {
            POS.set(pos);
        }
    }
}
