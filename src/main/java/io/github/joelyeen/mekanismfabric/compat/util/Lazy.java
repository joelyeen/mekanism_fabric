package io.github.joelyeen.mekanismfabric.compat.util;

import java.util.function.Supplier;

/** A supplier whose value is computed on first use and then kept until {@link #invalidate()}. */
public final class Lazy<T> implements Supplier<T> {

    public static <T> Lazy<T> of(Supplier<T> supplier) {
        return new Lazy<>(supplier);
    }

    private final Supplier<T> supplier;
    private T value;
    private boolean computed;

    private Lazy(Supplier<T> supplier) {
        this.supplier = supplier;
    }

    @Override
    public synchronized T get() {
        if (!computed) {
            value = supplier.get();
            computed = true;
        }
        return value;
    }

    public synchronized void invalidate() {
        value = null;
        computed = false;
    }
}
