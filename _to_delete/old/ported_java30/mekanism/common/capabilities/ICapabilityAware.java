package mekanism.common.capabilities;

import io.github.joelyeen.mekanismfabric.compat.capabilities.RegisterCapabilitiesEvent;

@FunctionalInterface
public interface ICapabilityAware {

    void attachCapabilities(RegisterCapabilitiesEvent event);
}