package io.github.joelyeen.mekanismfabric.compat.transfer;

import io.github.joelyeen.mekanismfabric.compat.transfer.resource.Resource;

/**
 * Argument checks shared by resource handler implementations.
 */
public final class TransferPreconditions {

    private TransferPreconditions() {
    }

    public static void checkNonEmpty(Resource resource) {
        if (resource.isEmpty()) {
            throw new IllegalArgumentException("Resource may not be empty");
        }
    }

    public static void checkNonNegative(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount may not be negative: " + amount);
        }
    }

    public static void checkNonEmptyNonNegative(Resource resource, int amount) {
        checkNonEmpty(resource);
        checkNonNegative(amount);
    }
}
