package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.PlayerEvent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Posts {@link PlayerEvent.PlayerRespawnEvent} and {@link PlayerEvent.PlayerChangedDimensionEvent}.
 * Both are detected from {@code tick} (at most one tick late), which avoids depending on how a particular teleport or respawn path is written.
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerEventsMixin {

    @Unique
    private ResourceKey<Level> mekanism$lastDimension;
    @Unique
    private boolean mekanism$pendingRespawn;

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void mekanism$markRespawn(CallbackInfo ci) {
        mekanism$pendingRespawn = true;
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void mekanism$dimensionEvents(CallbackInfo ci) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        ResourceKey<Level> dimension = self.level().dimension();
        if (mekanism$pendingRespawn) {
            mekanism$pendingRespawn = false;
            mekanism$lastDimension = dimension;
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerRespawnEvent(self, false));
        } else if (mekanism$lastDimension == null) {
            mekanism$lastDimension = dimension;
        } else if (mekanism$lastDimension != dimension) {
            ResourceKey<Level> from = mekanism$lastDimension;
            mekanism$lastDimension = dimension;
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerChangedDimensionEvent(self, from, dimension));
        }
    }
}
