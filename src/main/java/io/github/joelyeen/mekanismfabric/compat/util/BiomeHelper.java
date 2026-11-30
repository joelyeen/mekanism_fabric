package io.github.joelyeen.mekanismfabric.compat.util;

import io.github.joelyeen.mekanismfabric.compat.Diag;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.minecraft.world.level.biome.Biome;
import org.jspecify.annotations.Nullable;

public final class BiomeHelper {

    @Nullable
    private static final Field CLIMATE_SETTINGS;
    @Nullable
    private static final Method DOWNFALL;

    static {
        Field field = null;
        Method method = null;
        try {
            //Biome#climateSettings is private and Biome$ClimateSettings is a package private record in 26.x, so read it reflectively
            // (the runtime uses the unobfuscated names)
            field = Biome.class.getDeclaredField("climateSettings");
            field.setAccessible(true);
            method = field.getType().getDeclaredMethod("downfall");
            method.setAccessible(true);
        } catch (ReflectiveOperationException | RuntimeException e) {
            field = null;
            method = null;
            Diag.event("biome-downfall", "Unable to access Biome#climateSettings.downfall, falling back to an approximation: {}", e.toString());
        }
        CLIMATE_SETTINGS = field;
        DOWNFALL = method;
    }

    private BiomeHelper() {
    }

    /**
     * Stand-in for {@code Biome#getModifiedClimateSettings().downfall()}. Vanilla does not expose the downfall value of a biome any more
     * (private field in a package private record), so it is read reflectively. If that fails this only distinguishes biomes that can have
     * precipitation from those that cannot.
     */
    public static float downfall(Biome biome) {
        if (CLIMATE_SETTINGS != null && DOWNFALL != null) {
            try {
                Object settings = CLIMATE_SETTINGS.get(biome);
                if (settings != null) {
                    return ((Number) DOWNFALL.invoke(settings)).floatValue();
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                Diag.event("biome-downfall", "Reflective downfall lookup failed: {}", e.toString());
            }
        }
        return biome.hasPrecipitation() ? 0.5F : 0.0F;
    }
}
