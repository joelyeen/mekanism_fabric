package io.github.joelyeen.mekanismfabric.compat.client.submit;

import net.minecraft.client.renderer.feature.submit.SubmitNode;
import net.minecraft.resources.Identifier;

/** Phases of the level renderer where custom geometry may be submitted. Mapped to Fabric SubmitRenderPhases by SpecialSubmits. */
public final class RenderPhaseKeys {

    public static final RenderPhaseKey<SubmitNode> AFTER_TERRAIN = key("after_terrain");
    public static final RenderPhaseKey<SubmitNode> OUTLINE = key("outline");
    public static final RenderPhaseKey<SubmitNode> SHAPE_OUTLINES = key("shape_outlines");
    public static final RenderPhaseKey<SubmitNode> SOLID = key("solid");
    public static final RenderPhaseKey<SubmitNode> TRANSLUCENT_BLOCKS_AND_ITEMS = key("translucent_blocks_and_items");
    public static final RenderPhaseKey<SubmitNode> TRANSLUCENT_CUSTOM_GEOMETRY = key("translucent_custom_geometry");

    private RenderPhaseKeys() {
    }

    private static RenderPhaseKey<SubmitNode> key(String path) {
        return new RenderPhaseKey<>(Identifier.withDefaultNamespace(path));
    }
}
