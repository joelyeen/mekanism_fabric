package io.github.joelyeen.mekanismfabric.compat.datamaps;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;

public class RegisterDataMapTypesEvent extends Event {

    public void register(DataMapType<?, ?> type) {
        DataMapStore.registerType(type);
    }
}
