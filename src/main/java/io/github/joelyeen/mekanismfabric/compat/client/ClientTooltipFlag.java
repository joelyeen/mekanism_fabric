package io.github.joelyeen.mekanismfabric.compat.client;

import net.minecraft.world.item.TooltipFlag;

/** Client-only helpers around tooltip flags. */
public final class ClientTooltipFlag {

    private ClientTooltipFlag() {
    }

    public static TooltipFlag of(TooltipFlag.Default base) {
        return base;
    }
}
