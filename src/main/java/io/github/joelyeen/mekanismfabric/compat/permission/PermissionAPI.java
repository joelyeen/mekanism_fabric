package io.github.joelyeen.mekanismfabric.compat.permission;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;

/**
 * Resolves permission nodes through their default resolvers. There is no permission-handler plugin point yet.
 */
public final class PermissionAPI {

    private static final Map<String, PermissionNode<?>> NODES = new LinkedHashMap<>();

    private PermissionAPI() {
    }

    public static void registerNodes(Collection<PermissionNode<?>> nodes) {
        for (PermissionNode<?> node : nodes) {
            NODES.put(node.getNodeName(), node);
        }
    }

    public static Collection<PermissionNode<?>> getRegisteredNodes() {
        return NODES.values();
    }

    public static <T> T getPermission(ServerPlayer player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        return node.getDefaultResolver().resolve(player, player.getUUID(), context);
    }

    public static <T> T getOfflinePermission(UUID player, PermissionNode<T> node, PermissionDynamicContext<?>... context) {
        return node.getDefaultResolver().resolve(null, player, context);
    }
}
