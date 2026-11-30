package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/** Lets mods add cauldron interactions. Nothing fires it, and the registration itself is not implemented yet. */
public class RegisterCauldronInteractionEvent extends Event {

    public static class Interaction extends RegisterCauldronInteractionEvent {

        public void registerToAll(TagKey<Item> items, CauldronInteraction interaction) {
        }
    }
}
