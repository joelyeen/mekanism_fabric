package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.entity.Entity;

/** Fired around an entity tick. Nothing posts it yet (docs/PORTING.md). */
public abstract class EntityTickEvent extends Event {

    private final Entity entity;

    protected EntityTickEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }

    public static class Pre extends EntityTickEvent {

        public Pre(Entity entity) {
            super(entity);
        }
    }

    public static class Post extends EntityTickEvent {

        public Post(Entity entity) {
            super(entity);
        }
    }
}
