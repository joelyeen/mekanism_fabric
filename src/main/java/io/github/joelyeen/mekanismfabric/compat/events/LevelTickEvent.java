package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.level.Level;

public abstract class LevelTickEvent extends Event {

    private final Level level;

    protected LevelTickEvent(Level level) {
        this.level = level;
    }

    /** {@return whether there is time left in this tick; always true here} */
    public boolean hasTime() {
        return true;
    }

    public Level getLevel() {
        return level;
    }

    public static class Pre extends LevelTickEvent {

        public Pre(Level level) {
            super(level);
        }
    }

    public static class Post extends LevelTickEvent {

        public Post(Level level) {
            super(level);
        }
    }
}
