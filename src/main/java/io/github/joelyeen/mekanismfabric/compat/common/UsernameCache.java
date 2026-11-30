package io.github.joelyeen.mekanismfabric.compat.common;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.jspecify.annotations.Nullable;

/** Remembers the last name seen for each player UUID. Filled when players join; not saved to disk. */
public final class UsernameCache {

    private static final Map<UUID, String> NAMES = new ConcurrentHashMap<>();

    private UsernameCache() {
    }

    public static void setUsername(UUID uuid, String name) {
        NAMES.put(uuid, name);
    }

    @Nullable
    public static String getLastKnownUsername(UUID uuid) {
        return NAMES.get(uuid);
    }
}
