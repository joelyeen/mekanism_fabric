package io.github.joelyeen.mekanismfabric.ctm.client;

import com.mojang.math.Quadrant;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.Alt;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.Descriptor;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.Layer;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.Specs;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.VariantSpec;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmClient.View;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelDebugName;
import net.minecraft.client.resources.model.SimpleModelWrapper;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

/**
 * The pre baked quads of one block variant (all tiles of every face texture), built with the vanilla {@link FaceBakery} exactly like the elements of the generated
 * per mask json models, so sprites, uv, transparency (render layer), light emission and cull faces behave the same; only the tile choice happens per block at render time.
 * <p>
 * Tile choice per face, with the connection flags of the face's top, right, bottom, left neighbours and its 4 diagonals (see {@link CtmBlockStateModel}):
 * <ul>
 * <li>full sheet (12x4 tiles, 47 used): one quad, tile = {@code maskTiles[mask]} (the table from {@code tools/convert-ctm.py}, notch aware);</li>
 * <li>compact sheet (2x2 tiles of 8 uv units): each of the 4 corner quarters from the tiles by its two adjacent edges h/v and its diagonal d: none = unconnected base
 * texture quarter, h only = tile (0,1), v only = tile (1,0), h and v and d = tile (0,0), h and v without d = tile (1,1) (the inside corner notch);</li>
 * <li>plain: the texture as is.</li>
 * </ul>
 */
final class CtmBaked {

    private static final ModelDebugName DEBUG_NAME = () -> "mekanism:ctm";
    private static final int[][] COMPACT_TILE = {{0, 0}, {0, 1}, {1, 0}, {0, 0}, {1, 1}};

    final AltBaked[] alts;
    private final int totalWeight;
    final int materialFlags;

    private CtmBaked(AltBaked[] alts, int materialFlags) {
        this.alts = alts;
        int total = 0;
        for (AltBaked alt : alts) {
            total += alt.weight;
        }
        this.totalWeight = total;
        this.materialFlags = materialFlags;
    }

    /// Weighted pick like vanilla's weighted variants.
    AltBaked pick(RandomSource random) {
        if (alts.length == 1) {
            return alts[0];
        }
        int value = random.nextInt(totalWeight);
        for (AltBaked alt : alts) {
            value -= alt.weight;
            if (value < 0) {
                return alt;
            }
        }
        return alts[alts.length - 1];
    }

    static final class AltBaked {

        final int weight;
        final FaceBaked[] faces;

        private AltBaked(int weight, FaceBaked[] faces) {
            this.weight = weight;
            this.faces = faces;
        }
    }

    /// All the quads of one face of one layer.
    abstract static class FaceBaked {

        final Direction direction;
        final View view;

        FaceBaked(Direction direction, View view) {
            this.direction = direction;
            this.view = view;
        }

        /// @return true if {@link #emit} needs the neighbour mask.
        abstract boolean needsMask();

        /// @param mask bit 0..7: top, right, bottom, left, top-left, top-right, bottom-right, bottom-left neighbour of the face connected.
        abstract void emit(QuadEmitter emitter, Predicate<Direction> cullTest, int mask);
    }

    private static final class PlainFace extends FaceBaked {

        private final BlockStateModelPart part;

        private PlainFace(Direction direction, View view, BlockStateModelPart part) {
            super(direction, view);
            this.part = part;
        }

        @Override
        boolean needsMask() {
            return false;
        }

        @Override
        void emit(QuadEmitter emitter, Predicate<Direction> cullTest, int mask) {
            part.emitQuads(emitter, cullTest);
        }
    }

    private static final class FullFace extends FaceBaked {

        private final BlockStateModelPart[] tiles;
        private final int[] maskTiles;

        private FullFace(Direction direction, View view, BlockStateModelPart[] tiles, int[] maskTiles) {
            super(direction, view);
            this.tiles = tiles;
            this.maskTiles = maskTiles;
        }

        @Override
        boolean needsMask() {
            return true;
        }

        @Override
        void emit(QuadEmitter emitter, Predicate<Direction> cullTest, int mask) {
            tiles[maskTiles[mask]].emitQuads(emitter, cullTest);
        }
    }

    private static final class CompactFace extends FaceBaked {

        /// Quad covering the whole face for each of the 5 kinds.
        private final BlockStateModelPart[] whole;
        /// Quad of each corner quarter (top-left, top-right, bottom-left, bottom-right) for each of the 5 kinds.
        private final BlockStateModelPart[][] quarters;

        private CompactFace(Direction direction, View view, BlockStateModelPart[] whole, BlockStateModelPart[][] quarters) {
            super(direction, view);
            this.whole = whole;
            this.quarters = quarters;
        }

        @Override
        boolean needsMask() {
            return true;
        }

        private static int kind(boolean h, boolean v, boolean diagonal) {
            if (h && v) {
                return diagonal ? 3 : 4;
            }
            return h ? 1 : v ? 2 : 0;
        }

        @Override
        void emit(QuadEmitter emitter, Predicate<Direction> cullTest, int mask) {
            boolean top = (mask & 1) != 0, right = (mask & 2) != 0, bottom = (mask & 4) != 0, left = (mask & 8) != 0;
            int tl = kind(left, top, (mask & 16) != 0);
            int tr = kind(right, top, (mask & 32) != 0);
            int br = kind(right, bottom, (mask & 64) != 0);
            int bl = kind(left, bottom, (mask & 128) != 0);
            if (tl == tr && tl == bl && tl == br) {
                whole[tl].emitQuads(emitter, cullTest);
            } else {
                quarters[0][tl].emitQuads(emitter, cullTest);
                quarters[1][tr].emitQuads(emitter, cullTest);
                quarters[2][bl].emitQuads(emitter, cullTest);
                quarters[3][br].emitQuads(emitter, cullTest);
            }
        }
    }

    static CtmBaked bake(ModelBaker baker, Specs specs, VariantSpec variant, String name) {
        List<AltBaked> alts = new ArrayList<>();
        int flags = 0;
        for (Alt alt : variant.alts()) {
            List<FaceBaked> faces = new ArrayList<>();
            for (Layer layer : alt.layers()) {
                for (Map.Entry<Direction, Descriptor> entry : layer.faces().entrySet()) {
                    FaceBaked face = bakeFace(baker, specs, entry.getKey(), entry.getValue(), layer.emission(), layer.offset());
                    faces.add(face);
                    flags |= flagsOf(face);
                }
            }
            alts.add(new AltBaked(Math.max(alt.weight(), 1), faces.toArray(new FaceBaked[0])));
        }
        return new CtmBaked(alts.toArray(new AltBaked[0]), flags);
    }

    private static int flagsOf(FaceBaked face) {
        int flags = 0;
        if (face instanceof PlainFace plain) {
            flags = plain.part.materialFlags();
        } else if (face instanceof FullFace full) {
            for (BlockStateModelPart part : full.tiles) {
                if (part != null) {
                    flags |= part.materialFlags();
                }
            }
        } else if (face instanceof CompactFace compact) {
            for (BlockStateModelPart part : compact.whole) {
                flags |= part.materialFlags();
            }
        }
        return flags;
    }

    private static FaceBaked bakeFace(ModelBaker baker, Specs specs, Direction face, Descriptor descriptor, int emission, float offset) {
        View view = specs.views().get(face);
        switch (descriptor.kind()) {
            case "plain" -> {
                Material.Baked material = material(baker, descriptor.sheet());
                return new PlainFace(face, view, part(baker, face, view, 0, 0, 16, 16, material, 0, 0, 16, 16, emission, offset));
            }
            case "full" -> {
                Material.Baked material = material(baker, descriptor.sheet());
                BlockStateModelPart[] tiles = new BlockStateModelPart[48];
                for (int tile : specs.maskTiles()) {
                    if (tiles[tile] == null) {
                        int col = tile % 12, row = tile / 12;
                        //Tiles are 16 / 12 uv units wide and 4 high (12x4 tiles per sheet)
                        tiles[tile] = part(baker, face, view, 0, 0, 16, 16, material, col * 16F / 12F, row * 4F, (col + 1) * 16F / 12F, (row + 1) * 4F, emission, offset);
                    }
                }
                return new FullFace(face, view, tiles, specs.maskTiles());
            }
            case "compact" -> {
                Material.Baked sheet = material(baker, descriptor.sheet());
                Material.Baked base = material(baker, descriptor.base());
                BlockStateModelPart[] whole = new BlockStateModelPart[5];
                BlockStateModelPart[][] quarters = new BlockStateModelPart[4][5];
                for (int kind = 0; kind < 5; kind++) {
                    Material.Baked material = kind == 0 ? base : sheet;
                    int col = COMPACT_TILE[kind][0], row = COMPACT_TILE[kind][1];
                    //Whole face: the unconnected base texture or one tile of the 2x2 sheet (8 uv units each)
                    whole[kind] = kind == 0 ? part(baker, face, view, 0, 0, 16, 16, material, 0, 0, 16, 16, emission, offset)
                                            : part(baker, face, view, 0, 0, 16, 16, material, 8 * col, 8 * row, 8 * col + 8, 8 * row + 8, emission, offset);
                    for (int quarter = 0; quarter < 4; quarter++) {
                        int qx = quarter & 1, qy = quarter >> 1;
                        quarters[quarter][kind] = kind == 0
                                                  ? part(baker, face, view, 8 * qx, 8 * qy, 8 * qx + 8, 8 * qy + 8, material, 8 * qx, 8 * qy, 8 * qx + 8, 8 * qy + 8, emission, offset)
                                                  : part(baker, face, view, 8 * qx, 8 * qy, 8 * qx + 8, 8 * qy + 8, material, 8 * col + 4 * qx, 8 * row + 4 * qy,
                                                          8 * col + 4 * qx + 4, 8 * row + 4 * qy + 4, emission, offset);
                    }
                }
                return new CompactFace(face, view, whole, quarters);
            }
            default -> throw new IllegalStateException("unknown descriptor kind " + descriptor.kind());
        }
    }

    private static Material.Baked material(ModelBaker baker, String texture) {
        return baker.materials().get(new Material(Identifier.parse(texture)), DEBUG_NAME);
    }

    /**
     * Bakes one flat quad on the given face: the view rectangle (u0, v0)-(u1, v1) (0..16, u right, v down) with the sprite uv rectangle (su0, sv0)-(sv1, sv1) (0..16 of the
     * sprite), moved {@code offset} pixels away from the block like the model elements of the LED overlays.
     */
    private static BlockStateModelPart part(ModelBaker baker, Direction face, View view, float u0, float v0, float u1, float v1, Material.Baked material, float su0,
          float sv0, float su1, float sv1, int emission, float offset) {
        float[] a = view.point(u0, v0);
        float[] b = view.point(u1, v1);
        Vector3f from = new Vector3f();
        Vector3f to = new Vector3f();
        float[] lo = new float[3];
        float[] hi = new float[3];
        float[] normal = {face.getStepX(), face.getStepY(), face.getStepZ()};
        for (int i = 0; i < 3; i++) {
            lo[i] = Math.min(a[i], b[i]) + normal[i] * offset;
            hi[i] = Math.max(a[i], b[i]) + normal[i] * offset;
        }
        from.set(lo[0], lo[1], lo[2]);
        to.set(hi[0], hi[1], hi[2]);
        CuboidFace cuboidFace = new CuboidFace(face, CuboidFace.NO_TINT, "#ctm", new CuboidFace.UVs(su0, sv0, su1, sv1), Quadrant.R0);
        BakedQuad quad = FaceBakery.bakeQuad(baker, from, to, cuboidFace, material, face, BlockModelRotation.IDENTITY, null, null, emission);
        QuadCollection quads = new QuadCollection.Builder().addCulledFace(face, quad).build();
        return new SimpleModelWrapper(quads, true, material);
    }
}
