package io.github.joelyeen.mekanismfabric.compat.client.event;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;

public abstract class InputEvent extends Event {

    /** Mouse wheel scrolling (posted by MouseScrollMixin). */
    public static class MouseScrollingEvent extends InputEvent implements ICancellableEvent {

        private final double scrollDeltaX;
        private final double scrollDeltaY;

        public MouseScrollingEvent(double scrollDeltaX, double scrollDeltaY) {
            this.scrollDeltaX = scrollDeltaX;
            this.scrollDeltaY = scrollDeltaY;
        }

        public double getScrollDeltaX() {
            return scrollDeltaX;
        }

        public double getScrollDeltaY() {
            return scrollDeltaY;
        }
    }
}
