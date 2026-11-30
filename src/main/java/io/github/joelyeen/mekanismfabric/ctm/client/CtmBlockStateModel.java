package io.github.joelyeen.mekanismfabric.ctm.client;

import io.github.joelyeen.mekanismfabric.ctm.CtmConnections;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmBaked.AltBaked;
import io.github.joelyeen.mekanismfabric.ctm.client.CtmBaked.FaceBaked;
import java.util.List;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block state model of the connected texture blocks: picks the texture tile of every face from the world, like the Connected Textures Mod does.
 * <p>
 * For each visible face the 8 neighbours in the plane of the face are looked at (top, right, bottom, left and the four diagonals as seen when looking at the face). A
 * neighbour counts as connected when it is in the same connection group ({@link CtmConnections#sameGroup}, the {@code connect_to} lists) and the block in front of it
 * (the neighbour moved one block out of the face) is not in the group, i.e. its face is not hidden by another block of the structure (CTM's "obscured neighbour" rule:
 * at an inside corner of a structure the faces of the two walls are not connected across the corner, so the seam is drawn). Edge flags give the border lines, diagonal
 * flags the inside corner notches (see {@link CtmBaked}).
 * <p>
 * Everything needed lies in the 3x3x3 blocks around the block (the diagonals of the face plane and the blocks in front of them), which the chunk renderer re-meshes
 * when any of them changes ({@code LevelExtractor.setBlockDirty} marks the sections of the 3x3x3 cube around the changed block), so no extra invalidation is needed.
 * <p>
 * Without a world (items, particles, falling blocks) and for the {@code collectParts} path the wrapped per mask model is used.
 */
final class CtmBlockStateModel implements BlockStateModel {

    private final BlockStateModel delegate;
    private final CtmBaked baked;
    private final int group;

    CtmBlockStateModel(BlockStateModel delegate, CtmBaked baked, int group) {
        this.delegate = delegate;
        this.baked = baked;
        this.group = group;
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        delegate.collectParts(random, output);
    }

    @Override
    public Material.Baked particleMaterial() {
        return delegate.particleMaterial();
    }

    @Override
    public int materialFlags() {
        return delegate.materialFlags() | baked.materialFlags;
    }

    @Override
    public void emitQuads(QuadEmitter emitter, BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random, Predicate<Direction> cullTest) {
        AltBaked alt = baked.pick(random);
        boolean[] same = null;
        for (FaceBaked face : alt.faces) {
            if (cullTest.test(face.direction)) {
                continue;
            }
            int mask = 0;
            if (face.needsMask()) {
                if (same == null) {
                    same = neighbourhood(level, pos);
                }
                mask = mask(same, face);
            }
            face.emit(emitter, cullTest, mask);
        }
    }

    private static int index(int x, int y, int z) {
        return (x + 1) + 3 * (y + 1) + 9 * (z + 1);
    }

    /// Which blocks of the 3x3x3 cube around the block are in the connection group, indexed by {@link #index}.
    private boolean[] neighbourhood(BlockAndTintGetter level, BlockPos pos) {
        boolean[] same = new boolean[27];
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x != 0 || y != 0 || z != 0) {
                        mutable.set(pos.getX() + x, pos.getY() + y, pos.getZ() + z);
                        same[index(x, y, z)] = CtmConnections.sameGroup(group, level.getBlockState(mutable));
                    }
                }
            }
        }
        return same;
    }

    /// @return bit 0..7: top, right, bottom, left, top-left, top-right, bottom-right, bottom-left neighbour of the face connected.
    private static int mask(boolean[] same, FaceBaked face) {
        Direction[] edges = face.view.edges();
        int normalX = face.direction.getStepX(), normalY = face.direction.getStepY(), normalZ = face.direction.getStepZ();
        int mask = 0;
        for (int bit = 0; bit < 8; bit++) {
            //Edge neighbours: top, right, bottom, left; diagonals: top-left, top-right, bottom-right, bottom-left
            Direction first = bit < 4 ? edges[bit] : edges[bit == 4 || bit == 5 ? 0 : 2];
            int x = first.getStepX(), y = first.getStepY(), z = first.getStepZ();
            if (bit >= 4) {
                Direction second = edges[bit == 4 || bit == 7 ? 3 : 1];
                x += second.getStepX();
                y += second.getStepY();
                z += second.getStepZ();
            }
            if (same[index(x, y, z)] && !same[index(x + normalX, y + normalY, z + normalZ)]) {
                mask |= 1 << bit;
            }
        }
        return mask;
    }
}
