package io.github.joelyeen.mekanismfabric.compat.client.model.obj;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Minimal Wavefront OBJ reader for the MekaSuit style models ({@code models/entity/*.json} with the {@code neoforge:obj} loader, which does not exist on
 * Fabric). Produces named parts (OBJ {@code o}/{@code g} groups) of quads with a texture per face, already transformed the way NeoForge's baking of
 * these models did (rotation of 180 degrees around Z about the block centre), so the upstream per part translations in {@code MekaSuitArmor.ModelPos}
 * apply unchanged.
 */
public final class ObjArmorModels {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/obj");
    private static final Map<Identifier, Model> CACHE = new ConcurrentHashMap<>();
    private static final Map<Identifier, Model> BLOCK_CACHE = new ConcurrentHashMap<>();
    public static final Model EMPTY = new Model(Collections.emptyMap());

    private ObjArmorModels() {
    }

    /**
     * One quad. Positions are in block space after the Z rotation (x' = 1 - x, y' = 1 - y, z' = z), uvs are already v-flipped when the model asks for it.
     * Triangles repeat their last vertex.
     */
    public record Quad(float[] x, float[] y, float[] z, float[] u, float[] v, float nx, float ny, float nz, Identifier texture) {
    }

    public static final class Model {

        private final Map<String, List<Quad>> parts;

        Model(Map<String, List<Quad>> parts) {
            this.parts = parts;
        }

        public Set<String> partNames() {
            return Collections.unmodifiableSet(parts.keySet());
        }

        public List<Quad> quads(Collection<String> names) {
            if (names.isEmpty()) {
                return Collections.emptyList();
            }
            List<Quad> result = new ArrayList<>();
            for (String name : names) {
                List<Quad> quads = parts.get(name);
                if (quads != null) {
                    result.addAll(quads);
                }
            }
            return result;
        }
    }

    /** Clears the cache (call on resource reload). */
    public static void clear() {
        CACHE.clear();
        BLOCK_CACHE.clear();
    }

    /** Clears only the block/item models (see {@link #getBlock}); call when the block models are baked again. */
    public static void clearBlock() {
        BLOCK_CACHE.clear();
    }

    /**
     * Block/item flavour of {@link #get}: the same {@code neoforge:obj} model json format ({@code model}, {@code flip_v}, {@code textures}), but the
     * vertices are kept exactly as written in the OBJ (no armor rotation) and an optional {@code transform.translation} (in blocks, as NeoForge's
     * model transform) is added. Used for the Generators wind generator mast and blades, which are drawn by the block entity renderer.
     *
     * @param modelId model id as for a block model, e.g. {@code mekanismgenerators:block/wind_generator_blades}
     */
    public static Model getBlock(Identifier modelId) {
        return BLOCK_CACHE.computeIfAbsent(modelId, id -> {
            try {
                return load(id, false);
            } catch (Exception e) {
                LOGGER.error("Failed to load OBJ block model {}", id, e);
                return EMPTY;
            }
        });
    }

    /**
     * @param modelId model id as used by upstream, e.g. {@code mekanism:entity/mekasuit} (file {@code models/entity/mekasuit.json}); an id ending in
     *                {@code .obj} is read directly with no texture mapping.
     */
    public static Model get(Identifier modelId) {
        return CACHE.computeIfAbsent(modelId, id -> {
            try {
                return load(id, true);
            } catch (Exception e) {
                LOGGER.error("Failed to load OBJ model {}", id, e);
                return EMPTY;
            }
        });
    }

    /** Only the group names of an {@code .obj} file (path as {@code mekanism:models/entity/mekatool_left.obj}); no textures needed. */
    public static Set<String> objPartNames(Identifier objFile) {
        Set<String> names = new LinkedHashSet<>();
        try {
            for (String raw : readText(objFile).split("\\R")) {
                String line = raw.trim();
                if (line.startsWith("o ") || line.startsWith("g ")) {
                    names.add(line.substring(2).trim());
                }
            }
        } catch (IOException e) {
            LOGGER.warn("Unable to read OBJ {}", objFile, e);
        }
        return names;
    }

    private static Model load(Identifier id, boolean armor) throws IOException {
        Identifier json = Identifier.fromNamespaceAndPath(id.getNamespace(), "models/" + id.getPath() + ".json");
        JsonObject root = JsonParser.parseString(readText(json)).getAsJsonObject();
        Identifier objId = Identifier.parse(root.get("model").getAsString());
        boolean flipV = root.has("flip_v") && root.get("flip_v").getAsBoolean();
        Map<String, String> textures = new HashMap<>();
        if (root.has("textures")) {
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("textures").entrySet()) {
                textures.put(entry.getKey(), entry.getValue().getAsString());
            }
        }
        float[] translation = new float[3];
        if (!armor && root.has("transform") && root.get("transform").isJsonObject() && root.getAsJsonObject("transform").has("translation")) {
            var array = root.getAsJsonObject("transform").getAsJsonArray("translation");
            for (int i = 0; i < 3 && i < array.size(); i++) {
                translation[i] = array.get(i).getAsFloat();
            }
        }
        String obj = readText(objId);
        Map<String, Identifier> materials = new HashMap<>();
        for (String line : obj.split("\\R")) {
            line = line.trim();
            if (line.startsWith("mtllib ")) {
                String dir = objId.getPath().contains("/") ? objId.getPath().substring(0, objId.getPath().lastIndexOf('/') + 1) : "";
                Identifier mtl = Identifier.fromNamespaceAndPath(objId.getNamespace(), dir + line.substring(7).trim());
                try {
                    parseMtl(readText(mtl), textures, materials);
                } catch (IOException e) {
                    LOGGER.warn("Missing material library {} for {}", mtl, id);
                }
            }
        }
        return parseObj(id, obj, flipV, materials, textures, armor, translation);
    }

    private static void parseMtl(String text, Map<String, String> textures, Map<String, Identifier> materials) {
        String current = null;
        for (String raw : text.split("\\R")) {
            String line = raw.trim();
            if (line.startsWith("newmtl ")) {
                current = line.substring(7).trim();
            } else if (current != null && line.startsWith("map_Kd ")) {
                String ref = line.substring(7).trim();
                String texture = ref.startsWith("#") ? textures.get(ref.substring(1)) : ref;
                if (texture != null) {
                    materials.put(current, textureFile(texture));
                }
            }
        }
    }

    /** {@code mekanism:entity/armor/foo} to {@code mekanism:textures/entity/armor/foo.png}. */
    private static Identifier textureFile(String texture) {
        Identifier id = Identifier.parse(texture);
        String path = id.getPath();
        if (!path.startsWith("textures/")) {
            path = "textures/" + path;
        }
        if (!path.endsWith(".png")) {
            path = path + ".png";
        }
        return Identifier.fromNamespaceAndPath(id.getNamespace(), path);
    }

    private static Model parseObj(Identifier id, String text, boolean flipV, Map<String, Identifier> materials, Map<String, String> textures,
          boolean armor, float[] translation) {
        List<float[]> positions = new ArrayList<>();
        List<float[]> uvs = new ArrayList<>();
        List<float[]> normals = new ArrayList<>();
        Map<String, List<Quad>> parts = new LinkedHashMap<>();
        Identifier fallback = materials.isEmpty() ? (textures.isEmpty() ? null : textureFile(textures.values().iterator().next()))
                                                  : materials.values().iterator().next();
        Set<String> warned = new LinkedHashSet<>();
        String group = "default";
        Identifier texture = fallback;
        for (String raw : text.split("\\R")) {
            String line = raw.trim();
            if (line.isEmpty() || line.charAt(0) == '#') {
                continue;
            }
            String[] t = line.split("\\s+");
            switch (t[0]) {
                case "v" -> positions.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                case "vt" -> uvs.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
                case "vn" -> normals.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
                case "o", "g" -> group = t.length > 1 ? line.substring(t[0].length()).trim() : "default";
                case "usemtl" -> {
                    String name = line.substring(6).trim();
                    texture = materials.get(name);
                    if (texture == null) {
                        if (warned.add(name)) {
                            LOGGER.warn("OBJ model {} uses unknown material {}", id, name);
                        }
                        texture = fallback;
                    }
                }
                case "f" -> {
                    if (texture == null || t.length < 4) {
                        break;
                    }
                    int verts = t.length - 1;
                    List<Quad> target = parts.computeIfAbsent(group, _ -> new ArrayList<>());
                    if (verts <= 4) {
                        Quad quad = makeQuad(t, verts == 4 ? new int[]{1, 2, 3, 4} : new int[]{1, 2, 3, 3}, positions, uvs, normals, flipV, texture, armor, translation);
                        if (quad != null) {
                            target.add(quad);
                        }
                    } else {
                        //n-gon: fan of triangles
                        for (int i = 2; i < verts; i++) {
                            Quad quad = makeQuad(t, new int[]{1, i, i + 1, i + 1}, positions, uvs, normals, flipV, texture, armor, translation);
                            if (quad != null) {
                                target.add(quad);
                            }
                        }
                    }
                }
                default -> {
                }
            }
        }
        LOGGER.debug("Loaded OBJ model {} with {} parts", id, parts.size());
        return new Model(parts);
    }

    private static Quad makeQuad(String[] tokens, int[] idx, List<float[]> positions, List<float[]> uvs, List<float[]> normals, boolean flipV, Identifier texture,
          boolean armor, float[] translation) {
        float[] x = new float[4], y = new float[4], z = new float[4], u = new float[4], v = new float[4];
        float nx = 0, ny = 0, nz = 0;
        for (int i = 0; i < 4; i++) {
            String[] ref = tokens[idx[i]].split("/", -1);
            float[] p = positions.get(resolve(ref[0], positions.size()));
            if (armor) {
                x[i] = 1 - p[0];
                y[i] = 1 - p[1];
                z[i] = p[2];
            } else {
                x[i] = p[0] + translation[0];
                y[i] = p[1] + translation[1];
                z[i] = p[2] + translation[2];
            }
            if (ref.length > 1 && !ref[1].isEmpty()) {
                float[] uv = uvs.get(resolve(ref[1], uvs.size()));
                u[i] = uv[0];
                v[i] = flipV ? 1 - uv[1] : uv[1];
            }
            if (ref.length > 2 && !ref[2].isEmpty()) {
                float[] n = normals.get(resolve(ref[2], normals.size()));
                nx += armor ? -n[0] : n[0];
                ny += armor ? -n[1] : n[1];
                nz += n[2];
            }
        }
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-6F) {
            //No normals: derive from the first triangle
            float ax = x[1] - x[0], ay = y[1] - y[0], az = z[1] - z[0];
            float bx = x[2] - x[0], by = y[2] - y[0], bz = z[2] - z[0];
            nx = ay * bz - az * by;
            ny = az * bx - ax * bz;
            nz = ax * by - ay * bx;
            len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        }
        if (len > 1.0E-6F) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            ny = 1;
        }
        return new Quad(x, y, z, u, v, nx, ny, nz, texture);
    }

    private static int resolve(String token, int size) {
        int i = Integer.parseInt(token);
        return i < 0 ? size + i : i - 1;
    }

    private static String readText(Identifier id) throws IOException {
        //Resource manager first (resource packs), then the classpath (also works before the resource manager exists)
        try {
            var resource = Minecraft.getInstance().getResourceManager().getResource(id);
            if (resource.isPresent()) {
                try (BufferedReader reader = resource.get().openAsReader()) {
                    return reader.lines().collect(java.util.stream.Collectors.joining("\n"));
                }
            }
        } catch (Exception ignored) {
            //fall through to the classpath
        }
        String path = "/assets/" + id.getNamespace() + "/" + (id.getPath().startsWith("models/") ? "" : "models/") + id.getPath();
        try (InputStream stream = ObjArmorModels.class.getResourceAsStream(path)) {
            if (stream == null) {
                throw new IOException("Missing resource " + id);
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
