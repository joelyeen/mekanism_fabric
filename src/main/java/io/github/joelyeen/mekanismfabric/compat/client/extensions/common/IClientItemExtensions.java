package io.github.joelyeen.mekanismfabric.compat.client.extensions.common;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.world.item.Item;

/** Client-side item hooks. Registered through {@code RegisterClientExtensionsEvent}. */
public interface IClientItemExtensions {

    IClientItemExtensions DEFAULT = new IClientItemExtensions() {
    };

    static IClientItemExtensions of(Item item) {
        return Registry.ITEMS.getOrDefault(item, DEFAULT);
    }

    static void register(Item item, IClientItemExtensions extensions) {
        Registry.ITEMS.put(item, extensions);
    }

    /** Backing storage; an interface cannot hold private state. */
    final class Registry {

        static final Map<Item, IClientItemExtensions> ITEMS = new IdentityHashMap<>();

        private Registry() {
        }
    }
}
