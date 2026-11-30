package mekanism.common.content.network.distribution;

import mekanism.common.content.network.transmitter.BufferedResourceTransmitter;
import mekanism.common.lib.distribution.Target;
import io.github.joelyeen.mekanismfabric.compat.transfer.resource.Resource;
import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.TransactionContext;

public class ResourceTransmitterSaveTarget<RESOURCE extends Resource> extends Target<BufferedResourceTransmitter<RESOURCE, ?, ?, ?>.SaveShareJournal, RESOURCE> {

    public ResourceTransmitterSaveTarget(int expectedSize) {
        super(expectedSize);
    }

    @Override
    protected long accept(BufferedResourceTransmitter<RESOURCE, ?, ?, ?>.SaveShareJournal handler, RESOURCE resource, long amount, TransactionContext transaction) {
        return handler.accept(resource, amount, transaction);
    }
}