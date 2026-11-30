package io.github.joelyeen.mekanismfabric.compat.client.fluid;

import net.minecraft.client.color.block.BlockTintSource;

public final class FluidTintSources {

    private FluidTintSources() {
    }

    /** Vanilla's fluid model takes a plain block tint source. */
    public static BlockTintSource constant(int color) {
        return _ -> color;
    }
}
