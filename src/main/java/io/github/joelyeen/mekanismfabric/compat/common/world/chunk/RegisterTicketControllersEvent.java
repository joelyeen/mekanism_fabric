package io.github.joelyeen.mekanismfabric.compat.common.world.chunk;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.ArrayList;
import java.util.List;

/** Collects ticket controllers. */
public class RegisterTicketControllersEvent extends Event {

    private final List<TicketController> controllers = new ArrayList<>();

    public void register(TicketController controller) {
        controllers.add(controller);
    }

    public List<TicketController> controllers() {
        return controllers;
    }
}
