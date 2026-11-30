package mekanism.common.lib.transaction;

import io.github.joelyeen.mekanismfabric.compat.transfer.transaction.SnapshotJournal;

public class SimpleDoubleJournal extends SnapshotJournal<Double> {

    public double value;

    public SimpleDoubleJournal() {
    }

    public SimpleDoubleJournal(double value) {
        this.value = value;
    }

    @Override
    protected Double createSnapshot() {
        return value;
    }

    @Override
    protected void revertToSnapshot(Double snapshot) {
        this.value = snapshot;
    }
}