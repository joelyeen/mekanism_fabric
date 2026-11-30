package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import net.minecraft.world.item.ItemStack;

public final class ItemUtil {

    private ItemUtil() {
    }

    /** {@return a copy of the contents of the given index as a stack} */
    public static ItemStack getStack(ResourceHandler<ItemResource> handler, int index) {
        return handler.getResource(index).toStack(handler.getAmountAsInt(index));
    }
}
