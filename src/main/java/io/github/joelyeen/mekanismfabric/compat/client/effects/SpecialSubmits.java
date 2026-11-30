package io.github.joelyeen.mekanismfabric.compat.client.effects;

import io.github.joelyeen.mekanismfabric.compat.client.submit.RenderPhaseKey;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhase;
import net.fabricmc.fabric.api.client.rendering.v1.SubmitRenderPhases;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.feature.submit.SubmitNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Backs {@code ISubmitNodeCollectorExtension.submitSpecial}.
 * <p>
 * Verified against the 26.3 API dump: {@code SubmitNodeCollection} owns one public final {@code FeatureRenderPhase} per phase
 * ({@code solid}, {@code outline}, {@code shapeOutlines}, {@code afterTerrain}, {@code translucentBlocksAndItems},
 * {@code translucentCustomGeometry}, ...) and the {@code SubmitNodeStorage} wrappers delegate to {@code order(0)}. Fabric Rendering API
 * ({@code fabric-rendering-v1}) already exposes exactly that as {@code OrderedSubmitNodeCollector#submitCustom(SubmitRenderPhase, node)}
 * with {@link SubmitRenderPhases}, so this class only maps our {@link RenderPhaseKey} ids onto those constants.
 * The node's own {@code featureType()} is what selects the {@code FeatureRenderer} (registered in {@link ClientEffects#init()}).
 */
public final class SpecialSubmits {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/special-submits");
    private static final Set<String> WARNED = new HashSet<>();

    private SpecialSubmits() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void submit(Object collector, RenderPhaseKey<?> phase, Object submit) {
        if (!(submit instanceof SubmitNode node)) {
            warnOnce("not-a-node", "submitSpecial got a non SubmitNode: " + (submit == null ? "null" : submit.getClass().getName()));
            return;
        }
        if (!(collector instanceof OrderedSubmitNodeCollector ordered)) {
            warnOnce("not-a-collector", "submitSpecial called on a non OrderedSubmitNodeCollector: " + (collector == null ? "null" : collector.getClass().getName()));
            return;
        }
        SubmitRenderPhase<?> renderPhase = phaseFor(phase);
        if (renderPhase == null) {
            warnOnce("phase-" + phase, "Unknown render phase " + phase + ", falling back to SOLID");
            renderPhase = SubmitRenderPhases.SOLID;
        }
        try {
            //Raw call: TRANSLUCENT_BLOCKS_AND_ITEMS wants a TranslucentSubmit, every other phase takes any SubmitNode. A wrong node type
            //surfaces as a ClassCastException from the phase's bridge method, which is logged below instead of crashing the frame.
            ordered.submitCustom((SubmitRenderPhase) renderPhase, node);
        } catch (RuntimeException e) {
            warnOnce("fail-" + phase + node.getClass().getName(), "Custom submit " + node.getClass().getName() + " in phase " + phase + " failed: " + e);
        }
    }

    private static SubmitRenderPhase<?> phaseFor(RenderPhaseKey<?> key) {
        if (key == null) {
            return null;
        }
        return switch (key.id().getPath()) {
            case "solid" -> SubmitRenderPhases.SOLID;
            case "outline" -> SubmitRenderPhases.OUTLINE;
            case "shape_outlines" -> SubmitRenderPhases.SHAPE_OUTLINES;
            case "after_terrain" -> SubmitRenderPhases.AFTER_TERRAIN;
            case "translucent_blocks_and_items" -> SubmitRenderPhases.TRANSLUCENT_BLOCKS_AND_ITEMS;
            case "translucent_custom_geometry" -> SubmitRenderPhases.TRANSLUCENT_CUSTOM_GEOMETRY;
            default -> null;
        };
    }

    private static void warnOnce(String key, String message) {
        if (WARNED.add(key)) {
            LOGGER.warn(message);
        }
    }
}
