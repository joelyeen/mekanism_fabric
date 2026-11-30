package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import io.github.joelyeen.mekanismfabric.compat.events.LevelEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fires {@link LevelEvent.Load}/{@link LevelEvent.Unload} for the client level (Mekanism binds PlayerState to it). */
@Mixin(Minecraft.class)
public abstract class ClientLevelEventsMixin {

    @Inject(method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("HEAD"))
    private void mekanism$levelReplaced(ClientLevel newLevel, CallbackInfo ci) {
        ClientLevel old = ((Minecraft) (Object) this).level;
        if (old != null && old != newLevel) {
            NeoForge.EVENT_BUS.post(new LevelEvent.Unload(old));
        }
    }

    @Inject(method = "setLevel(Lnet/minecraft/client/multiplayer/ClientLevel;)V", at = @At("TAIL"))
    private void mekanism$levelLoaded(ClientLevel newLevel, CallbackInfo ci) {
        if (newLevel != null) {
            NeoForge.EVENT_BUS.post(new LevelEvent.Load(newLevel));
        }
    }

    @Inject(method = "clearClientLevel(Lnet/minecraft/client/gui/screens/Screen;)V", at = @At("HEAD"))
    private void mekanism$levelCleared(Screen screen, CallbackInfo ci) {
        ClientLevel old = ((Minecraft) (Object) this).level;
        if (old != null) {
            NeoForge.EVENT_BUS.post(new LevelEvent.Unload(old));
        }
    }
}
