package io.github.joelyeen.mekanismfabric.compat.client.recipebook;

import net.minecraft.resources.ResourceKey;

public interface RecipeDisplayResultIdExtractor {

    static RecipeDisplayResultIdExtractor forRegisteredType(Object factory, ResourceKey<?> registry) {
        return new RecipeDisplayResultIdExtractor() {
        };
    }
}
