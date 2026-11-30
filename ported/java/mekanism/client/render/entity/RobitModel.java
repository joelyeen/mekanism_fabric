package mekanism.client.render.entity;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mekanism.common.Mekanism;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Robit body drawn from the json element models ({@code models/robit/robit.json}, or a skin's custom model) with the exact per-face uvs, face rotations,
 * element rotations and emissive (full-bright) elements, submitted as custom geometry (vanilla cube uv layouts cannot express per-face uvs).
 */
public class RobitModel {

    private static final Map<Identifier, List<Quad>> CACHE = new HashMap<>();
    //Vertex corner order per face (indices into x0/x1, y0/y1, z0/z1 as 0/1 bits: x,y,z), same order as vanilla's block faces
    private static final int[][] CORNERS_DOWN = {{0, 0, 1}, {0, 0, 0}, {1, 0, 0}, {1, 0, 1}};
    private static final int[][] CORNERS_UP = {{0, 1, 0}, {0, 1, 1}, {1, 1, 1}, {1, 1, 0}};
    private static final int[][] CORNERS_NORTH = {{1, 1, 0}, {1, 0, 0}, {0, 0, 0}, {0, 1, 0}};
    private static final int[][] CORNERS_SOUTH = {{0, 1, 1}, {0, 0, 1}, {1, 0, 1}, {1, 1, 1}};
    private static final int[][] CORNERS_WEST = {{0, 1, 0}, {0, 0, 0}, {0, 0, 1}, {0, 1, 1}};
    private static final int[][] CORNERS_EAST = {{1, 1, 1}, {1, 0, 1}, {1, 0, 0}, {1, 1, 0}};

    private RobitModel() {
    }

    private record Quad(float[] x, float[] y, float[] z, float[] u, float[] v, float nx, float ny, float nz, boolean emissive) {
    }

    private static int[][] corners(Direction d) {
        return switch (d) {
            case DOWN -> CORNERS_DOWN;
            case UP -> CORNERS_UP;
            case NORTH -> CORNERS_NORTH;
            case SOUTH -> CORNERS_SOUTH;
            case WEST -> CORNERS_WEST;
            case EAST -> CORNERS_EAST;
        };
    }

    /** Vanilla's default face uv (in 0-16) when a face has none. */
    private static float[] defaultUv(Direction d, float x0, float y0, float z0, float x1, float y1, float z1) {
        return switch (d) {
            case DOWN -> new float[]{x0, 16 - z1, x1, 16 - z0};
            case UP -> new float[]{x0, z0, x1, z1};
            case NORTH -> new float[]{16 - x1, 16 - y1, 16 - x0, 16 - y0};
            case SOUTH -> new float[]{x0, 16 - y1, x1, 16 - y0};
            case WEST -> new float[]{z0, 16 - y1, z1, 16 - y0};
            case EAST -> new float[]{16 - z1, 16 - y1, 16 - z0, 16 - y0};
        };
    }

    private static List<Quad> load(Identifier model) {
        return CACHE.computeIfAbsent(model, RobitModel::parse);
    }

    private static List<Quad> parse(Identifier model) {
        List<Quad> quads = new ArrayList<>();
        String path = "/assets/" + model.getNamespace() + "/models/" + model.getPath() + ".json";
        try (InputStream stream = RobitModel.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IllegalStateException("Missing model " + path);
            }
            try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
                JsonArray elements = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("elements");
                for (JsonElement element : elements) {
                    parseElement(element.getAsJsonObject(), quads);
                }
            }
        } catch (Exception ex) {
            Mekanism.logger.warn("Failed to load robit model {}", model, ex);
        }
        return quads;
    }

    private static void parseElement(JsonObject e, List<Quad> quads) {
        JsonArray from = e.getAsJsonArray("from");
        JsonArray to = e.getAsJsonArray("to");
        float[] min = {from.get(0).getAsFloat(), from.get(1).getAsFloat(), from.get(2).getAsFloat()};
        float[] max = {to.get(0).getAsFloat(), to.get(1).getAsFloat(), to.get(2).getAsFloat()};
        boolean emissive = e.has("light_emission") && e.get("light_emission").getAsInt() > 0;
        //Element rotation: {"origin": [x,y,z], "x"|"y"|"z": angle} (the repo's models use this form)
        int rotAxis = -1;
        float angle = 0;
        float[] origin = {8, 8, 8};
        if (e.has("rotation")) {
            JsonObject rot = e.getAsJsonObject("rotation");
            if (rot.has("origin")) {
                JsonArray o = rot.getAsJsonArray("origin");
                origin = new float[]{o.get(0).getAsFloat(), o.get(1).getAsFloat(), o.get(2).getAsFloat()};
            }
            String[] axes = {"x", "y", "z"};
            for (int i = 0; i < 3; i++) {
                if (rot.has(axes[i])) {
                    rotAxis = i;
                    angle = rot.get(axes[i]).getAsFloat();
                } else if (rot.has("axis") && rot.get("axis").getAsString().equals(axes[i]) && rot.has("angle")) {
                    rotAxis = i;
                    angle = rot.get("angle").getAsFloat();
                }
            }
        }
        double rad = Math.toRadians(angle);
        float cos = (float) Math.cos(rad), sin = (float) Math.sin(rad);
        JsonObject faces = e.getAsJsonObject("faces");
        for (Direction dir : Direction.values()) {
            String name = dir.name().toLowerCase(java.util.Locale.ROOT);
            if (!faces.has(name)) {
                continue;
            }
            JsonObject face = faces.getAsJsonObject(name);
            float[] uv = face.has("uv") ? toFloats(face.getAsJsonArray("uv")) :
                         defaultUv(dir, min[0], min[1], min[2], max[0], max[1], max[2]);
            int rotation = face.has("rotation") ? face.get("rotation").getAsInt() : 0;
            int[][] corners = corners(dir);
            float[] xs = new float[4], ys = new float[4], zs = new float[4], us = new float[4], vs = new float[4];
            for (int i = 0; i < 4; i++) {
                float[] p = {corners[i][0] == 0 ? min[0] : max[0], corners[i][1] == 0 ? min[1] : max[1], corners[i][2] == 0 ? min[2] : max[2]};
                if (rotAxis >= 0) {
                    p = rotate(p, origin, rotAxis, cos, sin);
                }
                xs[i] = p[0];
                ys[i] = p[1];
                zs[i] = p[2];
                //Vanilla BlockFaceUV: shifted corner index decides which uv corner is used
                int shifted = (i + 4 - rotation / 90) % 4;
                us[i] = (shifted == 0 || shifted == 1 ? uv[0] : uv[2]) / 16F;
                vs[i] = (shifted == 0 || shifted == 3 ? uv[1] : uv[3]) / 16F;
            }
            float[] n = {dir.getStepX(), dir.getStepY(), dir.getStepZ()};
            if (rotAxis >= 0) {
                n = rotate(n, new float[]{0, 0, 0}, rotAxis, cos, sin);
            }
            quads.add(new Quad(xs, ys, zs, us, vs, n[0], n[1], n[2], emissive));
        }
    }

    private static float[] toFloats(JsonArray array) {
        float[] f = new float[array.size()];
        for (int i = 0; i < f.length; i++) {
            f[i] = array.get(i).getAsFloat();
        }
        return f;
    }

    private static float[] rotate(float[] p, float[] o, int axis, float cos, float sin) {
        float a = p[0] - o[0], b = p[1] - o[1], c = p[2] - o[2];
        float ra, rb, rc;
        switch (axis) {
            case 0 -> {//x: rotate y,z
                ra = a;
                rb = b * cos - c * sin;
                rc = b * sin + c * cos;
            }
            case 1 -> {//y: rotate z,x
                ra = a * cos + c * sin;
                rb = b;
                rc = -a * sin + c * cos;
            }
            default -> {//z: rotate x,y
                ra = a * cos - b * sin;
                rb = a * sin + b * cos;
                rc = c;
            }
        }
        return new float[]{ra + o[0], rb + o[1], rc + o[2]};
    }

    /**
     * Submit the robit body. The pose stack is expected to be in the living entity renderer's model space (y down, feet at 24 pixels).
     */
    public static void submit(Identifier model, Identifier texture, PoseStack poseStack, SubmitNodeCollector nodeCollector, int light, int overlay) {
        List<Quad> quads = load(model);
        if (quads.isEmpty()) {
            return;
        }
        nodeCollector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(texture), (pose, buffer) -> {
            Matrix4f matrix = pose.pose();
            Vector3f normal = new Vector3f();
            for (Quad q : quads) {
                //block space (x east, y up, z south, 16 units) to entity space (y down, feet at 24): x' = x - 8, y' = 24 - y, z' = 8 - z (rotated 180 degrees so the robit faces forward)
                pose.transformNormal(new Vector3f(q.nx, -q.ny, -q.nz), normal);
                int quadLight = q.emissive ? LightCoordsUtil.FULL_BRIGHT : light;
                for (int i = 0; i < 4; i++) {
                    buffer.addVertex(matrix, (q.x[i] - 8) / 16F, (24 - q.y[i]) / 16F, (8 - q.z[i]) / 16F)
                          .setColor(-1)
                          .setUv(q.u[i], q.v[i])
                          .setOverlay(overlay)
                          .setLight(quadLight)
                          .setNormal(normal.x(), normal.y(), normal.z());
                }
            }
        });
    }
}
