package io.github.joelyeen.mekanismfabric.compat.entity;

import net.minecraft.world.entity.Entity;

/** A piece of a multipart entity. */
public abstract class PartEntity<T extends Entity> extends Entity {

    private final T parent;

    public PartEntity(T parent) {
        super(parent.getType(), parent.level());
        this.parent = parent;
    }

    public T getParent() {
        return parent;
    }
}
