package io.github.joelyeen.mekanismfabric.compat.events;

import net.minecraft.world.entity.LivingEntity;

public abstract class LivingEvent extends EntityEvent {

    protected LivingEvent(LivingEntity entity) {
        super(entity);
    }

    @Override
    public LivingEntity getEntity() {
        return (LivingEntity) super.getEntity();
    }

    /** Fired at the end of {@code LivingEntity.jumpFromGround()}. */
    public static class LivingJumpEvent extends LivingEvent {

        public LivingJumpEvent(LivingEntity entity) {
            super(entity);
        }
    }
}
