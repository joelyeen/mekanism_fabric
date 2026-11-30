package io.github.joelyeen.mekanismfabric.compat.fml;

/** Data generation does not run inside the game here. */
public final class DatagenModLoader {

    private DatagenModLoader() {
    }

    public static boolean isRunningDataGen() {
        return false;
    }
}
