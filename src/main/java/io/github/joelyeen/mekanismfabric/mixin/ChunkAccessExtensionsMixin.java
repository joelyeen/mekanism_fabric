package io.github.joelyeen.mekanismfabric.mixin;

import io.github.joelyeen.mekanismfabric.compat.attachment.inject.IAttachmentHolder;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Mixin;

/** Makes ChunkAccess really implement the injected interface(s); Loom only injects them at compile time. */
@Mixin(ChunkAccess.class)
public abstract class ChunkAccessExtensionsMixin implements IAttachmentHolder {
}
