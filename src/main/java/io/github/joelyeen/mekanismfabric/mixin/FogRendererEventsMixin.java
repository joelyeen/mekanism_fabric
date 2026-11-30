package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.client.event.ViewportEvent;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.world.level.material.FogType;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fires {@link ViewportEvent.ComputeFogColor} (after vanilla filled the fog color) and {@link ViewportEvent.RenderFog}
 * (environmental fog start/end of the finished FogData; used by the vision enhancement unit).
 */
@Mixin(FogRenderer.class)
public abstract class FogRendererEventsMixin {

    @Shadow
    protected abstract FogType getFogType(Camera camera);

    @Inject(method = "computeFogColor(Lnet/minecraft/client/Camera;FLnet/minecraft/client/multiplayer/ClientLevel;IFLorg/joml/Vector4f;)V", at = @At("TAIL"))
    private void mekanism$fogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fogColor, CallbackInfo ci) {
        ViewportEvent.ComputeFogColor event = new ViewportEvent.ComputeFogColor(camera, fogColor.x(), fogColor.y(), fogColor.z());
        NeoForge.EVENT_BUS.post(event);
        fogColor.set(event.getRed(), event.getGreen(), event.getBlue(), fogColor.w());
    }

    @Inject(method = "setupFog(Lnet/minecraft/client/Camera;ILnet/minecraft/client/DeltaTracker;FLnet/minecraft/client/multiplayer/ClientLevel;)Lnet/minecraft/client/renderer/fog/FogData;", at = @At("RETURN"))
    private void mekanism$fog(Camera camera, int renderDistance, DeltaTracker deltaTracker, float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir) {
        FogData data = cir.getReturnValue();
        if (data == null) {
            return;
        }
        ViewportEvent.RenderFog event = new ViewportEvent.RenderFog(camera, getFogType(camera), data.environmentalStart, data.environmentalEnd);
        NeoForge.EVENT_BUS.post(event);
        data.environmentalStart = event.getNearPlaneDistance();
        data.environmentalEnd = event.getFarPlaneDistance();
    }
}
