package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import io.github.joelyeen.mekanismfabric.compat.bus.IModBusEvent;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;

/** Lets listeners change an item's default components. Posted from Fabric's {@code DefaultItemComponentEvents.MODIFY}. */
public class ModifyDefaultComponentsEvent extends Event implements IModBusEvent {

    @FunctionalInterface
    public interface Modifier {

        void modify(DataComponentMap.Builder components, HolderLookup.Provider registries, Item item);
    }

    private final DefaultItemComponentEvents.ModifyContext context;

    public ModifyDefaultComponentsEvent(DefaultItemComponentEvents.ModifyContext context) {
        this.context = context;
    }

    public void modify(ItemLike item, Modifier modifier) {
        Item target = item.asItem();
        context.modify(target, builder -> modifier.modify(builder, null, target));
    }
}
