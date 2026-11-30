package io.github.joelyeen.mekanismfabric.compat.transfer.item;

import io.github.joelyeen.mekanismfabric.compat.transfer.resource.RegisteredResource;
import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentPatch;
import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.ItemLike;

/**
 * An immutable item type plus data components, without a count. Backed by a private single-item {@link ItemStack}
 * that is never exposed or mutated, so component lookups behave exactly like vanilla's.
 */
public final class ItemResource implements RegisteredResource<Item>, DataComponentGetter {

    public static final ItemResource EMPTY = new ItemResource(ItemStack.EMPTY);

    /** Codec for a non-empty resource. */
    public static final Codec<ItemResource> CODEC = ItemStack.CODEC.xmap(ItemResource::of, resource -> resource.toStack(1));

    /** Same format as {@link #CODEC}, but also accepts the empty resource. */
    public static final Codec<ItemResource> OPTIONAL_CODEC = ItemStack.OPTIONAL_CODEC.xmap(ItemResource::of, resource -> resource.toStack(1));

    /** Accepts the empty resource. */
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemResource> STREAM_CODEC = ItemStack.OPTIONAL_STREAM_CODEC.map(ItemResource::of,
          resource -> resource.toStack(1));

    public static ItemResource of(ItemStack stack) {
        return stack.isEmpty() ? EMPTY : new ItemResource(stack.copyWithCount(1));
    }

    public static ItemResource of(ItemLike item) {
        return of(new ItemStack(item));
    }

    public static ItemResource of(Holder<Item> item) {
        return of(new ItemStack(item));
    }

    public static ItemResource of(Holder<Item> item, DataComponentPatch patch) {
        return of(new ItemStack(item, 1, patch));
    }

    /** The count of the template is ignored. */
    public static ItemResource of(ItemStackTemplate template) {
        return of(template.create());
    }

    private final ItemStack stack;

    private ItemResource(ItemStack stack) {
        this.stack = stack;
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public Holder<Item> typeHolder() {
        return stack.typeHolder();
    }

    public Item getItem() {
        return stack.getItem();
    }

    public DataComponentPatch getComponentsPatch() {
        return stack.getComponentsPatch();
    }

    @Override
    public <T> T get(DataComponentType<? extends T> type) {
        return stack.get(type);
    }

    public boolean has(DataComponentType<?> type) {
        return stack.has(type);
    }

    /**
     * {@return a copy of this resource with the component set to the value}
     */
    public <T> ItemResource with(DataComponentType<T> type, T value) {
        if (isEmpty()) {
            return this;
        }
        ItemStack copy = stack.copy();
        copy.set(type, value);
        return of(copy);
    }

    /**
     * {@return a new stack of this resource with the given count, or {@link ItemStack#EMPTY} if the count is 0 or this is empty}
     */
    public ItemStack toStack(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("Count may not be negative: " + count);
        }
        return count == 0 || isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(count);
    }

    /**
     * {@return true if the stack has the same item and components as this resource}. Counts are ignored.
     */
    public boolean matches(ItemStack other) {
        return ItemStack.isSameItemSameComponents(stack, other);
    }

    public boolean matches(ItemStackTemplate other) {
        return matches(other.create());
    }

    public boolean is(net.minecraft.world.level.ItemLike item) {
        return getItem() == item.asItem();
    }

    /** {@return the resource without the given component, as an explicit removal} */
    public ItemResource without(DataComponentType<?> type) {
        if (isEmpty()) {
            return this;
        }
        ItemStack copy = stack.copy();
        copy.remove(type);
        return of(copy);
    }

    public ItemResource without(Supplier<? extends DataComponentType<?>> type) {
        return without(type.get());
    }

    public <T> T get(Supplier<? extends DataComponentType<? extends T>> type) {
        return get(type.get());
    }

    public boolean has(Supplier<? extends DataComponentType<?>> type) {
        return has(type.get());
    }

    public <T> ItemResource with(Supplier<? extends DataComponentType<T>> type, T value) {
        return with(type.get(), value);
    }

    /** {@return a single item stack of this resource} */
    public ItemStack toStack() {
        return toStack(1);
    }

    public int getMaxStackSize() {
        return isEmpty() ? 0 : stack.getMaxStackSize();
    }

    public Component getHoverName() {
        return stack.getHoverName();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return obj instanceof ItemResource other && ItemStack.isSameItemSameComponents(stack, other.stack);
    }

    @Override
    public int hashCode() {
        return isEmpty() ? 0 : ItemStack.hashItemAndComponents(stack);
    }

    @Override
    public String toString() {
        return isEmpty() ? "ItemResource{empty}" : "ItemResource{" + stack + "}";
    }
}
