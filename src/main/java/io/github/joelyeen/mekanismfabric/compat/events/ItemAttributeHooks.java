package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jspecify.annotations.Nullable;

/** Entry point for {@code ItemStackAttributeMixin}. */
public final class ItemAttributeHooks {

    private static final ThreadLocal<Boolean> ACTIVE = ThreadLocal.withInitial(() -> false);

    private ItemAttributeHooks() {
    }

    /** @return the modifiers listeners want the stack to have; the given value if nobody changed anything. */
    public static @Nullable ItemAttributeModifiers modify(ItemStack stack, @Nullable ItemAttributeModifiers current) {
        if (ACTIVE.get() || stack.isEmpty()) {
            //Listeners may read other components, which could in turn read these modifiers
            return current;
        }
        ACTIVE.set(true);
        try {
            ItemAttributeModifierEvent event = NeoForge.EVENT_BUS.post(new ItemAttributeModifierEvent(stack, current == null ? ItemAttributeModifiers.EMPTY : current));
            return event.isModified() ? event.getResult() : current;
        } finally {
            ACTIVE.set(false);
        }
    }
}
