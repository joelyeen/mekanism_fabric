package io.github.joelyeen.mekanismfabric.compat.permission;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.Collection;

public abstract class PermissionGatherEvent extends Event {

    public static class Nodes extends PermissionGatherEvent {

        public void addNodes(PermissionNode<?>... nodes) {
            addNodes(java.util.List.of(nodes));
        }

        public void addNodes(Collection<PermissionNode<?>> nodes) {
            PermissionAPI.registerNodes(nodes);
        }
    }
}
