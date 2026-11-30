package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.capabilities.inject.ICapabilityLevel;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** Makes {@link Level} implement {@link ICapabilityLevel} at runtime. */
@Mixin(Level.class)
public abstract class LevelCapabilityMixin implements ICapabilityLevel {
}
