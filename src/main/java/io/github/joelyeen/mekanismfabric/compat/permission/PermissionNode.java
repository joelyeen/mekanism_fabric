package io.github.joelyeen.mekanismfabric.compat.permission;

import java.util.UUID;
import org.jspecify.annotations.Nullable;
import net.minecraft.server.level.ServerPlayer;

public class PermissionNode<T> {

    @FunctionalInterface
    public interface PermissionResolver<T> {

        T resolve(@Nullable ServerPlayer player, UUID playerUUID, PermissionDynamicContext<?>... context);
    }

    private final String nodeName;
    private final PermissionType<T> type;
    private final PermissionResolver<T> defaultResolver;
    private final PermissionDynamicContextKey<?>[] dynamics;

    @SafeVarargs
    public PermissionNode(String modid, String nodeName, PermissionType<T> type, PermissionResolver<T> defaultResolver, PermissionDynamicContextKey<?>... dynamics) {
        this.nodeName = modid + "." + nodeName;
        this.type = type;
        this.defaultResolver = defaultResolver;
        this.dynamics = dynamics;
    }

    public String getNodeName() {
        return nodeName;
    }

    public PermissionType<T> getType() {
        return type;
    }

    public PermissionResolver<T> getDefaultResolver() {
        return defaultResolver;
    }

    public PermissionDynamicContextKey<?>[] getDynamics() {
        return dynamics;
    }
}
