package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.function.BooleanSupplier;

/** Injected into {@code TooltipFlag}. The client sets {@link #SHIFT_DOWN} at startup; on a server it is always false. */
public interface ITooltipFlagExtension {

    BooleanSupplier[] SHIFT_DOWN = {() -> false};

    default boolean hasShiftDown() {
        return SHIFT_DOWN[0].getAsBoolean();
    }
}
