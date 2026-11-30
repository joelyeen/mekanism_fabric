package mekanism.common.item.interfaces;

import io.github.joelyeen.mekanismfabric.compat.events.ItemAttributeModifierEvent;

public interface IHasConditionalAttributes {

    /// Called on any items that implement this interface when the event is fired for an item of that type.
    void adjustAttributes(ItemAttributeModifierEvent event);
}