package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import io.github.joelyeen.mekanismfabric.compat.common.damagesource.DamageContainer;
import net.minecraft.world.entity.LivingEntity;

/** Fired when a shield (or other blocking item) is about to block damage. Cancelling means the damage is not blocked. */
public class LivingShieldBlockEvent extends LivingEvent implements ICancellableEvent {

    private final DamageContainer container;
    private final float originalBlockedDamage;
    private final boolean originalBlock;
    private float blockedDamage;
    private int shieldDamage;
    private boolean blocked;

    public LivingShieldBlockEvent(LivingEntity entity, DamageContainer container, float blockedDamage, boolean originalBlock) {
        super(entity);
        this.container = container;
        this.originalBlockedDamage = blockedDamage;
        this.blockedDamage = blockedDamage;
        this.originalBlock = originalBlock;
        this.blocked = originalBlock;
        this.shieldDamage = blockedDamage >= 3 ? 1 + (int) Math.floor(blockedDamage) : 0;
    }

    public DamageContainer getDamageContainer() {
        return container;
    }

    public float getOriginalBlockedDamage() {
        return originalBlockedDamage;
    }

    public float getBlockedDamage() {
        return blockedDamage;
    }

    public void setBlockedDamage(float blockedDamage) {
        this.blockedDamage = blockedDamage;
    }

    public boolean getOriginalBlock() {
        return originalBlock;
    }

    /** @return whether the damage is blocked after listeners ran. */
    public boolean getBlocked() {
        return blocked && !isCanceled();
    }

    public void setBlocked(boolean blocked) {
        this.blocked = blocked;
    }

    public int shieldDamage() {
        return shieldDamage;
    }

    public void setShieldDamage(int shieldDamage) {
        this.shieldDamage = shieldDamage;
    }
}
