package io.github.joelyeen.mekanismfabric.compat.world.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * A slot that works on copies of a stack, with the real storage behind {@link #getStackCopy()} and {@link #setStackCopy(ItemStack)}.
 * <p>
 * {@link #getItem()} hands out a copy and remembers it. When vanilla changes that copy in place and then calls {@link #setChanged()}
 * the copy is written back, but only if it differs from what was handed out, so a stale copy never overwrites changes made elsewhere.
 */
public abstract class StackCopySlot extends Slot {

    private static final Container EMPTY = new SimpleContainer(1);

    @Nullable
    private ItemStack cachedReturnedStack;
    @Nullable
    private ItemStack cachedSnapshot;

    protected StackCopySlot(int slot, int x, int y) {
        super(EMPTY, slot, x, y);
    }

    protected abstract ItemStack getStackCopy();

    protected abstract void setStackCopy(ItemStack stack);

    /** Forgets the stack that {@link #getItem()} last returned, so a later {@link #setChanged()} does not write it back. */
    public void clearCachedReturnStack() {
        cachedReturnedStack = null;
        cachedSnapshot = null;
    }

    @Override
    public ItemStack getItem() {
        cachedReturnedStack = getStackCopy();
        cachedSnapshot = cachedReturnedStack.copy();
        return cachedReturnedStack;
    }

    @Override
    public void set(ItemStack stack) {
        clearCachedReturnStack();
        setStackCopy(stack);
        setChanged();
    }

    @Override
    public void setChanged() {
        if (cachedReturnedStack != null && cachedSnapshot != null && !ItemStack.matches(cachedReturnedStack, cachedSnapshot)) {
            setStackCopy(cachedReturnedStack);
        }
        clearCachedReturnStack();
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack stack = getStackCopy();
        if (stack.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        ItemStack split = stack.split(amount);
        setStackCopy(stack);
        clearCachedReturnStack();
        return split;
    }
}
