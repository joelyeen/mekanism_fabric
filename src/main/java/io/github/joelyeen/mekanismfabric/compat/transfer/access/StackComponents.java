package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

/** Helpers for changing the components of a stack in place. */
final class StackComponents {

    private StackComponents() {
    }

    /** Makes the target's components equal to the source's. Both stacks must be of the same item. */
    static void assign(ItemStack target, ItemStack source) {
        Set<DataComponentType<?>> types = new HashSet<>(target.getComponents().keySet());
        types.addAll(source.getComponents().keySet());
        for (DataComponentType<?> type : types) {
            copyOne(type, source, target);
        }
    }

    private static <T> void copyOne(DataComponentType<T> type, ItemStack source, ItemStack target) {
        T value = source.get(type);
        if (value == null) {
            target.remove(type);
        } else {
            target.set(type, value);
        }
    }
}
