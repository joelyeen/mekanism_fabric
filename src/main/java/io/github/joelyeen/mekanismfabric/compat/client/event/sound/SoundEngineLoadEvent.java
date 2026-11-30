package io.github.joelyeen.mekanismfabric.compat.client.event.sound;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.client.sounds.SoundEngine;

public class SoundEngineLoadEvent extends Event {

    private final SoundEngine engine;

    public SoundEngineLoadEvent(SoundEngine engine) {
        this.engine = engine;
    }

    public SoundEngine getEngine() {
        return engine;
    }
}
