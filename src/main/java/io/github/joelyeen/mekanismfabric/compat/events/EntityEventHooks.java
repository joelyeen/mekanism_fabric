package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.NeoForge;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

/** Entry points used by mixins. Kept outside the mixin package, as classes in it can't be referenced directly. */
public final class EntityEventHooks {

    private EntityEventHooks() {
    }

    public static boolean checkInvulnerable(Entity entity, ServerLevel level, DamageSource source, boolean invulnerable) {
        return NeoForge.EVENT_BUS.post(new EntityInvulnerabilityCheckEvent(entity, level, source, invulnerable)).isInvulnerable();
    }
}
