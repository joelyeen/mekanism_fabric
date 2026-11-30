package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.common.FakePlayer;
import net.minecraft.world.entity.Entity;

/** Injected into {@code Entity}. */
public interface IEntityExtension {

    /** Called when the entity leaves a level. NeoForge calls it from removal; here a mixin must call it (docs/PORTING.md). */
    default void onRemovedFromLevel() {
    }

    default void onAddedToLevel() {
    }

    /** Height of the entity inside the given fluid type, read from vanilla's per fluid trackers. */
    default double getFluidHeight(io.github.joelyeen.mekanismfabric.compat.fluids.FluidType type) {
        return io.github.joelyeen.mekanismfabric.compat.fluids.FluidPhysics.getHeight((Entity) this, type);
    }

    default boolean isFakePlayer() {
        return this instanceof FakePlayer;
    }
}
