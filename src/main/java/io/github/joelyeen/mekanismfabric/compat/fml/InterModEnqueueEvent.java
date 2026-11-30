package io.github.joelyeen.mekanismfabric.compat.fml;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;

/** Posted after common setup, to send {@link InterModComms} messages. Nothing posts it yet. */
public class InterModEnqueueEvent extends Event {

    public void enqueueWork(Runnable work) {
        work.run();
    }
}
