package io.github.joelyeen.mekanismfabric.compat.transfer.energy;

import io.github.joelyeen.mekanismfabric.compat.transfer.TransferPreconditions;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;

/**
 * Storage for a single energy buffer. Unlike {@link io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler} there is no resource type and no index.
 */
public interface EnergyHandler {

    long getAmountAsLong();

    long getCapacityAsLong();

    /**
     * Inserts up to {@code amount} energy.
     *
     * @return the amount actually inserted, between 0 and {@code amount}
     */
    int insert(int amount, TransactionContext transaction);

    /**
     * Extracts up to {@code amount} energy.
     *
     * @return the amount actually extracted, between 0 and {@code amount}
     */
    int extract(int amount, TransactionContext transaction);

    default int getAmountAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, getAmountAsLong());
    }

    default int getCapacityAsInt() {
        return (int) Math.min(Integer.MAX_VALUE, getCapacityAsLong());
    }

    static void checkAmount(int amount) {
        TransferPreconditions.checkNonNegative(amount);
    }
}
