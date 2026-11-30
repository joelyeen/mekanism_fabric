package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.attachment.inject.IAttachmentHolder;
import io.github.joelyeen.mekanismfabric.compat.common.inject.ILevelExtension;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;

/** Makes Level really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(Level.class)
public abstract class LevelExtensionsMixin implements IAttachmentHolder, ILevelExtension {
}
