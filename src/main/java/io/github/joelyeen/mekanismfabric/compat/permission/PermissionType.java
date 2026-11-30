package io.github.joelyeen.mekanismfabric.compat.permission;

/** Value type of a permission node. */
public interface PermissionType<T> {

    Class<T> type();
}
