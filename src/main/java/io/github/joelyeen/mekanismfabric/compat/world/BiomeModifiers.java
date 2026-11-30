package io.github.joelyeen.mekanismfabric.compat.world;

import net.minecraft.core.HolderSet;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public final class BiomeModifiers {

    private BiomeModifiers() {
    }

    /** Adds features to every biome in {@code biomes}. Applied through Fabric's {@code BiomeModifications} once that is wired up. */
    public record AddFeaturesBiomeModifier(HolderSet<Biome> biomes, HolderSet<PlacedFeature> features, GenerationStep.Decoration step) implements BiomeModifier {
    }
}
