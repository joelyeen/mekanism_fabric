package io.github.joelyeen.mekanismfabric.compat.client.model.obj;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import io.github.joelyeen.mekanismfabric.compat.client.model.obj.ObjArmorModels.Quad;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.CommonColors;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws a model read by {@link ObjArmorModels} as custom geometry (one submit per texture). Replaces NeoForge's baked OBJ block models, for which
 * there is no loader on Fabric, in block entity renderers and special item renderers (Generators wind generator).
 */
public final class ObjModelSubmitter {

    private ObjModelSubmitter() {
    }

    /** Cutout render of every quad of the model (all groups), double sided, at the pose stack's current transform. */
    public static void submit(SubmitNodeCollector collector, PoseStack poseStack, ObjArmorModels.Model model, int lightCoords, int overlayCoords) {
        submit(collector, poseStack, model, model.partNames(), lightCoords, overlayCoords, false);
    }

    /** As {@link #submit(SubmitNodeCollector, PoseStack, ObjArmorModels.Model, int, int)} but only the given groups and with an optional enchantment glint pass. */
    public static void submit(SubmitNodeCollector collector, PoseStack poseStack, ObjArmorModels.Model model, Set<String> groups, int lightCoords,
          int overlayCoords, boolean foil) {
        Map<Identifier, List<Quad>> byTexture = new java.util.LinkedHashMap<>();
        for (Quad quad : model.quads(groups)) {
            byTexture.computeIfAbsent(quad.texture(), _ -> new ArrayList<>()).add(quad);
        }
        for (Map.Entry<Identifier, List<Quad>> entry : byTexture.entrySet()) {
            submitQuads(collector, poseStack, RenderTypes.entityCutout(entry.getKey()), entry.getValue(), lightCoords, overlayCoords);
            if (foil) {
                //Same render type the MekaSuit armor uses for its glint pass
                submitQuads(collector.order(1), poseStack, RenderTypes.armorCutoutNoCullGlint(entry.getKey()), entry.getValue(), lightCoords, OverlayTexture.NO_OVERLAY);
            }
        }
    }

    private static void submitQuads(OrderedSubmitNodeCollector collector, PoseStack poseStack, RenderType renderType, List<Quad> quads, int light, int overlay) {
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            Vector3f normal = new Vector3f();
            for (Quad q : quads) {
                pose.transformNormal(new Vector3f(q.nx(), q.ny(), q.nz()), normal);
                for (int i = 0; i < 4; i++) {
                    buffer.addVertex(matrix, q.x()[i], q.y()[i], q.z()[i])
                          .setColor(CommonColors.WHITE)
                          .setUv(q.u()[i], q.v()[i])
                          .setOverlay(overlay)
                          .setLight(light)
                          .setNormal(normal.x(), normal.y(), normal.z());
                }
            }
        });
    }
}
