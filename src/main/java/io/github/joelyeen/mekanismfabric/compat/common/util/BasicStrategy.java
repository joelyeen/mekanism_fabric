package io.github.joelyeen.mekanismfabric.compat.common.util;

import it.unimi.dsi.fastutil.Hash;
import java.util.Objects;

/** A fastutil hash strategy that just uses {@code equals} and {@code hashCode}. */
public enum BasicStrategy implements Hash.Strategy<Object> {
    BASIC;

    @Override
    public int hashCode(Object o) {
        return Objects.hashCode(o);
    }

    @Override
    public boolean equals(Object a, Object b) {
        return Objects.equals(a, b);
    }
}
