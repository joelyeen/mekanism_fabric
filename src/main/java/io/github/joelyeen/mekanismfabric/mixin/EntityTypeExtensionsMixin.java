package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.IEntityTypeExtension;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;

/** Makes EntityType really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(EntityType.class)
public abstract class EntityTypeExtensionsMixin implements IEntityTypeExtension {
}
