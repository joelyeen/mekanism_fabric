package io.github.joelyeen.mekanismfabric.compat;

import com.mojang.logging.LogUtils;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import org.slf4j.Logger;

/**
 * Rate limited diagnostic logging for problems that could not be pinned down without a run (upgrade slot validation, modification
 * station installs). Logs the first few calls per key and then every 400th, at INFO so both latest.log and debug.log have them.
 * Search the logs for {@code [mekanism-diag]}.
 * <p>
 * Only active in a development environment (or with {@code -Dmekanism.diag=true}); in a release it is silent.
 */
public final class Diag {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, AtomicInteger> COUNTS = new ConcurrentHashMap<>();

    private static final boolean ENABLED = Boolean.getBoolean("mekanism.diag")
                                           || net.fabricmc.loader.api.FabricLoader.getInstance().isDevelopmentEnvironment();

    private Diag() {
    }

    private static final Map<String, long[]> EVENTS = new ConcurrentHashMap<>();

    /**
     * Diagnostic for rare, user triggered events (side config clicks, configurator use, capability invalidations). Logs the first 30 per key
     * and after that at most one per second per key, so a burst at world load cannot hide a later user action (unlike {@link #log}).
     */
    public static void event(String key, String message, Object... args) {
        if (!ENABLED) {
            return;
        }
        long[] state = EVENTS.computeIfAbsent(key, _ -> new long[2]);
        long now = System.currentTimeMillis();
        boolean log;
        synchronized (state) {
            state[0]++;
            log = state[0] <= 30 || now - state[1] >= 1000;
            if (log) {
                state[1] = now;
            }
        }
        if (log) {
            LOGGER.info("[mekanism-diag] " + key + " (#" + state[0] + ") " + message, args);
        }
    }

    public static void log(String key, String message, Object... args) {
        if (!ENABLED) {
            return;
        }
        int count = COUNTS.computeIfAbsent(key, _ -> new AtomicInteger()).incrementAndGet();
        if (count <= 6 || count % 400 == 0) {
            LOGGER.info("[mekanism-diag] " + key + " (#" + count + ") " + message, args);
        }
    }
}
