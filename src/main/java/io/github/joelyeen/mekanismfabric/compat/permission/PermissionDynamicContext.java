package io.github.joelyeen.mekanismfabric.compat.permission;

public record PermissionDynamicContext<T>(PermissionDynamicContextKey<T> key, T value) {
}
