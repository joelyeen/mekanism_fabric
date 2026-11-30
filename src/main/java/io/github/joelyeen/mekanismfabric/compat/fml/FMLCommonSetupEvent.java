package io.github.joelyeen.mekanismfabric.compat.fml;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;

/** Posted once after all registration. Fabric has no deferred work queue, so work runs immediately. */
public class FMLCommonSetupEvent extends Event {

    public void enqueueWork(Runnable work) {
        work.run();
    }
}
