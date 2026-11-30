package io.github.joelyeen.mekanismfabric.compat.util;

@FunctionalInterface
public interface TriPredicate<T, U, V> {

    boolean test(T t, U u, V v);

    default TriPredicate<T, U, V> negate() {
        return (t, u, v) -> !test(t, u, v);
    }
}
