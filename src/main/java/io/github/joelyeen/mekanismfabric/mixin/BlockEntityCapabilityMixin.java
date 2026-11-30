package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.capabilities.inject.ICapabilityBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Makes {@link BlockEntity} implement {@link ICapabilityBlockEntity} at runtime. */
@Mixin(BlockEntity.class)
public abstract class BlockEntityCapabilityMixin implements ICapabilityBlockEntity {

    /** NeoForge invalidates capabilities when a block entity is removed or (re)added; without this neighbouring transmitters keep stale handlers. */
    @Inject(method = "setRemoved", at = @At("TAIL"))
    private void mekanismfabric$invalidateOnRemoved(CallbackInfo ci) {
        invalidateCapabilities();
    }

    @Inject(method = "clearRemoved", at = @At("TAIL"))
    private void mekanismfabric$invalidateOnCleared(CallbackInfo ci) {
        invalidateCapabilities();
    }
}
