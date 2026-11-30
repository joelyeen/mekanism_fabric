package io.github.joelyeen.mekanismfabric.compat.capabilities;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Tracks live {@link BlockCapabilityCache}s so they can be told when the capabilities at a position may have changed.
 * <p>
 * Call {@link #invalidate(Level, BlockPos)} when a block there changes, is removed, or its capabilities change. The
 * injected {@code Level#invalidateCapabilities(BlockPos)} and {@code BlockEntity#invalidateCapabilities()} do this.
 * NOTE: NeoForge also invalidates automatically on block and chunk changes. That wiring is not done yet.
 */
public final class CapabilityInvalidation {

    private static final Map<Level, Map<Long, List<WeakReference<BlockCapabilityCache<?, ?>>>>> CACHES = new WeakHashMap<>();

    private CapabilityInvalidation() {
    }

    static synchronized void track(BlockCapabilityCache<?, ?> cache) {
        CACHES.computeIfAbsent(cache.level(), key -> new HashMap<>())
              .computeIfAbsent(cache.pos().asLong(), key -> new ArrayList<>())
              .add(new WeakReference<>(cache));
    }

    /** Diagnostics only: how many live caches are currently tracked at the position. */
    public static synchronized int trackedCount(Level level, BlockPos pos) {
        Map<Long, List<WeakReference<BlockCapabilityCache<?, ?>>>> byPos = CACHES.get(level);
        List<WeakReference<BlockCapabilityCache<?, ?>>> refs = byPos == null ? null : byPos.get(pos.asLong());
        return refs == null ? 0 : refs.size();
    }

    public static void invalidate(Level level, BlockPos pos) {
        List<BlockCapabilityCache<?, ?>> toNotify = new ArrayList<>();
        synchronized (CapabilityInvalidation.class) {
            Map<Long, List<WeakReference<BlockCapabilityCache<?, ?>>>> byPos = CACHES.get(level);
            if (byPos == null) {
                return;
            }
            List<WeakReference<BlockCapabilityCache<?, ?>>> refs = byPos.get(pos.asLong());
            if (refs == null) {
                return;
            }
            refs.removeIf(ref -> {
                BlockCapabilityCache<?, ?> cache = ref.get();
                if (cache == null || !cache.isStillValid()) {
                    return true;
                }
                toNotify.add(cache);
                return false;
            });
            if (refs.isEmpty()) {
                byPos.remove(pos.asLong());
            }
        }
        //Notify outside the lock, listeners may query capabilities or create new caches
        if (!toNotify.isEmpty()) {
            io.github.joelyeen.mekanismfabric.compat.Diag.event("cap-invalidate", "capabilities at {} invalidated, notifying {} cache listener(s) (transmitter acceptor refresh / ejector / multiblock)", pos, toNotify.size());
        }
        for (BlockCapabilityCache<?, ?> cache : toNotify) {
            cache.notifyInvalidated();
        }
    }
}
