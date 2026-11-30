package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.common.util.BlockSnapshot;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

/**
 * Hooks NeoForge fires for vanilla actions. None of the events behind these exist in the compat layer yet, so they all report
 * "not cancelled"; they are here so the call sites compile and can be wired up once there is something listening.
 */
public final class EventHooks {

    private EventHooks() {
    }

    /** @return {@code true} if the strike was cancelled. */
    public static boolean onEntityStruckByLightning(Entity entity, LightningBolt bolt) {
        return false;
    }

    /** @return {@code true} if the explosion was cancelled. */
    public static boolean onExplosionStart(Level level, Explosion explosion) {
        return false;
    }

    /** @return {@code true} if the impact was cancelled. */
    public static boolean onProjectileImpact(Entity projectile, HitResult result) {
        return false;
    }

    /** Posts a {@link NeighborNotifyEvent} on the game bus; callers check {@code isCanceled()} before notifying the neighbours themselves. */
    public static NeighborNotifyEvent onNeighborNotify(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos,
          net.minecraft.world.level.block.state.BlockState state, java.util.EnumSet<Direction> notifiedSides, boolean forceRedstoneUpdate) {
        return io.github.joelyeen.mekanismfabric.compat.NeoForge.EVENT_BUS.post(new NeighborNotifyEvent(level, pos, state, notifiedSides, forceRedstoneUpdate));
    }

    /** @return {@code true} if the placement was cancelled. */
    public static boolean onBlockPlace(@Nullable Entity placer, BlockSnapshot snapshot, Direction face) {
        return false;
    }
}
