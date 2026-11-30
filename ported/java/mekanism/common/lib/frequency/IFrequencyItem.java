package mekanism.common.lib.frequency;

import mekanism.common.component.FrequencyAware;
import mekanism.common.registries.MekanismDataComponents;
import net.minecraft.core.component.DataComponentType;
import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public interface IFrequencyItem {

    FrequencyType<?> getFrequencyType();

    default void pruneInvalidTrusted(ItemAccess itemAccess, TransactionContext transaction) {
        pruneInvalidTrusted(itemAccess, transaction, MekanismDataComponents.getFrequencyComponent(getFrequencyType()));
    }

    private <FREQ extends Frequency> void pruneInvalidTrusted(ItemAccess itemAccess, TransactionContext transaction, @Nullable DataComponentType<? extends FrequencyAware<FREQ>> frequencyComponent) {
        if (frequencyComponent != null) {
            FrequencyAware<FREQ> frequencyAware = itemAccess.getResource().get(frequencyComponent);
            if (frequencyAware != null) {
                frequencyAware.pruneInvalidTrusted(itemAccess, frequencyComponent, transaction);
            }
        }
    }
}