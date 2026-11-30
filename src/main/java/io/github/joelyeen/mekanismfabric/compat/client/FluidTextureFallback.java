package io.github.joelyeen.mekanismfabric.compat.client;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.Fluid;
import org.jspecify.annotations.Nullable;

/**
 * Textures and colour of fluids registered through the compat {@code RegisterFluidModelsEvent}. Vanilla's fluid model set is not
 * extended yet, so renderers look modded fluids up here instead.
 */
public final class FluidTextureFallback {

    public record Entry(Identifier still, Identifier flowing, int color) {
    }

    private static final Map<Fluid, Entry> ENTRIES = new IdentityHashMap<>();

    private FluidTextureFallback() {
    }

    public static void register(Fluid fluid, Entry entry) {
        ENTRIES.put(fluid, entry);
    }

    public static @Nullable Entry get(Fluid fluid) {
        return ENTRIES.get(fluid);
    }
}
