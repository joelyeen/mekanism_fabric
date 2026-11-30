package mekanism.common.component;

import io.github.joelyeen.mekanismfabric.compat.bus.IEventBus;

@FunctionalInterface
public interface IComponentAware {

    void addComponents(IEventBus eventBus);
}