package io.github.joelyeen.mekanismfabric.compat.events;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

public abstract class ChunkEvent<T extends ChunkAccess> extends LevelEvent {

    private final T chunk;

    protected ChunkEvent(LevelAccessor level, T chunk) {
        super(level);
        this.chunk = chunk;
    }

    public T getChunk() {
        return chunk;
    }

    public static class Load extends ChunkEvent<LevelChunk> {

        private final boolean newChunk;

        public Load(LevelAccessor level, LevelChunk chunk, boolean newChunk) {
            super(level, chunk);
            this.newChunk = newChunk;
        }

        public boolean isNewChunk() {
            return newChunk;
        }
    }

    public static class Unload extends ChunkEvent<LevelChunk> {

        public Unload(LevelAccessor level, LevelChunk chunk) {
            super(level, chunk);
        }
    }
}
