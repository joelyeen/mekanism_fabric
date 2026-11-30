package io.github.joelyeen.mekanismfabric.compat.client;

import io.github.joelyeen.mekanismfabric.compat.client.event.sound.PlaySoundEvent;
import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.jspecify.annotations.Nullable;

public final class ClientHooks {

    private ClientHooks() {
    }

    /** Runs the sound through {@link PlaySoundEvent} listeners; returns the sound to play, or null if it was dropped. */
    @Nullable
    public static SoundInstance playSound(SoundEngine engine, SoundInstance sound) {
        PlaySoundEvent event = new PlaySoundEvent(engine, sound);
        NeoForge.EVENT_BUS.post(event);
        return event.getSound();
    }
}
