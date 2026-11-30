package io.github.joelyeen.mekanismfabric.compat.transfer;

import io.github.joelyeen.mekanismfabric.compat.transfer.resource.Resource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;

/**
 * Storage for resources, addressed by index ("slot", "tank", ...) from {@code 0} to {@code size() - 1}.
 * <p>
 * Insert and extract operations take a {@link TransactionContext}: their effects only become permanent once the
 * root transaction commits, so callers can simulate by aborting.
 */
public interface ResourceHandler<T extends Resource> {

    /**
     * {@return the raw handler class typed for the given resource}, for creating capabilities. Generic types are erased, so
     * this is a convenience cast.
     */
    @SuppressWarnings("unchecked")
    static <T extends Resource> Class<ResourceHandler<T>> asClass() {
        return (Class<ResourceHandler<T>>) (Class<?>) ResourceHandler.class;
    }

    /**
     * {@return the number of indices of this handler}
     */
    int size();

    /**
     * {@return the resource stored at the index, or the empty resource}
     */
    T getResource(int index);

    long getAmountAsLong(int index);

    /**
     * {@return the capacity of the index for the given resource}
     */
    long getCapacityAsLong(int index, T resource);

    /**
     * {@return whether the resource can ever be stored at the index, regardless of its current contents}
     */
    boolean isValid(int index, T resource);

    /**
     * Inserts up to {@code amount} of the resource at the index.
     *
     * @return the amount that was actually inserted, between 0 and {@code amount}
     */
    int insert(int index, T resource, int amount, TransactionContext transaction);

    /**
     * Extracts up to {@code amount} of the resource from the index.
     *
     * @return the amount that was actually extracted, between 0 and {@code amount}
     */
    int extract(int index, T resource, int amount, TransactionContext transaction);

    /**
     * Inserts into any index. The default tries every index in order. Implementations can override for efficiency.
     */
    default int insert(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int inserted = 0;
        for (int i = 0, size = size(); i < size && inserted < amount; i++) {
            inserted += insert(i, resource, amount - inserted, transaction);
        }
        return inserted;
    }

    /**
     * Extracts from any index. The default tries every index in order. Implementations can override for efficiency.
     */
    default int extract(T resource, int amount, TransactionContext transaction) {
        TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
        int extracted = 0;
        for (int i = 0, size = size(); i < size && extracted < amount; i++) {
            extracted += extract(i, resource, amount - extracted, transaction);
        }
        return extracted;
    }

    default int getAmountAsInt(int index) {
        return (int) Math.min(Integer.MAX_VALUE, getAmountAsLong(index));
    }

    default int getCapacityAsInt(int index, T resource) {
        return (int) Math.min(Integer.MAX_VALUE, getCapacityAsLong(index, resource));
    }
}
