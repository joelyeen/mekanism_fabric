package io.github.joelyeen.mekanismfabric.compat.client.model.standalone;

import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.resources.Identifier;

/** A standalone model that is just a single model file run through a conversion function. */
public class SimpleUnbakedStandaloneModel<T> implements UnbakedStandaloneModel<T> {

    @FunctionalInterface
    public interface ModelConverter<T> {

        T convert(ResolvedModel model, ModelBaker baker, ModelDebugName name);
    }

    private final Identifier id;
    private final ModelConverter<T> converter;

    public SimpleUnbakedStandaloneModel(Identifier id, ModelConverter<T> converter) {
        this.id = id;
        this.converter = converter;
    }

    public static SimpleUnbakedStandaloneModel<BlockStateModelPart> simpleModelWrapper(Identifier id) {
        return new SimpleUnbakedStandaloneModel<>(id, (model, baker, _) -> {
            QuadCollection quads = model.bakeTopGeometry(model.getTopTextureSlots(), baker, BlockModelRotation.IDENTITY);
            TextureSlots slots = model.getTopTextureSlots();
            Material.Baked particle = model.resolveParticleMaterial(slots, baker);
            return new SimpleModelWrapper(quads, model.getTopAmbientOcclusion(), particle);
        });
    }

    @Override
    public T bake(ModelBaker baker, ModelDebugName name) {
        return converter.convert(baker.getModel(id), baker, name);
    }

    @Override
    public void resolveDependencies(Resolver resolver) {
        resolver.markDependency(id);
    }
}
