package mekanism.common.component.containers.creator;

import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;

@FunctionalInterface
public interface IBasicContainerCreator<CONTAINER> {

    CONTAINER create(ItemAccess attachedAccess, int containerIndex);
}