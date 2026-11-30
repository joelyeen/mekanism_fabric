package io.github.joelyeen.mekanismfabric.compat.permission;

public final class PermissionTypes {

    private PermissionTypes() {
    }

    public static final PermissionType<Boolean> BOOLEAN = () -> Boolean.class;
    public static final PermissionType<Integer> INTEGER = () -> Integer.class;
    public static final PermissionType<String> STRING = () -> String.class;
}
