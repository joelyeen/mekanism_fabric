package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.TransferPreconditions;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import io.github.joelyeen.mekanismfabric.compat.capabilities.CapabilityRegistry;
import io.github.joelyeen.mekanismfabric.compat.capabilities.ItemCapability;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Access to a single stack of items in some place (a slot, a hand, a standalone stack), through which the stack's item
 * count and data components can be changed transactionally. Item capabilities take an {@code ItemAccess} as context so
 * handlers can write their state back to wherever the item lives.
 */
public interface ItemAccess {

    ItemResource getResource();

    int getAmount();

    /**
     * Inserts up to {@code amount} of the resource into this access.
     *
     * @return the amount inserted
     */
    int insert(ItemResource resource, int amount, TransactionContext transaction);

    /**
     * Extracts up to {@code amount} of the resource from this access.
     *
     * @return the amount extracted
     */
    int extract(ItemResource resource, int amount, TransactionContext transaction);

    /**
     * Replaces up to {@code amount} of the current resource with the new resource. The default implementation extracts the
     * current resource and inserts the new one, and only succeeds if all of the extracted amount could be re-inserted.
     *
     * @return the amount exchanged, 0 if nothing was
     */
    default int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(amount);
        ItemResource current = getResource();
        if (amount == 0 || current.isEmpty()) {
            return 0;
        } else if (newResource.equals(current)) {
            return Math.min(amount, getAmount());
        }
        try (Transaction nested = Transaction.open(transaction)) {
            int extracted = extract(current, amount, nested);
            if (extracted == 0) {
                return 0;
            }
            int inserted = newResource.isEmpty() ? extracted : insert(newResource, extracted, nested);
            if (inserted == extracted) {
                nested.commit();
                return extracted;
            }
        }
        return 0;
    }

    /**
     * {@return an access that treats the stack as a single item}, so exchanges only ever affect one item at a time.
     */
    default ItemAccess oneByOne() {
        return new OneByOneItemAccess(this);
    }

    /**
     * Looks up an item capability for the stack this access currently holds.
     *
     * @return the capability, or {@code null} if the access is empty or no provider supplies one
     */
    default <T> T getCapability(ItemCapability<T, ItemAccess> capability) {
        ItemResource resource = getResource();
        if (resource.isEmpty()) {
            return null;
        }
        return CapabilityRegistry.queryItem(resource.toStack(Math.max(1, getAmount())), capability, this);
    }

    /**
     * An access that changes the given stack in place. The item cannot change, so exchanges only work for the same item with
     * different components, and only for the whole stack.
     */
    static ItemAccess forStack(ItemStack stack) {
        return new StackItemAccess(stack);
    }

    /** An access to one index of an item handler. */
    static ItemAccess forHandlerIndex(ResourceHandler<ItemResource> handler, int index) {
        return new HandlerIndexItemAccess(handler, index);
    }

    /** Same as {@link #forHandlerIndex}, for handlers where the index must be valid. */
    static ItemAccess forHandlerIndexStrict(ResourceHandler<ItemResource> handler, int index) {
        return new HandlerIndexItemAccess(handler, index);
    }

    /** An access to a slot of the player's inventory. */
    static ItemAccess forPlayerSlot(Player player, int slot) {
        return new ContainerSlotItemAccess(player.getInventory(), slot);
    }

    /**
     * An access to the item in the player's hand. Exchanging part of a stack puts the replacement items into the player's
     * inventory (or drops them) once the transaction commits, and creative players do not use up items.
     */
    static ItemAccess forPlayerInteraction(Player player, InteractionHand hand) {
        Inventory inventory = player.getInventory();
        int slot = switch (hand) {
            case MAIN_HAND -> inventory.getSelectedSlot();
            case OFF_HAND -> Inventory.SLOT_OFFHAND;
        };
        return new PlayerInteractionItemAccess(player, slot);
    }

    /** An access to the stack the player is carrying with the cursor in a menu. */
    static ItemAccess forPlayerCursor(Player player, AbstractContainerMenu menu) {
        return new MenuCursorItemAccess(menu);
    }

    /**
     * An access for a player with infinite materials: a detached copy of the stack, so the player's real inventory is
     * never changed.
     */
    static ItemAccess forInfiniteMaterials(Player player, ItemStack stack) {
        return new DetachedItemAccess(ItemResource.of(stack), stack.getCount());
    }
}
