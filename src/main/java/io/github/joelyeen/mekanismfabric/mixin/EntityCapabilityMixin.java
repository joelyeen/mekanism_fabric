package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.capabilities.inject.ICapabilityEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes {@link Entity} implement {@link ICapabilityEntity} at runtime. */
@Mixin(Entity.class)
public abstract class EntityCapabilityMixin implements ICapabilityEntity {
}
