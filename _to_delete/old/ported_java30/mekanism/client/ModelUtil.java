package mekanism.client;

import java.util.List;
import java.util.Map;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextMap;
import io.github.joelyeen.mekanismfabric.compat.client.model.NeoForgeModelProperties;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

public class ModelUtil {

    private ModelUtil() {
    }

    public static final Matrix4f IDENTITY = new Matrix4f();
    public static final BlockDisplayContext BLOCK_DISPLAY_NO_CONTEXT = BlockDisplayContext.create();

    public static Vector3fc[] computeExtents(BlockRegistryObject<?, ?> blockRegistryObject) {
        BlockModelRenderState state = new BlockModelRenderState();
        Minecraft.getInstance().getEntityRenderDispatcher().blockModelResolver.update(state, blockRegistryObject.defaultState(), BLOCK_DISPLAY_NO_CONTEXT);
        List<BakedQuad> bakedQuads = state.setupModel(IDENTITY, false).stream().flatMap(part -> part.getQuads(null).stream()).toList();
        return CuboidItemModelWrapper.computeExtents(bakedQuads);
    }

    public static ContextMap partVisibility(ResolvedModel resolvedModel, Map<String, Boolean> visibilityMap) {
        ContextMap.Builder builder = ContextMap.builder();
        builder.set(NeoForgeModelProperties.PART_VISIBILITY, visibilityMap);
        return builder.build();
    }

    public static TextureSlots makeTextureSlots(ResolvedModel resolvedModel, String slot, Identifier texture) {
        return makeTextureSlots(resolvedModel, resolvedModel, slot, texture);
    }

    /// from [ResolvedModel#findTopTextureSlots(ResolvedModel)]
    public static TextureSlots makeTextureSlots(ResolvedModel resolvedModel, ModelDebugName debugName, String slot, Identifier texture) {
        ResolvedModel current = resolvedModel;
        TextureSlots.Resolver resolver;
        for (resolver = new TextureSlots.Resolver(); current != null; current = current.parent()) {
            resolver.addLast(current.wrapped().textureSlots());
        }
        resolver.addLast(new TextureSlots.Data.Builder()
              .addTexture(slot, new Material(texture))
              .build()
        );
        return resolver.resolve(debugName);
    }
}
