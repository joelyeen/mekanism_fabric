package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.world.entity.Entity;

public abstract class EntityEvent extends Event {

    private final Entity entity;

    protected EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return entity;
    }
}
