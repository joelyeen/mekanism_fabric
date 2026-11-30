package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.client.ClientEventBridge;
import io.github.joelyeen.mekanismfabric.compat.client.ClientHooks;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Fires SoundEngineLoadEvent (constructor) and PlaySoundEvent (play, replaceable/droppable sound). */
@Mixin(SoundEngine.class)
public abstract class SoundEngineEventsMixin {

    @Unique
    private static boolean mekanism$replaying;

    @Inject(method = "<init>(Lnet/minecraft/client/sounds/SoundManager;Lnet/minecraft/client/Options;Lnet/minecraft/server/packs/resources/ResourceProvider;)V", at = @At("TAIL"))
    private void mekanism$engineCreated(SoundManager manager, Options options, ResourceProvider provider, CallbackInfo ci) {
        ClientEventBridge.soundEngineCreated((SoundEngine) (Object) this);
    }

    @Inject(method = "play(Lnet/minecraft/client/resources/sounds/SoundInstance;)Lnet/minecraft/client/sounds/SoundEngine$PlayResult;", at = @At("HEAD"), cancellable = true)
    private void mekanism$playSound(SoundInstance sound, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (mekanism$replaying || !ClientEventBridge.isReady()) {
            return;
        }
        SoundEngine self = (SoundEngine) (Object) this;
        SoundInstance result = ClientHooks.playSound(self, sound);
        if (result == sound) {
            return;
        }
        if (result == null) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
            return;
        }
        mekanism$replaying = true;
        try {
            cir.setReturnValue(self.play(result));
        } finally {
            mekanism$replaying = false;
        }
    }
}
