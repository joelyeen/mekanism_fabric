package mekanism.common.recipe.upgrade;

import mekanism.common.component.LockData;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.util.ItemAccessUtils;
import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public class LockRecipeData implements RecipeUpgradeData<LockRecipeData> {

    private final LockData lockData;

    LockRecipeData(LockData lockData) {
        this.lockData = lockData;
    }

    @Nullable
    @Override
    public LockRecipeData merge(LockRecipeData other) {
        return lockData.equals(other.lockData) ? this : null;
    }

    @Override
    public boolean applyToStack(ItemAccess itemAccess, TransactionContext transaction) {
        return ItemAccessUtils.exchange(itemAccess, itemAccess.getResource().with(MekanismDataComponents.LOCK, lockData), transaction);
    }
}