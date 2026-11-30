package io.github.joelyeen.mekanismfabric.compat.transfer.fluid;

import io.github.joelyeen.mekanismfabric.compat.fluids.FluidType;
import io.github.joelyeen.mekanismfabric.compat.transfer.ResourceHandler;
import io.github.joelyeen.mekanismfabric.compat.transfer.access.ItemAccess;
import io.github.joelyeen.mekanismfabric.compat.transfer.item.ItemResource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.Transaction;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStackTemplate;

/** A one-bucket fluid handler for a filled bucket item: draining it swaps the item for what it leaves behind (the empty bucket). */
public class BucketResourceHandler implements ResourceHandler<FluidResource> {

    private final ItemAccess access;

    public BucketResourceHandler(ItemAccess access) {
        this.access = access;
    }

    private FluidResource content() {
        ItemResource item = access.getResource();
        if (!item.isEmpty() && item.getItem() instanceof BucketItem bucket) {
            return FluidResource.of(bucket.getContent());
        }
        return FluidResource.EMPTY;
    }

    @Override
    public int size() {
        return 1;
    }

    @Override
    public FluidResource getResource(int index) {
        return content();
    }

    @Override
    public long getAmountAsLong(int index) {
        return content().isEmpty() || access.getAmount() < 1 ? 0 : FluidType.BUCKET_VOLUME;
    }

    @Override
    public long getCapacityAsLong(int index, FluidResource resource) {
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        return resource.equals(content());
    }

    @Override
    public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
        return 0;
    }

    @Override
    public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
        if (amount < FluidType.BUCKET_VOLUME || content().isEmpty() || !resource.equals(content()) || access.getAmount() != 1) {
            return 0;
        }
        ItemResource item = access.getResource();
        ItemStackTemplate remainder = item.toStack(1).getCraftingRemainder();
        try (Transaction nested = Transaction.open(transaction)) {
            if (access.extract(item, 1, nested) != 1) {
                return 0;
            }
            if (remainder != null && access.insert(ItemResource.of(remainder), 1, nested) != 1) {
                return 0;
            }
            nested.commit();
        }
        return FluidType.BUCKET_VOLUME;
    }
}
