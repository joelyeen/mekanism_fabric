package mekanism.common.lib.recipetransfer;

import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandlerUtil;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public interface RecipePlacementHelper<RESULT extends @Nullable Object> {

    ResourceHandler<ItemResource> itemHandler();

    default boolean sendItemsToPlayerInventory(ItemResource resource, int amount, TransactionContext transaction) {
        return ResourceHandlerUtil.insertStacking(itemHandler(), resource, amount, transaction) == amount;
    }

    default RESULT successNoAction() {
        return success();
    }

    RESULT success();

    RESULT error();

    default RESULT missingItems(int slot) {
        return error();
    }

    default RESULT notEnoughRoom() {
        return error();
    }

    default RESULT unableToClearInput(int slot) {
        return error();
    }

    default void markInputUsed(int slotUsedFor, ItemResource resource, int amount) {
    }

    boolean useMaxItems();
}