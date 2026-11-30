package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.common.inject.ILivingEntityExtension;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

/** Makes LivingEntity really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityExtensionsMixin implements ILivingEntityExtension {
}
