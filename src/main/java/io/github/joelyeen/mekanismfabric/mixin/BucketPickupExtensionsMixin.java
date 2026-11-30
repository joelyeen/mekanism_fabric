package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IBucketPickupExtension;
import net.minecraft.world.level.block.BucketPickup;
import org.spongepowered.asm.mixin.Mixin;

/** Makes BucketPickup really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(BucketPickup.class)
public interface BucketPickupExtensionsMixin extends IBucketPickupExtension {
}
