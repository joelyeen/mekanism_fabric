package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import net.minecraft.resources.Identifier;

/** Fired around a HUD layer. Not posted yet. */
public abstract class RenderGuiLayerEvent extends Event {

    private final Identifier name;

    protected RenderGuiLayerEvent(Identifier name) {
        this.name = name;
    }

    public Identifier getName() {
        return name;
    }

    public static class Pre extends RenderGuiLayerEvent implements ICancellableEvent {

        public Pre(Identifier name) {
            super(name);
        }
    }

    public static class Post extends RenderGuiLayerEvent {

        public Post(Identifier name) {
            super(name);
        }
    }
}
