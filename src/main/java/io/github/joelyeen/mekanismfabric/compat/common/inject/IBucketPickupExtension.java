package io.github.joelyeen.mekanismfabric.compat.common.inject;

import java.util.Optional;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;

/** Injected into {@code BucketPickup}. */
public interface IBucketPickupExtension {

    default Optional<SoundEvent> getPickupSound(BlockState state) {
        return ((BucketPickup) this).getPickupSound();
    }
}
