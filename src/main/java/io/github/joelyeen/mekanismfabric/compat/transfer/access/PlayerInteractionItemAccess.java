package io.github.joelyeen.mekanismfabric.compat.transfer.access;

import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** See {@link ItemAccess#forPlayerInteraction}. */
final class PlayerInteractionItemAccess extends ContainerSlotItemAccess {

    private final Player player;

    PlayerInteractionItemAccess(Player player, int slot) {
        super(player.getInventory(), slot);
        this.player = player;
    }

    private boolean infinite() {
        return player.hasInfiniteMaterials();
    }

    @Override
    public int extract(ItemResource resource, int amount, TransactionContext transaction) {
        if (infinite()) {
            //Creative players do not use up items, but still report what could be taken
            ItemStack current = stack();
            return current.isEmpty() || !resource.matches(current) ? 0 : Math.min(amount, current.getCount());
        }
        return super.extract(resource, amount, transaction);
    }

    @Override
    public int exchange(ItemResource newResource, int amount, TransactionContext transaction) {
        ItemResource current = getResource();
        if (amount <= 0 || current.isEmpty()) {
            return 0;
        }
        boolean infinite = infinite();
        if (!infinite) {
            int exchanged = super.exchange(newResource, amount, transaction);
            if (exchanged > 0 || amount >= getAmount()) {
                return exchanged;
            }
        }
        //Only part of the stack is exchanged (or the player is in creative): the replacements go to the inventory instead
        try (Transaction nested = Transaction.open(transaction)) {
            int taken = infinite ? Math.min(amount, getAmount()) : extract(current, amount, nested);
            if (taken != amount && !infinite || taken == 0) {
                return 0;
            }
            if (!newResource.isEmpty()) {
                ItemStack replacement = newResource.toStack(taken);
                nested.addOuterCloseCallback(result -> {
                    if (result.wasCommitted() && !player.getInventory().add(replacement)) {
                        if (!player.level().isClientSide()) {
                            Containers.dropItemStack(player.level(), player.getX(), player.getY(), player.getZ(), replacement);
                        }
                    }
                });
            }
            nested.commit();
            return taken;
        }
    }
}
