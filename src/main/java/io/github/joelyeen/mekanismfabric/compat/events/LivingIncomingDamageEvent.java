package io.github.joelyeen.mekanismfabric.compat.events;

import io.github.joelyeen.mekanismfabric.compat.bus.ICancellableEvent;
import io.github.joelyeen.mekanismfabric.compat.common.damagesource.DamageContainer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

/** Fired at the start of {@code LivingEntity.hurtServer}, before armor and other reductions are calculated. */
public class LivingIncomingDamageEvent extends LivingEvent implements ICancellableEvent {

    private final DamageContainer container;

    public LivingIncomingDamageEvent(LivingEntity entity, DamageContainer container) {
        super(entity);
        this.container = container;
    }

    public DamageContainer getContainer() {
        return container;
    }

    public DamageSource getSource() {
        return container.getSource();
    }

    public float getAmount() {
        return container.getNewDamage();
    }

    public void setAmount(float amount) {
        container.setNewDamage(amount);
    }

    public float getOriginalAmount() {
        return container.getOriginalDamage();
    }

    public void addReductionModifier(DamageContainer.Reduction type, DamageContainer.IReductionFunction function) {
        container.addModifier(type, function);
    }
}
