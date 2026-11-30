package io.github.joelyeen.mekanismfabric.compat.transfer;

import io.github.joelyeen.mekanismfabric.compat.transfer.resource.Resource;
import io.github.joelyeen.mekanismfabric.compat.transfer.resource.ResourceStack;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import java.util.function.Predicate;

/**
 * Helpers for working with {@link ResourceHandler}s.
 * <p>
 * Where a {@code transaction} parameter is {@code null}, the helper opens (and commits) its own root transaction.
 */
public final class ResourceHandlerUtil {

    private ResourceHandlerUtil() {
    }

    /**
     * {@return true if every index of the handler is empty}
     */
    public static boolean isEmpty(ResourceHandler<?> handler) {
        for (int i = 0, size = handler.size(); i < size; i++) {
            if (!handler.getResource(i).isEmpty() && handler.getAmountAsLong(i) > 0) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@return true if every index holds a resource and is at capacity}. Empty indices count as not full.
     */
    public static <T extends Resource> boolean isFull(ResourceHandler<T> handler) {
        for (int i = 0, size = handler.size(); i < size; i++) {
            T resource = handler.getResource(i);
            if (resource.isEmpty() || handler.getAmountAsLong(i) < handler.getCapacityAsLong(i, resource)) {
                return false;
            }
        }
        return true;
    }

    /**
     * {@return true if any index currently holds the resource}
     */
    public static <T extends Resource> boolean contains(ResourceHandler<T> handler, T resource) {
        for (int i = 0, size = handler.size(); i < size; i++) {
            if (handler.getResource(i).equals(resource) && handler.getAmountAsLong(i) > 0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Inserts, preferring indices that already hold the same resource before falling back to empty ones.
     *
     * @return the amount inserted
     */
    public static <T extends Resource> int insertStacking(ResourceHandler<T> handler, T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        if (transaction == null) {
            try (Transaction root = Transaction.openRoot()) {
                int inserted = insertStacking(handler, resource, amount, root);
                root.commit();
                return inserted;
            }
        }
        int inserted = 0;
        int size = handler.size();
        for (int i = 0; i < size && inserted < amount; i++) {
            if (handler.getResource(i).equals(resource)) {
                inserted += handler.insert(i, resource, amount - inserted, transaction);
            }
        }
        for (int i = 0; i < size && inserted < amount; i++) {
            if (handler.getResource(i).isEmpty()) {
                inserted += handler.insert(i, resource, amount - inserted, transaction);
            }
        }
        return inserted;
    }

    /**
     * Finds the first resource in the handler matching the filter that can actually be extracted.
     *
     * @return the resource, or {@code null} if there is none
     */
    public static <T extends Resource> T findExtractableResource(ResourceHandler<T> handler, Predicate<T> filter, TransactionContext transaction) {
        for (int i = 0, size = handler.size(); i < size; i++) {
            T resource = handler.getResource(i);
            if (resource.isEmpty() || !filter.test(resource)) {
                continue;
            }
            try (Transaction simulation = Transaction.open(transaction)) {
                //Never committed, so this only simulates
                if (handler.extract(i, resource, 1, simulation) > 0) {
                    return resource;
                }
            }
        }
        return null;
    }

    /**
     * Extracts up to {@code maxAmount} of the first extractable resource matching the filter.
     *
     * @return what was extracted, or {@code null} if nothing was
     */
    public static <T extends Resource> ResourceStack<T> extractFirst(ResourceHandler<T> handler, Predicate<T> filter, int maxAmount, TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        if (transaction == null) {
            try (Transaction root = Transaction.openRoot()) {
                ResourceStack<T> result = extractFirst(handler, filter, maxAmount, root);
                if (result != null) {
                    root.commit();
                }
                return result;
            }
        }
        for (int i = 0, size = handler.size(); i < size; i++) {
            T resource = handler.getResource(i);
            if (resource.isEmpty() || !filter.test(resource)) {
                continue;
            }
            int extracted = handler.extract(i, resource, maxAmount, transaction);
            if (extracted > 0) {
                return ResourceStack.create(resource, extracted);
            }
        }
        return null;
    }

    /**
     * Moves up to {@code maxAmount} of the first resource matching the filter from one handler to another. Only what the
     * destination accepts is removed from the source.
     *
     * @return what was moved, or {@code null} if nothing was
     */
    public static <T extends Resource> ResourceStack<T> moveFirst(ResourceHandler<T> from, ResourceHandler<T> to, Predicate<T> filter, int maxAmount,
          TransactionContext transaction) {
        TransferPreconditions.checkNonNegative(maxAmount);
        if (transaction == null) {
            try (Transaction root = Transaction.openRoot()) {
                ResourceStack<T> result = moveFirst(from, to, filter, maxAmount, root);
                if (result != null) {
                    root.commit();
                }
                return result;
            }
        }
        for (int i = 0, size = from.size(); i < size; i++) {
            T resource = from.getResource(i);
            if (resource.isEmpty() || !filter.test(resource)) {
                continue;
            }
            int movable;
            try (Transaction simulation = Transaction.open(transaction)) {
                int extractable = from.extract(i, resource, maxAmount, simulation);
                movable = extractable == 0 ? 0 : insertStacking(to, resource, extractable, simulation);
            }
            if (movable == 0) {
                continue;
            }
            try (Transaction move = Transaction.open(transaction)) {
                int extracted = from.extract(i, resource, movable, move);
                int inserted = extracted == 0 ? 0 : insertStacking(to, resource, extracted, move);
                if (extracted == movable && inserted == movable) {
                    move.commit();
                    return ResourceStack.create(resource, movable);
                }
            }
        }
        return null;
    }
}
