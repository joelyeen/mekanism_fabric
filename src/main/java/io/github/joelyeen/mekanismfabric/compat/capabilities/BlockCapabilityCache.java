package io.github.joelyeen.mekanismfabric.compat.capabilities;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

/**
 * A handle for repeatedly querying one block capability at one position and context.
 * <p>
 * This implementation does not cache the answer: every {@link #getCapability()} asks the providers again, so the result
 * is always current. The invalidation listener is still called when {@link CapabilityInvalidation#invalidate} is
 * called for the position, which is what callers use to know they should look again.
 */
public final class BlockCapabilityCache<T, C> {

    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
        return create(capability, level, pos, context, () -> true, () -> {
        });
    }

    public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context,
          BooleanSupplier isValid, Runnable invalidationListener) {
        BlockCapabilityCache<T, C> cache = new BlockCapabilityCache<>(capability, level, pos.immutable(), context, isValid, invalidationListener);
        CapabilityInvalidation.track(cache);
        return cache;
    }

    private final BlockCapability<T, C> capability;
    private final ServerLevel level;
    private final BlockPos pos;
    private final C context;
    private final BooleanSupplier isValid;
    private final Runnable invalidationListener;

    private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context, BooleanSupplier isValid, Runnable invalidationListener) {
        this.capability = Objects.requireNonNull(capability);
        this.level = Objects.requireNonNull(level);
        this.pos = pos;
        this.context = context;
        this.isValid = Objects.requireNonNull(isValid);
        this.invalidationListener = Objects.requireNonNull(invalidationListener);
    }

    /**
     * {@return the capability at the position, or {@code null} if there is none, the position is not loaded, or this cache is no longer valid}
     */
    public T getCapability() {
        if (!isStillValid() || !level.isLoaded(pos)) {
            return null;
        }
        return CapabilityRegistry.queryBlock(level, capability, pos, null, null, context);
    }

    public BlockCapability<T, C> capability() {
        return capability;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public C context() {
        return context;
    }

    boolean isStillValid() {
        return isValid.getAsBoolean();
    }

    void notifyInvalidated() {
        invalidationListener.run();
    }
}
