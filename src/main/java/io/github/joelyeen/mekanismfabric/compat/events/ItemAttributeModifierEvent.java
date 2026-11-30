package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.Event;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** Fired whenever an item stack's attribute modifiers are read, so listeners can add conditional modifiers. */
public class ItemAttributeModifierEvent extends Event {

    private final ItemStack stack;
    private final ItemAttributeModifiers defaultModifiers;
    private ItemAttributeModifiers modifiers;

    public ItemAttributeModifierEvent(ItemStack stack, ItemAttributeModifiers defaultModifiers) {
        this.stack = stack;
        this.defaultModifiers = defaultModifiers;
        this.modifiers = defaultModifiers;
    }

    public ItemStack getItemStack() {
        return stack;
    }

    public ItemAttributeModifiers getDefaultModifiers() {
        return defaultModifiers;
    }

    public List<ItemAttributeModifiers.Entry> getModifiers() {
        return modifiers.modifiers();
    }

    public ItemAttributeModifiers getResult() {
        return modifiers;
    }

    public boolean isModified() {
        return modifiers != defaultModifiers;
    }

    public void addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        modifiers = modifiers.withModifierAdded(attribute, modifier, slot);
    }

    /** Replaces the modifiers of the attribute that have the same id as the new one, then adds the new one. */
    public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
        ItemAttributeModifiers.Builder builder = ItemAttributeModifiers.builder();
        for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
            if (!(entry.attribute().equals(attribute) && entry.modifier().id().equals(modifier.id()))) {
                builder.add(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        builder.add(attribute, modifier, slot);
        modifiers = builder.build();
    }
}
