package io.github.joelyeen.mekanismfabric.compat.permission;

public record PermissionDynamicContextKey<T>(String name, Class<T> type) {
}
