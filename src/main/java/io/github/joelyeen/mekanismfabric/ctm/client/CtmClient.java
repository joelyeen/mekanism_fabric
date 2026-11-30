package io.github.joelyeen.mekanismfabric.ctm.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.joelyeen.mekanismfabric.ctm.CtmConnections;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelModifier;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client side of the connected textures (see {@link CtmConnections}): wraps the baked block state models of the connected texture blocks in a
 * {@link CtmBlockStateModel} that picks the texture tile of every face from the 8 neighbours of that face (diagonals included) read from the world.
 * <p>
 * The data comes from {@code assets/<namespace>/ctm_specs.json} written by {@code tools/convert-ctm.py} (read from the mod jar, not from the resource manager; the base
 * mod has one for {@code mekanism}, addon mods such as Mekanism Generators ship their own for their namespace, which is looked up from the namespace of the block id, see
 * {@link CtmConnections#registerAddonGroups}): for each
 * block variant (matched against the block state properties, e.g. {@code active}, {@code facing}, {@code mode}) the weighted alternatives of the original model, each with
 * its layers (full cube faces with a texture descriptor, light emission and offset), the geometry of the face views and the 256 entry neighbour mask to 47 tile table.
 * <p>
 * Registered with {@link ModelLoadingPlugin#register} and applied through {@code modifyBlockModelAfterBake}, which is called for every block state, so states
 * (including the unused {@code ctm_*} property combinations) share the per variant baked quads through {@link ModelBaker#compute}. Any failure leaves the unmodified model.
 */
public final class CtmClient {

    private static final Logger LOGGER = LoggerFactory.getLogger("mekanism/CtmClient");

    private static boolean initialized;
    /// Specs by namespace; a null value = the namespace has no (readable) ctm_specs.json.
    private static final Map<String, @Nullable Specs> SPECS = new HashMap<>();
    private static boolean failureLogged;

    private CtmClient() {
    }

    /// Registers the model loading plugin; call once from the client initializer, before the first resource reload.
    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register(CtmClient::afterBake));
    }

    private static synchronized @Nullable Specs specs(String namespace) {
        if (!SPECS.containsKey(namespace)) {
            Specs loaded = null;
            String path = "/assets/" + namespace + "/ctm_specs.json";
            try (InputStream stream = CtmClient.class.getResourceAsStream(path)) {
                if (stream == null) {
                    LOGGER.error("{} not found, connected textures of {} fall back to the per mask models (no diagonals)", path, namespace);
                } else {
                    loaded = Specs.parse(JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject());
                    LOGGER.info("Loaded connected texture specs of {} for {} blocks", namespace, loaded.blocks.size());
                }
            } catch (IOException | RuntimeException e) {
                LOGGER.error("Failed to read {}, connected textures of {} fall back to the per mask models (no diagonals)", path, namespace, e);
            }
            SPECS.put(namespace, loaded);
        }
        return SPECS.get(namespace);
    }

    private static BlockStateModel afterBake(BlockStateModel model, ModelModifier.AfterBakeBlock.Context context) {
        try {
            BlockState state = context.state();
            Block block = state.getBlock();
            int group = CtmConnections.groupOf(block);
            if (group < 0) {
                return model;
            }
            Identifier id = BuiltInRegistries.BLOCK.getKey(block);
            Specs specs = specs(id.getNamespace());
            List<VariantSpec> variants = specs == null ? null : specs.blocks.get(id.getPath());
            if (variants == null) {
                return model;
            }
            for (int i = 0; i < variants.size(); i++) {
                if (variants.get(i).matches(state)) {
                    CtmBaked baked = context.baker().compute(new BakeKey(id.getNamespace(), id.getPath(), i));
                    return new CtmBlockStateModel(model, baked, group);
                }
            }
            return model;
        } catch (Throwable t) {
            if (!failureLogged) {
                failureLogged = true;
                LOGGER.error("Failed to build the connected texture model of {}, using the per mask model (further failures are not logged)", context.state(), t);
            }
            return model;
        }
    }

    /// Shared per bake: one baked variant for all block states of the variant (the ctm_* property combinations).
    private record BakeKey(String namespace, String block, int variant) implements ModelBaker.SharedOperationKey<CtmBaked> {

        @Override
        public CtmBaked compute(ModelBaker baker) {
            Specs specs = specs(namespace);
            if (specs == null) {
                throw new IllegalStateException("no specs");
            }
            return CtmBaked.bake(baker, specs, specs.blocks.get(block).get(variant), namespace + ":" + block + "#" + variant);
        }
    }

    //Spec data model

    /// A face texture: plain = one texture; full = 12x4 tile sheet (47 tiles); compact = 2x2 tile sheet plus the unconnected base texture.
    record Descriptor(String kind, String sheet, @Nullable String base) {
    }

    record Layer(int emission, float offset, Map<Direction, Descriptor> faces) {
    }

    record Alt(int weight, List<Layer> layers) {
    }

    /// Point of a view (u right, v down, 0..16) in block coordinates 0..16: o + u / 16 * uAxis + v / 16 * vAxis; edges = directions of the top, right, bottom and left neighbours.
    record View(float[] o, float[] u, float[] v, Direction[] edges) {

        float[] point(float viewU, float viewV) {
            float[] out = new float[3];
            for (int i = 0; i < 3; i++) {
                out[i] = o[i] + u[i] * viewU / 16F + v[i] * viewV / 16F;
            }
            return out;
        }
    }

    record VariantSpec(Map<String, String> props, List<Alt> alts) {

        boolean matches(BlockState state) {
            if (props.isEmpty()) {
                return true;
            }
            for (Map.Entry<String, String> entry : props.entrySet()) {
                boolean found = false;
                for (Property<?> property : state.getProperties()) {
                    if (property.getName().equals(entry.getKey())) {
                        found = valueName(state, property).equals(entry.getValue());
                        break;
                    }
                }
                if (!found) {
                    return false;
                }
            }
            return true;
        }

        private static <T extends Comparable<T>> String valueName(BlockState state, Property<T> property) {
            return property.getName(state.getValue(property));
        }
    }

    record Specs(Map<Direction, View> views, int[] maskTiles, Map<String, List<VariantSpec>> blocks) {

        static Specs parse(JsonObject root) {
            Map<Direction, View> views = new EnumMap<>(Direction.class);
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("views").entrySet()) {
                JsonObject view = entry.getValue().getAsJsonObject();
                JsonArray edges = view.getAsJsonArray("edges");
                Direction[] directions = new Direction[4];
                for (int i = 0; i < 4; i++) {
                    directions[i] = direction(edges.get(i).getAsString());
                }
                views.put(direction(entry.getKey()), new View(floats(view.getAsJsonArray("o")), floats(view.getAsJsonArray("u")), floats(view.getAsJsonArray("v")), directions));
            }
            JsonArray tiles = root.getAsJsonArray("mask_tiles");
            int[] maskTiles = new int[tiles.size()];
            for (int i = 0; i < maskTiles.length; i++) {
                maskTiles[i] = tiles.get(i).getAsInt();
            }
            if (maskTiles.length != 256 || views.size() != 6) {
                throw new IllegalStateException("malformed ctm specs");
            }
            Map<String, List<VariantSpec>> blocks = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : root.getAsJsonObject("blocks").entrySet()) {
                List<VariantSpec> variants = new ArrayList<>();
                for (JsonElement variantElement : entry.getValue().getAsJsonArray()) {
                    JsonObject variant = variantElement.getAsJsonObject();
                    Map<String, String> props = new HashMap<>();
                    for (Map.Entry<String, JsonElement> prop : variant.getAsJsonObject("props").entrySet()) {
                        props.put(prop.getKey(), prop.getValue().getAsString());
                    }
                    List<Alt> alts = new ArrayList<>();
                    for (JsonElement altElement : variant.getAsJsonArray("alts")) {
                        JsonObject alt = altElement.getAsJsonObject();
                        List<Layer> layers = new ArrayList<>();
                        for (JsonElement layerElement : alt.getAsJsonArray("layers")) {
                            JsonObject layer = layerElement.getAsJsonObject();
                            Map<Direction, Descriptor> faces = new EnumMap<>(Direction.class);
                            for (Map.Entry<String, JsonElement> face : layer.getAsJsonObject("faces").entrySet()) {
                                JsonObject d = face.getValue().getAsJsonObject();
                                String kind = d.get("k").getAsString();
                                Descriptor descriptor = switch (kind) {
                                    case "plain" -> new Descriptor(kind, d.get("tex").getAsString(), null);
                                    case "full" -> new Descriptor(kind, d.get("sheet").getAsString(), null);
                                    case "compact" -> new Descriptor(kind, d.get("sheet").getAsString(), d.get("base").getAsString());
                                    default -> throw new IllegalStateException("unknown descriptor " + kind);
                                };
                                faces.put(direction(face.getKey()), descriptor);
                            }
                            layers.add(new Layer(layer.get("emission").getAsInt(), layer.get("offset").getAsFloat(), faces));
                        }
                        alts.add(new Alt(alt.get("weight").getAsInt(), layers));
                    }
                    variants.add(new VariantSpec(props, alts));
                }
                blocks.put(entry.getKey(), variants);
            }
            return new Specs(views, maskTiles, blocks);
        }

        private static Direction direction(String name) {
            Direction direction = Direction.byName(name);
            if (direction == null) {
                throw new IllegalStateException("unknown direction " + name);
            }
            return direction;
        }

        private static float[] floats(JsonArray array) {
            float[] out = new float[array.size()];
            for (int i = 0; i < out.length; i++) {
                out[i] = array.get(i).getAsFloat();
            }
            return out;
        }
    }
}
