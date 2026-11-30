package io.github.joelyeen.mekanismfabric.compat.common.inject;

import io.github.joelyeen.mekanismfabric.compat.common.damagesource.DamageContainer;

/** Injected into {@code LivingEntity}. Called from {@code LivingEntityEventsMixin} once the damage amount has been calculated. */
public interface ILivingEntityExtension {

    default void onDamageTaken(DamageContainer damageContainer) {
    }
}
