package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.events.ItemAttributeHooks;
import net.minecraft.core.component.DataComponentHolder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/**
 * Lets {@code ItemAttributeModifierEvent} listeners change the attribute modifiers an item stack reports.
 * <p>
 * {@code ItemStack} does not declare {@code get}/{@code getOrDefault} (they are default methods of {@link DataComponentHolder}), so they cannot be injected
 * into. Instead this mixin adds overrides to the stack that read the components like the defaults do and then post the event for the attribute modifiers.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackAttributeMixin implements DataComponentHolder {

    @Override
    @SuppressWarnings("unchecked")
    public <T> @Nullable T get(DataComponentType<? extends T> type) {
        T value = (T) this.getComponents().get(type);
        return (T) mekanism$modify(type, value);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T getOrDefault(DataComponentType<? extends T> type, T defaultValue) {
        T value = (T) this.getComponents().get(type);
        value = (T) mekanism$modify(type, value);
        return value != null ? value : defaultValue;
    }

    @Unique
    private @Nullable Object mekanism$modify(DataComponentType<?> type, @Nullable Object value) {
        if (type == DataComponents.ATTRIBUTE_MODIFIERS) {
            return ItemAttributeHooks.modify((ItemStack) (Object) this, (ItemAttributeModifiers) value);
        }
        return value;
    }
}
