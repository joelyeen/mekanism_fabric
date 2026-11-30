package io.github.joelyeen.mekanismfabric.compat.common.util;

import java.util.Set;
import net.minecraft.core.BlockPos;

/** Whether a block may be picked up and moved (by things like cardboard boxes). */
public sealed interface BlockRelocability {

    /** @param positions every position that is part of what the player wants to move. */
    boolean isRelocatable(Set<BlockPos> positions);

    final class No implements BlockRelocability {

        public static final No INSTANCE = new No();

        private No() {
        }

        @Override
        public boolean isRelocatable(Set<BlockPos> positions) {
            return false;
        }
    }

    final class Yes implements BlockRelocability {

        public static final Yes INSTANCE = new Yes();

        private Yes() {
        }

        @Override
        public boolean isRelocatable(Set<BlockPos> positions) {
            return true;
        }
    }

    /** The block is only relocatable if every one of {@code positions} is being moved together. */
    record Multiblock(Set<BlockPos> positions) implements BlockRelocability {

        @Override
        public boolean isRelocatable(Set<BlockPos> requested) {
            return requested.containsAll(positions);
        }
    }
}
