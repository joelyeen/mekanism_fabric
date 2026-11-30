package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Item handler views of a player's inventory, plus helpers to hand items to the player. */
public final class PlayerInventoryWrapper {

    /** The number of main inventory slots (hotbar and storage), which come before the armor slots. */
    private static final int MAIN_SLOTS = 36;

    public static PlayerInventoryWrapper of(Player player) {
        return new PlayerInventoryWrapper(player);
    }

    public static PlayerInventoryWrapper of(net.minecraft.world.entity.player.Inventory inventory) {
        return new PlayerInventoryWrapper(inventory.player);
    }

    private final Player player;

    private PlayerInventoryWrapper(Player player) {
        this.player = player;
    }

    /** {@return a handler of the hotbar and storage slots, hotbar first} */
    public ResourceHandler<ItemResource> getMainSlots() {
        List<SlotItemAccess> slots = new ArrayList<>(MAIN_SLOTS);
        Inventory inventory = player.getInventory();
        for (int i = 0; i < MAIN_SLOTS; i++) {
            slots.add(new ContainerSlotItemAccess(inventory, i));
        }
        return new SlotsResourceHandler(slots);
    }

    /**
     * {@return a handler of every slot a player carries items in: hotbar and storage (0-35), then boots, leggings, chestplate, helmet (36-39) and the offhand (40)}
     * Armor goes through {@link Inventory#setItem} (the equipment storage directly), so charging worn items does not trigger equip sounds or events.
     */
    public ResourceHandler<ItemResource> getAllSlots() {
        List<SlotItemAccess> slots = new ArrayList<>(MAIN_SLOTS + 5);
        Inventory inventory = player.getInventory();
        for (int i = 0; i < MAIN_SLOTS + 5; i++) {
            slots.add(new ContainerSlotItemAccess(inventory, i));
        }
        return new SlotsResourceHandler(slots);
    }

    /** {@return a handler of the main hand (index 0) and offhand (index 1)} */
    public ResourceHandler<ItemResource> getHandSlots() {
        return new SlotsResourceHandler(List.of(handAccess(InteractionHand.MAIN_HAND), handAccess(InteractionHand.OFF_HAND)));
    }

    /** {@return a handler of the slot that holds the item in the given hand} */
    public ResourceHandler<ItemResource> getHandSlot(InteractionHand hand) {
        return new SlotsResourceHandler(List.of(handAccess(hand)));
    }

    private SlotItemAccess handAccess(InteractionHand hand) {
        Inventory inventory = player.getInventory();
        return new ContainerSlotItemAccess(inventory, hand == InteractionHand.MAIN_HAND ? inventory.getSelectedSlot() : Inventory.SLOT_OFFHAND);
    }

    /**
     * Inserts into the main slots, filling matching stacks before using empty slots.
     *
     * @return the amount inserted
     */
    public int insert(ItemResource resource, int amount, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0) {
            return 0;
        }
        ResourceHandler<ItemResource> main = getMainSlots();
        int remaining = amount;
        for (int pass = 0; pass < 2 && remaining > 0; pass++) {
            for (int i = 0; i < main.size() && remaining > 0; i++) {
                boolean empty = main.getResource(i).isEmpty();
                if (empty == (pass == 1)) {
                    remaining -= main.insert(i, resource, remaining, transaction);
                }
            }
        }
        return amount - remaining;
    }

    /** Inserts as much as fits into the main slots and drops what is left, like vanilla's {@code placeItemBackInInventory}. */
    public void placeItemBackInInventory(ItemResource resource, int amount, TransactionContext transaction) {
        int inserted = insert(resource, amount, transaction);
        if (inserted < amount) {
            drop(resource, amount - inserted, false, false, transaction);
        }
    }

    /**
     * Drops the items into the world next to the player once the outermost transaction commits.
     *
     * @param thrown whether to throw the items in the direction the player is looking, rather than dropping them at their feet
     * @param setThrower unused; thrower tracking is not supported by this port
     *
     * @return the amount that will be dropped
     */
    public int drop(ItemResource resource, int amount, boolean thrown, boolean setThrower, TransactionContext transaction) {
        if (resource.isEmpty() || amount <= 0 || player.level().isClientSide()) {
            return 0;
        }
        transaction.addOuterCloseCallback(result -> {
            if (result.wasCommitted()) {
                int remaining = amount;
                while (remaining > 0) {
                    ItemStack stack = resource.toStack(Math.min(remaining, resource.toStack(1).getMaxStackSize()));
                    remaining -= stack.getCount();
                    ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getEyeY() - 0.3, player.getZ(), stack);
                    entity.setPickUpDelay(40);
                    if (thrown) {
                        entity.setDeltaMovement(player.getLookAngle().scale(0.3));
                    }
                    player.level().addFreshEntity(entity);
                }
            }
        });
        return amount;
    }
}
