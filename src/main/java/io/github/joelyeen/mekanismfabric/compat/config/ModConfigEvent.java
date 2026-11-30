package io.github.joelyeen.mekanismfabric.compat.config;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;

/** Fired on the mod bus when a config is loaded, reloaded or unloaded. */
public abstract class ModConfigEvent extends Event {

    private final ModConfig config;

    protected ModConfigEvent(ModConfig config) {
        this.config = config;
    }

    public ModConfig getConfig() {
        return config;
    }

    public static class Loading extends ModConfigEvent {

        public Loading(ModConfig config) {
            super(config);
        }
    }

    public static class Reloading extends ModConfigEvent {

        public Reloading(ModConfig config) {
            super(config);
        }
    }

    public static class Unloading extends ModConfigEvent {

        public Unloading(ModConfig config) {
            super(config);
        }
    }
}
