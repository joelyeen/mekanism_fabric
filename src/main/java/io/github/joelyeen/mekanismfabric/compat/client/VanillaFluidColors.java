package io.github.joelyeen.mekanismfabric.compat.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

/**
 * Colour of vanilla fluids for Mekanism's GUI/TER fluid rendering. Vanilla water's {@link BlockTintSource} only knows the biome colour
 * through {@code colorInWorld}; its plain {@code color(state)} returns white, which made every water gauge/tank white.
 */
public final class VanillaFluidColors {

    /** Vanilla's default water colour (plains biome). */
    public static final int DEFAULT_WATER = 0xFF3F76E4;

    private VanillaFluidColors() {
    }

    public static int color(Fluid fluid, BlockTintSource tintSource) {
        BlockState state = fluid.defaultFluidState().createLegacyBlock();
        int color = tintSource.color(state);
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && minecraft.player != null) {
            try {
                //Biome aware colour at the player's position
                color = tintSource.colorInWorld(state, minecraft.level, minecraft.player.blockPosition());
            } catch (RuntimeException e) {
                //fall through to the static colour
            }
        }
        if ((color & 0xFFFFFF) == 0xFFFFFF && fluid.defaultFluidState().is(FluidTags.WATER)) {
            //Tint sources that cannot resolve a colour out of world return white: use water's default instead
            return DEFAULT_WATER;
        }
        return 0xFF000000 | color;
    }
}
