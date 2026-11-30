package io.github.joelyeen.mekanismfabric.compat.transfer.resource;

import java.util.Objects;

/**
 * A resource together with an amount.
 */
public record ResourceStack<T extends Resource>(T resource, int amount) {

    public ResourceStack {
        Objects.requireNonNull(resource);
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be non-negative: " + amount);
        }
    }

    public static <T extends Resource> ResourceStack<T> create(T resource, int amount) {
        return new ResourceStack<>(resource, amount);
    }

    public boolean isEmpty() {
        return amount == 0 || resource.isEmpty();
    }
}
